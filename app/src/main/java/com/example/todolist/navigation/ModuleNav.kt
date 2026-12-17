package com.example.todolist.navigation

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
import androidx.navigation.compose.*
import com.example.todolist.presentation.ui.screen.*
import com.example.todolist.presentation.viewmodel.*

@Composable
fun ModuleNav(width: WindowWidthSizeClass, model: TodoViewModel, counter: CounterViewModel) {
    val navController = rememberNavController()
    val todos by model.todos.collectAsState()
    val back: () -> Unit = { navController.popBackStack() }
    Surface(Modifier.fillMaxSize()) {
        NavHost(navController, "List", Modifier.safeDrawingPadding().padding(18.dp)) {
            composable("List") {
                TodoListScreen(width, todos, model::switch,
                    { navController.navigate("Detail/$it") }, { navController.navigate("Home") })
            }
            composable("Detail/{id}") { entry ->
                val id = entry.arguments?.getString("id")?.toIntOrNull()
                todos.find { it.id == id }?.let { TodoDetailScreen(it, { model.switch(it.id) }, back) }
            }
            composable("Home") {
                HomeScreen(counter, { navController.navigate("Catalog") },
                    { navController.navigate("Details") }, back)
            }
            composable("Details") {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    TextButton(onClick = back) { Text("Назад") }
                    Text("О счётчике", style = MaterialTheme.typography.headlineMedium)
                    Text("Поверните экран. Значение сохранится, пока открыто приложение.")
                }
            }
            composable("Catalog") { Catalog(back) }
        }
    }
}
