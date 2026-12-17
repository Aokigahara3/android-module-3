# Исходный код и тесты

Для сборки распакуйте [android-module-3.zip](android-module-3.zip) и откройте каталог с settings.gradle в Android Studio.

## Содержание

* [build.gradle](#build)
* [AndroidManifest.xml](#androidmanifest)
* [todos.json](#todos)
* [MainActivity.kt](#mainactivity)
* [TodoJsonDataSource.kt](#todojsondatasource)
* [TodoItemDto.kt](#todoitemdto)
* [LocalTodoRepository.kt](#localtodorepository)
* [TodoItem.kt](#todoitem)
* [TodoRepository.kt](#todorepository)
* [GetTodosUseCase.kt](#gettodosusecase)
* [ToggleTodoUseCase.kt](#toggletodousecase)
* [ModuleNav.kt](#modulenav)
* [TodoCard.kt](#todocard)
* [Exercises.kt](#exercises)
* [TodoScreens.kt](#todoscreens)
* [CounterViewModel.kt](#counterviewmodel)
* [TodoViewModel.kt](#todoviewmodel)
* [Color.kt](#color)
* [Shape.kt](#shape)
* [Theme.kt](#theme)
* [Type.kt](#type)
* [city.xml](#city)
* [hill.xml](#hill)
* [lake.xml](#lake)
* [pine.xml](#pine)
* [TodoUiTest.kt](#todouitest)
* [TodoUseCaseTest.kt](#todousecasetest)
* [settings.gradle](#settings)

## build

`app/build.gradle`

```groovy
plugins {
    id 'com.android.application' version '8.7.3'
    id 'org.jetbrains.kotlin.android' version '2.0.21'
    id 'org.jetbrains.kotlin.plugin.compose' version '2.0.21'
}
android {
    namespace 'com.example.todolist'
    compileSdk 35
    defaultConfig {
        applicationId 'com.example.todolist'
        minSdk 24
        targetSdk 35
        versionCode 1
        versionName '1.0'
        testInstrumentationRunner 'androidx.test.runner.AndroidJUnitRunner'
    }
    buildFeatures { compose true }
    testOptions { unitTests.includeAndroidResources = true }
    compileOptions {
        sourceCompatibility JavaVersion.VERSION_17
        targetCompatibility JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = '17' }
}
dependencies {
    implementation platform('androidx.compose:compose-bom:2024.12.01')
    implementation 'androidx.activity:activity-compose:1.9.3'
    implementation 'androidx.compose.material3:material3'
    implementation 'androidx.compose.material3:material3-window-size-class'
    implementation 'androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7'
    implementation 'androidx.navigation:navigation-compose:2.8.5'
    implementation 'com.google.code.gson:gson:2.11.0'
    testImplementation 'junit:junit:4.13.2'
    testImplementation 'org.robolectric:robolectric:4.14.1'
    testImplementation 'androidx.compose.ui:ui-test-junit4'
    debugImplementation 'androidx.compose.ui:ui-test-manifest'
}

```

## AndroidManifest

`app/src/main/AndroidManifest.xml`

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application android:label="Мои задачи" android:theme="@android:style/Theme.Material.Light.NoActionBar">
        <activity android:name=".MainActivity" android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN"/>
                <category android:name="android.intent.category.LAUNCHER"/>
            </intent-filter>
        </activity>
    </application>
</manifest>

```

## todos

`app/src/main/assets/todos.json`

```json
[
  {"id":1,"title":"Купить молоко","description":"2 литра, обезжиренное","isCompleted":false},
  {"id":2,"title":"Позвонить маме","description":"Спросить про выходные","isCompleted":true},
  {"id":3,"title":"Сделать ДЗ по Android","description":"Clean Architecture + Compose","isCompleted":false}
]

```

## MainActivity

`app/src/main/java/com/example/todolist/MainActivity.kt`

```kotlin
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

```

## TodoJsonDataSource

`app/src/main/java/com/example/todolist/data/local/TodoJsonDataSource.kt`

```kotlin
package com.example.todolist.data.local

import com.example.todolist.data.model.TodoItemDto
import com.google.gson.Gson
import java.io.InputStream

class TodoJsonDataSource(private val openFile: () -> InputStream) {
    fun read() = openFile().bufferedReader().use {
        Gson().fromJson(it, Array<TodoItemDto>::class.java).map { dto -> dto.toDomain() }
    }
}

```

## TodoItemDto

`app/src/main/java/com/example/todolist/data/model/TodoItemDto.kt`

```kotlin
package com.example.todolist.data.model

import com.example.todolist.domain.model.TodoItem

data class TodoItemDto(val id: Int, val title: String, val description: String, val isCompleted: Boolean) {
    fun toDomain() = TodoItem(id, title, description, isCompleted)
}

```

## LocalTodoRepository

`app/src/main/java/com/example/todolist/data/repository/LocalTodoRepository.kt`

```kotlin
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

```

## TodoItem

`app/src/main/java/com/example/todolist/domain/model/TodoItem.kt`

```kotlin
package com.example.todolist.domain.model

data class TodoItem(val id: Int, val title: String, val description: String, val isCompleted: Boolean)

```

## TodoRepository

`app/src/main/java/com/example/todolist/domain/repository/TodoRepository.kt`

```kotlin
package com.example.todolist.domain.repository

import com.example.todolist.domain.model.TodoItem

interface TodoRepository {
    suspend fun getTodos(): List<TodoItem>
    suspend fun toggleTodo(id: Int)
}

```

## GetTodosUseCase

`app/src/main/java/com/example/todolist/domain/usecase/GetTodosUseCase.kt`

```kotlin
package com.example.todolist.domain.usecase

import com.example.todolist.domain.repository.TodoRepository

class GetTodosUseCase(private val repository: TodoRepository) {
    suspend operator fun invoke() = repository.getTodos()
}

```

## ToggleTodoUseCase

`app/src/main/java/com/example/todolist/domain/usecase/ToggleTodoUseCase.kt`

```kotlin
package com.example.todolist.domain.usecase

import com.example.todolist.domain.repository.TodoRepository

class ToggleTodoUseCase(private val repository: TodoRepository) {
    suspend operator fun invoke(id: Int) = repository.toggleTodo(id)
}

```

## ModuleNav

`app/src/main/java/com/example/todolist/navigation/ModuleNav.kt`

```kotlin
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

```

## TodoCard

`app/src/main/java/com/example/todolist/presentation/ui/component/TodoCard.kt`

```kotlin
package com.example.todolist.presentation.ui.component

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextDecoration
import com.example.todolist.domain.model.TodoItem

@Composable
fun TodoCard(item: TodoItem, open: () -> Unit, toggle: () -> Unit) {
    Card(onClick = open, colors = CardDefaults.cardColors(
        containerColor = if (item.isCompleted) MaterialTheme.colorScheme.secondaryContainer
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.53f)
    ), modifier = Modifier.fillMaxWidth().testTag("row-${item.id}")) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(item.isCompleted, { toggle() }, Modifier.testTag("check-${item.id}"))
            Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
                Text(item.title, style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (item.isCompleted) TextDecoration.LineThrough else null)
                Text(item.description, style = MaterialTheme.typography.bodyMedium)
            }
            Text("›", style = MaterialTheme.typography.headlineMedium)
        }
    }
}

```

## Exercises

`app/src/main/java/com/example/todolist/presentation/ui/screen/Exercises.kt`

```kotlin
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

```

## TodoScreens

`app/src/main/java/com/example/todolist/presentation/ui/screen/TodoScreens.kt`

```kotlin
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

```

## CounterViewModel

`app/src/main/java/com/example/todolist/presentation/viewmodel/CounterViewModel.kt`

```kotlin
package com.example.todolist.presentation.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel

class CounterViewModel : ViewModel() {
    var count by mutableIntStateOf(0)
        private set
    fun increment() { count++ }
}

```

## TodoViewModel

`app/src/main/java/com/example/todolist/presentation/viewmodel/TodoViewModel.kt`

```kotlin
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

```

## Color

`app/src/main/java/com/example/todolist/ui/theme/Color.kt`

```kotlin
package com.example.todolist.ui.theme

import androidx.compose.material3.*
import androidx.compose.ui.graphics.Color

// Material Color Utilities, seed #176957
val lightPalette = lightColorScheme(
    primary = Color(0xFF006b58),
    onPrimary = Color(0xFFffffff),
    primaryContainer = Color(0xFF7cf8d7),
    onPrimaryContainer = Color(0xFF002019),
    secondary = Color(0xFF4b635b),
    onSecondary = Color(0xFFffffff),
    secondaryContainer = Color(0xFFcde9de),
    onSecondaryContainer = Color(0xFF072019),
    tertiary = Color(0xFF416277),
    onTertiary = Color(0xFFffffff),
    tertiaryContainer = Color(0xFFc5e7ff),
    onTertiaryContainer = Color(0xFF001e2d),
    error = Color(0xFFba1a1a),
    onError = Color(0xFFffffff),
    errorContainer = Color(0xFFffdad6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFfbfdfa),
    onBackground = Color(0xFF191c1b),
    surface = Color(0xFFfbfdfa),
    onSurface = Color(0xFF191c1b),
    surfaceVariant = Color(0xFFdbe5e0),
    onSurfaceVariant = Color(0xFF3f4945),
    outline = Color(0xFF6f7975),
    outlineVariant = Color(0xFFbfc9c4),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF2e312f),
    inverseOnSurface = Color(0xFFeff1ee),
    inversePrimary = Color(0xFF5ddbbc)
)
val darkPalette = darkColorScheme(
    primary = Color(0xFF5ddbbc),
    onPrimary = Color(0xFF00382c),
    primaryContainer = Color(0xFF005141),
    onPrimaryContainer = Color(0xFF7cf8d7),
    secondary = Color(0xFFb2ccc2),
    onSecondary = Color(0xFF1d352e),
    secondaryContainer = Color(0xFF344c44),
    onSecondaryContainer = Color(0xFFcde9de),
    tertiary = Color(0xFFa9cbe3),
    onTertiary = Color(0xFF0f3447),
    tertiaryContainer = Color(0xFF294a5e),
    onTertiaryContainer = Color(0xFFc5e7ff),
    error = Color(0xFFffb4ab),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000a),
    onErrorContainer = Color(0xFFffb4ab),
    background = Color(0xFF191c1b),
    onBackground = Color(0xFFe1e3e0),
    surface = Color(0xFF191c1b),
    onSurface = Color(0xFFe1e3e0),
    surfaceVariant = Color(0xFF3f4945),
    onSurfaceVariant = Color(0xFFbfc9c4),
    outline = Color(0xFF89938e),
    outlineVariant = Color(0xFF3f4945),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFe1e3e0),
    inverseOnSurface = Color(0xFF2e312f),
    inversePrimary = Color(0xFF006b58)
)

```

## Shape

`app/src/main/java/com/example/todolist/ui/theme/Shape.kt`

```kotlin
package com.example.todolist.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp)
)

```

## Theme

`app/src/main/java/com/example/todolist/ui/theme/Theme.kt`

```kotlin
package com.example.todolist.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
fun ModuleTheme(content: @Composable () -> Unit) {
    MaterialTheme(if (isSystemInDarkTheme()) darkPalette else lightPalette,
        AppShapes, AppType, content)
}

```

## Type

`app/src/main/java/com/example/todolist/ui/theme/Type.kt`

```kotlin
package com.example.todolist.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.sp
import com.example.todolist.R

private val family = FontFamily(
    Font(R.font.montserrat_400),
    Font(R.font.montserrat_600, FontWeight.SemiBold)
)
private fun style(size: Int, bold: Boolean = false) = TextStyle(
    fontFamily = family, fontSize = size.sp, lineHeight = (size + 6).sp,
    fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal
)
val AppType = Typography(
    headlineMedium = style(27, true), titleMedium = style(16, true),
    bodyMedium = style(14), bodyLarge = style(16), labelLarge = style(14, true)
)

```

## city

`app/src/main/res/drawable/city.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="80dp" android:height="80dp" android:viewportWidth="80" android:viewportHeight="80">
    <path android:fillColor="#FFE4CF" android:pathData="M0,0 H80 V80 H0Z"/>
    <path android:fillColor="#fffaf0" android:pathData="M60,10 a10,10 0,1 0,0.1,0Z"/>
    <path android:fillColor="#A35233" android:pathData="M5,80 V40 H24 V25 H40 V55 H58 V35 H75 V80Z"/>
</vector>

```

## hill

`app/src/main/res/drawable/hill.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="80dp" android:height="80dp" android:viewportWidth="80" android:viewportHeight="80">
    <path android:fillColor="#D2EDDF" android:pathData="M0,0 H80 V80 H0Z"/>
    <path android:fillColor="#fffaf0" android:pathData="M60,10 a10,10 0,1 0,0.1,0Z"/>
    <path android:fillColor="#14765F" android:pathData="M0,65 L28,21 L45,46 L57,30 L80,63 V80 H0Z"/>
</vector>

```

## lake

`app/src/main/res/drawable/lake.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="80dp" android:height="80dp" android:viewportWidth="80" android:viewportHeight="80">
    <path android:fillColor="#D9EAF8" android:pathData="M0,0 H80 V80 H0Z"/>
    <path android:fillColor="#fffaf0" android:pathData="M60,10 a10,10 0,1 0,0.1,0Z"/>
    <path android:fillColor="#396885" android:pathData="M0,40 Q20,28 40,40 T80,40 V80 H0Z"/>
</vector>

```

## pine

`app/src/main/res/drawable/pine.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="80dp" android:height="80dp" android:viewportWidth="80" android:viewportHeight="80">
    <path android:fillColor="#E5E4FA" android:pathData="M0,0 H80 V80 H0Z"/>
    <path android:fillColor="#fffaf0" android:pathData="M60,10 a10,10 0,1 0,0.1,0Z"/>
    <path android:fillColor="#504789" android:pathData="M40,9 L13,47 H25 L7,67 H35 V80 H45 V67 H73 L55,47 H67Z"/>
</vector>

```

## TodoUiTest

`app/src/test/java/com/example/todolist/TodoUiTest.kt`

```kotlin
package com.example.todolist

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import java.io.File
import org.junit.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.*
import org.robolectric.shadows.ShadowLog

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w390dp-h820dp-port-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TodoUiTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    private fun capture(name: String) {
        ui.waitForIdle()
        ui.runOnIdle {
            val view = ui.activity.window.decorView
            val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            view.draw(Canvas(bitmap))
            val folder = File("build/screens").apply { mkdirs() }
            File(folder, "$name.png").outputStream().use {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
        }
    }

    @Test fun allTitles() {
        listOf("Купить молоко", "Позвонить маме", "Сделать ДЗ по Android").forEach {
            ui.onNodeWithText(it).assertIsDisplayed()
        }
        capture("list")
    }

    @Test fun checkboxChangesStatus() {
        ui.onNodeWithTag("check-1").assertIsOff().performClick().assertIsOn()
        ui.onNodeWithText("Выполнено 2 из 3").assertIsDisplayed()
        capture("done")
    }

    @Test fun listDetailList() {
        ui.onNodeWithTag("row-1").performClick()
        ui.onNodeWithText("Задача №1").assertIsDisplayed()
        ui.onNodeWithText("2 литра, обезжиренное").assertIsDisplayed()
        capture("detail")
        ui.onNodeWithText("Назад").performClick()
        ui.onNodeWithText("Мои задачи").assertIsDisplayed()
    }

    @Test fun counterAndNavigation() {
        ui.onNodeWithText("Другие задания").performClick()
        repeat(3) { ui.onNodeWithText("Увеличить").performClick() }
        ui.onNodeWithText("Значение: 3").assertIsDisplayed()
        capture("before")
        ui.activityRule.scenario.recreate()
        ui.onNodeWithText("Значение: 3").assertIsDisplayed()
        capture("after")
        ui.onNodeWithText("Подробнее").performClick()
        ui.onNodeWithText("О счётчике").assertIsDisplayed()
        capture("info")
        ui.onNodeWithText("Назад").performClick()
        ui.onNodeWithText("Маршруты").performClick()
        capture("catalog")
        ui.onNodeWithText("Маршруты").assertIsDisplayed()
        ui.onNode(hasScrollToIndexAction()).performScrollToIndex(9)
        ui.onNodeWithText("Каменный мыс").assertIsDisplayed()
        capture("end")
    }

    @Test @Config(qualifiers = "w960dp-h600dp-land-xhdpi")
    fun twoPanes() {
        ui.onNodeWithTag("row-3").performClick()
        ui.onNodeWithTag("pane").assertIsDisplayed()
        ui.onNodeWithText("Задача №3").assertIsDisplayed()
        capture("wide")
    }

    @Test @Config(qualifiers = "w720dp-h960dp-port-xhdpi")
    fun mediumLayout() {
        ui.onNodeWithTag("row-2").performClick()
        ui.onNodeWithTag("pane").assertIsDisplayed()
        ui.onNodeWithText("Задача №2").assertIsDisplayed()
        capture("medium")
    }

    @Test fun lifecycle() {
        val scenario = ui.activityRule.scenario
        scenario.moveToState(androidx.lifecycle.Lifecycle.State.CREATED)
        scenario.moveToState(androidx.lifecycle.Lifecycle.State.RESUMED)
        scenario.recreate()
        val events = ShadowLog.getLogsForTag(MainActivity.TAG).map { it.msg }
        File("build/lifecycle.txt").writeText(events.joinToString("\n"))
        Assert.assertTrue(events.containsAll(listOf("onCreate","onStart","onResume","onPause","onStop","onDestroy")))
    }
}


```

## TodoUseCaseTest

`app/src/test/java/com/example/todolist/TodoUseCaseTest.kt`

```kotlin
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

```

## settings

`settings.gradle`

```groovy
pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement { repositories { google(); mavenCentral() } }
rootProject.name = 'Module3'
include ':app'

```
