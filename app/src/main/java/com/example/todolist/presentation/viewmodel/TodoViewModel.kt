package com.example.todolist.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.domain.model.TodoItem
import com.example.todolist.domain.usecase.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class TodoViewModel(private val get: GetTodosUseCase, private val toggle: ToggleTodoUseCase) : ViewModel() {
    private val state = MutableStateFlow<List<TodoItem>>(emptyList())
    val todos = state.asStateFlow()
    init { viewModelScope.launch { state.value = get() } }
    fun switch(id: Int) {
        viewModelScope.launch {
            toggle(id)
            state.value = get()
        }
    }
}
