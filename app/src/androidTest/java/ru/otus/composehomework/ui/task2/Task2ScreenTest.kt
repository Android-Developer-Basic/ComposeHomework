package ru.otus.composehomework.ui.task2

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import ru.otus.composehomework.MainActivity
import ru.otus.composehomework.R

class Task2ScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun eachClickUpdatesCounterAndTitle() {
        val activity = compose.activity
        assertEquals("ru", activity.resources.configuration.locales[0].language)
        compose.onNodeWithText(activity.getString(R.string.task2_title)).performClick()
        compose.onNodeWithText(activity.getString(R.string.welcome_text)).assertIsDisplayed()
        compose.onNodeWithText(activity.getString(R.string.counter, 0)).assertIsDisplayed()

        val button = compose.onNodeWithText(activity.getString(R.string.click_me))
        for (count in 1..22) {
            button.performClick()
            compose.onNodeWithText(activity.getString(R.string.counter, count)).assertIsDisplayed()
            val word = if (count in 2..4 || count == 22) "раза" else "раз"
            compose.onNodeWithText("Кнопка нажата $count $word!").assertIsDisplayed()
        }
    }
}
