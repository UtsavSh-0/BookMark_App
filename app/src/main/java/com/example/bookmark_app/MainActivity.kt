package com.example.bookmark_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.bookmark_app.ui.screen.BookMarkScreen
import com.example.bookmark_app.ui.theme.BookMark_AppTheme
import com.example.bookmark_app.ui.viewmodel.BookmarkViewModel
import com.example.bookmark_app.ui.viewmodel.BookmarkViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val viewModel = ViewModelProvider(
            this,
            BookmarkViewModelFactory(application)
        )[BookmarkViewModel::class.java]

        setContent {
            BookMark_AppTheme {
                BookMarkScreen(viewModel = viewModel)
            }
        }
    }
}
