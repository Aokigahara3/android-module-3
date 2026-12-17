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

