package com.example.todolist.data.repository

import com.example.todolist.data.local.TodoJsonDataSource
import com.example.todolist.domain.repository.TodoRepository

class LocalTodoRepository(private val source: TodoJsonDataSource) : TodoRepository {
    private val items by lazy { source.read().toMutableList() }
    override suspend fun getTodos() = items.toList()
    override suspend fun toggleTodo(id: Int) {
        val i = items.indexOfFirst { it.id == id }
        if (i >= 0) items[i] = items[i].copy(isCompleted = !items[i].isCompleted)
    }
}
