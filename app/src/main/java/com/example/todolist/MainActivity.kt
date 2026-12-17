package com.example.todolist

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.windowsizeclass.*
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.todolist.data.local.TodoJsonDataSource
import com.example.todolist.data.repository.LocalTodoRepository
import com.example.todolist.domain.usecase.*
import com.example.todolist.navigation.ModuleNav
import com.example.todolist.presentation.viewmodel.*
import com.example.todolist.ui.theme.ModuleTheme

class MainActivity : ComponentActivity() {
    private val counter by viewModels<CounterViewModel>()
    private val model by viewModels<TodoViewModel> {
        val files = application.assets
        viewModelFactory {
            initializer {
                val repo = LocalTodoRepository(TodoJsonDataSource { files.open("todos.json") })
                TodoViewModel(GetTodosUseCase(repo), ToggleTodoUseCase(repo))
            }
        }
    }

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate")
        setContent {
            ModuleTheme {
                ModuleNav(calculateWindowSizeClass(this).widthSizeClass, model, counter)
            }
        }
    }
    override fun onStart() { super.onStart(); Log.d(TAG, "onStart") }
    override fun onResume() { super.onResume(); Log.d(TAG, "onResume") }
    override fun onPause() { Log.d(TAG, "onPause"); super.onPause() }
    override fun onStop() { Log.d(TAG, "onStop"); super.onStop() }
    override fun onDestroy() { Log.d(TAG, "onDestroy"); super.onDestroy() }
    companion object { const val TAG = "Module3Lifecycle" }
}
