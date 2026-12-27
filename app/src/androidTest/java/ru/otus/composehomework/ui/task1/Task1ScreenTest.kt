package ru.otus.composehomework.ui.task1

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test
import ru.otus.composehomework.MainActivity
import ru.otus.composehomework.R

class Task1ScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun clickReplacesWelcomeText() {
        val welcome = compose.activity.getString(R.string.welcome_text)
        val clicked = compose.activity.getString(R.string.button_clicked)

        compose.onNodeWithText(compose.activity.getString(R.string.task1_title)).performClick()
        compose.onNodeWithText(welcome).assertIsDisplayed()
        compose.onNodeWithText(compose.activity.getString(R.string.click_me)).performClick()
        compose.onNodeWithText(clicked).assertIsDisplayed()
        compose.onNodeWithText(welcome).assertDoesNotExist()
    }
}
