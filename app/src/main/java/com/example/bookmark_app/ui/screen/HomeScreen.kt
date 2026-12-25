package com.example.bookmark_app.ui.screen

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bookmark_app.data.room_database.TaskItem
import com.example.bookmark_app.ui.theme.Golden
import com.example.bookmark_app.ui.viewmodel.BookmarkViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookMarkScreen(
    viewModel: BookmarkViewModel? = null
) {
    val context = LocalContext.current

    // Local fallback for preview mode if ViewModel is null
    val localBookmarks = remember {
        mutableStateListOf(
            TaskItem(1, "Android Developers", "https://developer.android.com", "Documentation and guides", true),
            TaskItem(2, "Kotlin Documentation", "https://kotlinlang.org", "Kotlin language reference", false)
        )
    }

    var localQuery by remember { mutableStateOf("") }
    var localFavOnly by remember { mutableStateOf(false) }

    val searchQuery = viewModel?.searchQuery?.collectAsState()?.value ?: localQuery
    val filterFavOnly = viewModel?.filterFavoritesOnly?.collectAsState()?.value ?: localFavOnly

    val bookmarksList = if (viewModel != null) {
        viewModel.bookmarks.collectAsState().value
    } else {
        localBookmarks.filter { item ->
            val matchesQuery = searchQuery.isBlank() ||
                    item.bookmark_title.contains(searchQuery, ignoreCase = true) ||
                    item.bookmark_link.contains(searchQuery, ignoreCase = true) ||
                    item.bookmark_discription.contains(searchQuery, ignoreCase = true)
            val matchesFav = !filterFavOnly || item.favorite
            matchesQuery && matchesFav
        }
    }

    var showEditor by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskItem?>(null) }

    fun openUrl(url: String) {
        if (url.isBlank()) return
        val formattedUrl = if (!url.startsWith("http://") && !url.startsWith("https://")) {
            "https://$url"
        } else {
            url
        }
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(formattedUrl))
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Cannot open link: $formattedUrl", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editingTask = null
                    showEditor = true
                },
                shape = RoundedCornerShape(20.dp),
                containerColor = Color(0xFFD32F2F),
                contentColor = Color.White,
                elevation = FloatingActionButtonDefaults.elevation(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Add"
                )
                Text(
                    text = "New Bookmark",
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
        ) {
            Text(
                text = "My Bookmarks",
                modifier = Modifier.padding(top = 24.dp),
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${bookmarksList.size} bookmarks",
                color = Color.Gray,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { query ->
                    if (viewModel != null) {
                        viewModel.searchQuery.value = query
                    } else {
                        localQuery = query
                    }
                },
                placeholder = { Text("Search bookmarks...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.Gray) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = {
                            if (viewModel != null) {
                                viewModel.searchQuery.value = ""
                            } else {
                                localQuery = ""
                            }
                        }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color.Gray)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFFD32F2F),
                    unfocusedBorderColor = Color.LightGray
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Filter Chips
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = !filterFavOnly,
                    onClick = {
                        if (viewModel != null) {
                            viewModel.filterFavoritesOnly.value = false
                        } else {
                            localFavOnly = false
                        }
                    },
                    label = { Text("All") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFFD32F2F),
                        selectedLabelColor = Color.White
                    )
                )

                FilterChip(
                    selected = filterFavOnly,
                    onClick = {
                        if (viewModel != null) {
                            viewModel.filterFavoritesOnly.value = true
                        } else {
                            localFavOnly = true
                        }
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = if (filterFavOnly) Golden else Color.Gray
                        )
                    },
                    label = { Text("Favorites") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFFD32F2F),
                        selectedLabelColor = Color.White
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (bookmarksList.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (searchQuery.isNotEmpty() || filterFavOnly) "No bookmarks found" else "No bookmarks yet. Tap + to add one!",
                        color = Color.Gray
                    )
                }
            } else {
                LazyColumn {
                    items(bookmarksList, key = { it.id }) { task ->
                        BookMarkItem(
                            title = task.bookmark_title,
                            link = task.bookmark_link,
                            description = task.bookmark_discription,
                            isFavorite = task.favorite,
                            onClick = { openUrl(task.bookmark_link) },
                            onFavoriteClick = {
                                if (viewModel != null) {
                                    viewModel.toggleFavorite(task)
                                } else {
                                    val idx = localBookmarks.indexOfFirst { it.id == task.id }
                                    if (idx != -1) {
                                        localBookmarks[idx] = task.copy(favorite = !task.favorite)
                                    }
                                }
                            },
                            onEditClick = {
                                editingTask = task
                                showEditor = true
                            },
                            onDeleteClick = {
                                if (viewModel != null) {
                                    viewModel.deleteBookmark(task)
                                } else {
                                    localBookmarks.removeAll { it.id == task.id }
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }

        if (showEditor) {
            BookMarkEditor(
                initialTitle = editingTask?.bookmark_title ?: "",
                initialLink = editingTask?.bookmark_link ?: "",
                initialDescription = editingTask?.bookmark_discription ?: "",
                onDismiss = {
                    showEditor = false
                    editingTask = null
                },
                onSave = { title, link, description ->
                    val currentEditing = editingTask
                    if (viewModel != null) {
                        if (currentEditing != null) {
                            viewModel.updateBookmark(currentEditing, title, link, description)
                        } else {
                            viewModel.addBookmark(title, link, description)
                        }
                    } else {
                        if (currentEditing != null) {
                            val idx = localBookmarks.indexOfFirst { it.id == currentEditing.id }
                            if (idx != -1) {
                                localBookmarks[idx] = currentEditing.copy(
                                    bookmark_title = title,
                                    bookmark_link = link,
                                    bookmark_discription = description
                                )
                            }
                        } else {
                            val newId = (localBookmarks.maxOfOrNull { it.id } ?: 0) + 1
                            localBookmarks.add(
                                TaskItem(
                                    id = newId,
                                    bookmark_title = title,
                                    bookmark_link = link,
                                    bookmark_discription = description
                                )
                            )
                        }
                    }
                    showEditor = false
                    editingTask = null
                }
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    BookMarkScreen()
}
