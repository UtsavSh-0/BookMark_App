package com.example.bookmark_app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bookmark_app.data.room_database.BookMarkDatabase
import com.example.bookmark_app.data.room_database.TaskItem
import com.example.bookmark_app.repository.TasksRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BookmarkViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TasksRepository

    val searchQuery = kotlinx.coroutines.flow.MutableStateFlow("")
    val filterFavoritesOnly = kotlinx.coroutines.flow.MutableStateFlow(false)

    private val _allBookmarks: StateFlow<List<TaskItem>>

    val bookmarks: StateFlow<List<TaskItem>>

    init {
        val dao = BookMarkDatabase.getDatabase(application).taskDao()
        repository = TasksRepository(dao)
        _allBookmarks = repository.getAllTasks().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        bookmarks = combine(_allBookmarks, searchQuery, filterFavoritesOnly) { items, query, favOnly ->
            items.filter { item ->
                val matchesQuery = query.isBlank() ||
                        item.bookmark_title.contains(query, ignoreCase = true) ||
                        item.bookmark_link.contains(query, ignoreCase = true) ||
                        item.bookmark_discription.contains(query, ignoreCase = true)
                val matchesFav = !favOnly || item.favorite
                matchesQuery && matchesFav
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun addBookmark(title: String, link: String, description: String) {
        viewModelScope.launch {
            val formattedLink = if (link.isNotBlank() && !link.startsWith("http://") && !link.startsWith("https://")) {
                "https://$link"
            } else {
                link
            }
            repository.insert(
                TaskItem(
                    bookmark_title = title,
                    bookmark_link = formattedLink,
                    bookmark_discription = description,
                    favorite = false
                )
            )
        }
    }

    fun updateBookmark(taskItem: TaskItem, title: String, link: String, description: String) {
        viewModelScope.launch {
            val formattedLink = if (link.isNotBlank() && !link.startsWith("http://") && !link.startsWith("https://")) {
                "https://$link"
            } else {
                link
            }
            repository.update(
                taskItem.copy(
                    bookmark_title = title,
                    bookmark_link = formattedLink,
                    bookmark_discription = description
                )
            )
        }
    }

    fun toggleFavorite(taskItem: TaskItem) {
        viewModelScope.launch {
            repository.update(taskItem.copy(favorite = !taskItem.favorite))
        }
    }

    fun deleteBookmark(taskItem: TaskItem) {
        viewModelScope.launch {
            repository.delete(taskItem)
        }
    }
}

class BookmarkViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BookmarkViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BookmarkViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
