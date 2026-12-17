package com.example.todolist.presentation.ui.screen

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.todolist.domain.model.TodoItem
import com.example.todolist.presentation.ui.component.TodoCard

@Composable
fun TodoListScreen(width: WindowWidthSizeClass, todos: List<TodoItem>,
                   toggle: (Int) -> Unit, open: (Int) -> Unit, more: () -> Unit) {
    var selected by rememberSaveable { mutableIntStateOf(1) }
    val wide = when (width) {
        WindowWidthSizeClass.Medium, WindowWidthSizeClass.Expanded -> true
        else -> false
    }
    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Text("Мои задачи", style = MaterialTheme.typography.headlineMedium)
                val done = todos.count { it.isCompleted }
                Text("Выполнено $done из ${todos.size}", color = MaterialTheme.colorScheme.primary)
                LinearProgressIndicator(progress = { done.toFloat() / todos.size.coerceAtLeast(1) },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp))
            }
            items(todos, key = { it.id }) { task ->
                TodoCard(task, { if (wide) selected = task.id else open(task.id) }, { toggle(task.id) })
            }
            item { OutlinedButton(onClick = more, modifier = Modifier.fillMaxWidth()) { Text("Другие задания") } }
        }
        if (wide) Box(Modifier.weight(1f).testTag("pane")) {
            todos.find { it.id == selected }?.let { task ->
                TodoDetailScreen(task, { toggle(task.id) })
            }
        }
    }
}

@Composable
fun TodoDetailScreen(task: TodoItem, toggle: () -> Unit, back: (() -> Unit)? = null) {
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (back != null) TextButton(onClick = back) { Text("Назад") }
        Text("Задача №${task.id}", color = MaterialTheme.colorScheme.primary)
        Text(task.title, style = MaterialTheme.typography.headlineMedium)
        Text(task.description)
        HorizontalDivider()
        Text(if (task.isCompleted) "Выполнена" else "В работе", style = MaterialTheme.typography.titleMedium)
        Button(onClick = toggle) { Text(if (task.isCompleted) "Вернуть в работу" else "Завершить") }
    }
}
