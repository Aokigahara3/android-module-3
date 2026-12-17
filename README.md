# Модуль 3. Практические задания 1–8

Учебное приложение на Kotlin и Jetpack Compose. На главном экране откройте задачу или переключите её флажок. На широком экране справа появится панель подробностей. Кнопка «Другие задания» открывает счётчик, справку и каталог «Маршруты».

## Исходный код и тесты

| Задание | Что открыть |
| --- | --- |
| 1. Список маршрутов | [Карточки и LazyColumn](app/src/main/java/com/example/todolist/presentation/ui/screen/Exercises.kt) |
| 2. Оформление | [Цвета, шрифты и формы](app/src/main/java/com/example/todolist/ui/theme) |
| 3. Жизненный цикл | [MainActivity.kt](app/src/main/java/com/example/todolist/MainActivity.kt) |
| 4. Счётчик | [CounterViewModel.kt](app/src/main/java/com/example/todolist/presentation/viewmodel/CounterViewModel.kt) |
| 5. Навигация | [ModuleNav.kt](app/src/main/java/com/example/todolist/navigation/ModuleNav.kt) |
| 6. Адаптивный интерфейс | [TodoScreens.kt](app/src/main/java/com/example/todolist/presentation/ui/screen/TodoScreens.kt) |
| 7. Список дел | [Данные](app/src/main/java/com/example/todolist/data), [бизнес-логика](app/src/main/java/com/example/todolist/domain), [интерфейс](app/src/main/java/com/example/todolist/presentation) и [todos.json](app/src/main/assets/todos.json) |
| 8. Тестирование | [Модульные тесты](app/src/test/java/com/example/todolist/TodoUseCaseTest.kt) и [тесты интерфейса](app/src/test/java/com/example/todolist/TodoUiTest.kt) |

[Архив проекта](android-module-3.zip) · [Весь код на одной странице](Sources.md)

## Запуск

Клонируйте репозиторий или распакуйте архив проекта. В Android Studio откройте папку, в которой находится `settings.gradle`. Нужны JDK 17, Android SDK Platform 35 и Build Tools 34.0.0. Дождитесь синхронизации Gradle, выберите устройство с API 24 или выше и запустите app.

В PowerShell из корня проекта выполните `.\gradlew.bat assembleDebug testDebugUnitTest`. При первом запуске нужен интернет для загрузки зависимостей. APK появится в app/build/outputs/apk/debug, результаты JUnit в app/build/reports/tests/testDebugUnitTest/index.html, снимки экранов в app/build/screens.

## Задания

1. Каталог из девяти карточек в LazyColumn — presentation/ui/screen/Exercises.kt.
2. Светлая и тёмная палитры, шрифт Montserrat и скругления — ui/theme и res/font. Лицензия шрифта приведена в OFL.txt.
3. Жизненный цикл MainActivity — фильтр Logcat `tag:Module3Lifecycle`.
4. Счётчик хранится в CounterViewModel. Нажмите «Увеличить» и поверните экран.
5. Навигация Home → Details — кнопка «Подробнее» в практикуме.
6. В Compact используется одна колонка, в Medium и Expanded — две.
7. TodoList читает app/src/main/assets/todos.json. Пакеты data, domain и presentation разделяют доступ к данным, бизнес-логику и интерфейс. Изменения хранятся в памяти до завершения процесса.
8. В app/src/test находятся TodoUseCaseTest и TodoUiTest. Для проверок Compose используется Robolectric с Android API 34. Эмулятор для этих тестов не требуется.
