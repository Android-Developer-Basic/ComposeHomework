package ru.otus.composehomework.ui.task3

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import ru.otus.composehomework.MainActivity
import ru.otus.composehomework.R
import ru.otus.composehomework.data.FormResult

class Task3ScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Before
    fun openForm() {
        compose.onNodeWithText(compose.activity.getString(R.string.task3_title)).performClick()
    }

    @Test
    fun validationTracksEachFieldAndClearResetsForm() {
        compose.onNodeWithText("Отправить").performClick()
        compose.onNodeWithText("Имя не может быть пустым").assertIsDisplayed()
        compose.onNodeWithText("Email не может быть пустым").assertIsDisplayed()
        compose.onNodeWithText("Сообщение не может быть пустым").assertIsDisplayed()

        compose.onNodeWithText("Имя").performTextInput("Анна")
        compose.onNodeWithText("Имя не может быть пустым").assertDoesNotExist()
        compose.onNodeWithText("Email не может быть пустым").assertIsDisplayed()
        compose.onNodeWithText("Email").performTextInput("anna")
        compose.onNodeWithText("Сообщение").performTextInput("Привет")
        compose.onNodeWithText("Отправить").performScrollTo().performClick()
        compose.onNodeWithText("Некорректный формат email").assertIsDisplayed()
        compose.onNodeWithText("Сообщение должно содержать минимум 10 символов").assertIsDisplayed()

        compose.onNodeWithText("Очистить").performScrollTo().performClick()
        compose.onNodeWithText("Некорректный формат email").assertDoesNotExist()
        compose.onNodeWithText("Сообщение должно содержать минимум 10 символов").assertDoesNotExist()
        compose.onNodeWithText("Имя").assertTextContains("")
        compose.onNodeWithText("Email").assertTextContains("")
        compose.onNodeWithText("Сообщение").assertTextContains("")
    }

    @Test
    fun validFormShowsLoadingThenRepositoryResult() {
        compose.onNodeWithText("Имя").performTextInput("Анна")
        compose.onNodeWithText("Email").performTextInput("anna@example.org")
        compose.onNodeWithText("Сообщение").performTextInput("Проверка формы")
        compose.onNodeWithText("Отправить").performScrollTo().performClick()
        compose.onNodeWithText("Загрузка...").assertIsNotEnabled()
        compose.onNodeWithText("Очистить").assertIsNotEnabled()

        compose.waitUntil(timeoutMillis = 8_000) {
            compose.onAllNodesWithText("Загрузка...").fetchSemanticsNodes().isEmpty()
        }
        if (compose.onAllNodesWithText("Повторить").fetchSemanticsNodes().isNotEmpty()) {
            compose.onNodeWithText("Ошибка отправки данных").performScrollTo().assertIsDisplayed()
            compose.onNodeWithText("Повторить").performScrollTo().performClick()
            compose.onNodeWithText("Загрузка...").assertIsNotEnabled()
        } else {
            compose.onNodeWithText("Форма успешно отправлена!").performScrollTo().assertIsDisplayed()
            compose.onNodeWithText("ID: ", substring = true).performScrollTo().assertIsDisplayed()
        }
        compose.onNodeWithText("Сообщение").assertTextContains("Проверка формы")
    }
}

class Task3FormTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun errorPreservesInputAndRetrySendsIntent() {
        val state = Task3State(email = "anna@example.org", uiState = UiState.Error("Нет связи"))
        val intents = mutableListOf<Task3Intent>()
        compose.setContent {
            MaterialTheme { Task3Form(state) { intents.add(it) } }
        }
        compose.onNodeWithText("Email").assertTextContains(state.email)
        compose.onNodeWithText("Нет связи").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Повторить").performScrollTo().performClick()
        assertEquals(listOf(Task3Intent.RetryClicked), intents)
    }

    @Test
    fun successShowsReturnedMessageAndId() {
        val result = FormResult(id = 1752, message = "Заявка принята")
        compose.setContent {
            MaterialTheme { Task3Form(Task3State(uiState = UiState.Success(result))) {} }
        }
        compose.onNodeWithText(result.message).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("ID: 1752").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Повторить").assertDoesNotExist()
    }
}
