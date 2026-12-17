package com.example.todolist.data.local

import com.example.todolist.data.model.TodoItemDto
import com.google.gson.Gson
import java.io.InputStream

class TodoJsonDataSource(private val openFile: () -> InputStream) {
    fun read() = openFile().bufferedReader().use {
        Gson().fromJson(it, Array<TodoItemDto>::class.java).map { dto -> dto.toDomain() }
    }
}
