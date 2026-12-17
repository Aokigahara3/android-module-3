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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import com.example.todolist.R
import com.example.todolist.presentation.viewmodel.CounterViewModel

data class Place(val title: String, val description: String, val image: Int)
private val places = listOf(
    Place("Смотровая площадка", "Подъём по южной тропе", R.drawable.hill),
    Place("Тихая бухта", "Прогулка вдоль берега", R.drawable.lake),
    Place("Старый город", "Пешеходный маршрут по центру", R.drawable.city),
    Place("Сосновый бор", "Кольцевая тропа у опушки", R.drawable.pine),
    Place("Перевал", "Дорога к горному приюту", R.drawable.hill),
    Place("Озёрный край", "Поездка на велосипеде", R.drawable.lake),
    Place("Набережная", "Вечерняя экскурсия", R.drawable.city),
    Place("Лесной ручей", "Прогулка к роднику", R.drawable.pine),
    Place("Каменный мыс", "Вид на долину реки", R.drawable.hill)
)

@Composable
fun Catalog(back: () -> Unit) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            TextButton(onClick = back) { Text("Назад") }
            Text("Маршруты", style = MaterialTheme.typography.headlineMedium)
        }
        items(places) { place ->
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(place.image), null, Modifier.size(66.dp).clip(MaterialTheme.shapes.small))
                    Column(Modifier.padding(start = 12.dp)) {
                        Text(place.title, style = MaterialTheme.typography.titleMedium)
                        Text(place.description, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(counter: CounterViewModel, catalog: () -> Unit, details: () -> Unit, back: () -> Unit) {
    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TextButton(onClick = back) { Text("К задачам") }
        Text("Практикум", style = MaterialTheme.typography.headlineMedium)
        FilledTonalButton(onClick = catalog) { Text("Маршруты") }
        Card(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Счётчик", style = MaterialTheme.typography.titleMedium)
                Text("Значение: ${counter.count}", style = MaterialTheme.typography.headlineMedium)
                Button(onClick = counter::increment) { Text("Увеличить") }
            }
        }
        OutlinedButton(onClick = details) { Text("Подробнее") }
    }
}
