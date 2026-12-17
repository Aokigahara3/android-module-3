package com.example.todolist

import com.example.todolist.data.local.TodoJsonDataSource
import com.example.todolist.data.repository.LocalTodoRepository
import com.example.todolist.domain.usecase.*
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class TodoUseCaseTest {
    private val repo = LocalTodoRepository(TodoJsonDataSource {
        File("src/main/assets/todos.json").inputStream()
    })
    private val get = GetTodosUseCase(repo)
    private val toggle = ToggleTodoUseCase(repo)

    @Test fun threeItems() = runBlocking {
        assertEquals(listOf(1, 2, 3), get().map { it.id })
    }

    @Test fun toggleOnlyOne() = runBlocking {
        val before = get()
        toggle(1)
        assertEquals(listOf(true, true, false), get().map { it.isCompleted })
        toggle(1)
        assertEquals(before, get())
    }
}
