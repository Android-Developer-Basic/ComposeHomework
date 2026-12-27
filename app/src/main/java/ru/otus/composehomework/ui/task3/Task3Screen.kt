package ru.otus.composehomework.ui.task3

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.otus.composehomework.R

@Composable
fun Task3Screen(viewModel: Task3ViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()
    Task3Form(state, viewModel::handleIntent)
}

@Composable
internal fun Task3Form(state: Task3State, onIntent: (Task3Intent) -> Unit) {
    val focusManager = LocalFocusManager.current
    val loading = state.uiState is UiState.Loading
    val errors = state.validationErrors?.errors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.feedback_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        FormField(
            label = R.string.name_label,
            value = state.name,
            error = errors?.get(FieldType.NAME),
            enabled = !loading,
            onValueChange = { onIntent(Task3Intent.NameChanged(it)) }
        )
        FormField(
            label = R.string.email_label,
            value = state.email,
            error = errors?.get(FieldType.EMAIL),
            enabled = !loading,
            keyboardType = KeyboardType.Email,
            onValueChange = { onIntent(Task3Intent.EmailChanged(it)) }
        )
        FormField(
            label = R.string.message_label,
            value = state.message,
            error = errors?.get(FieldType.MESSAGE),
            enabled = !loading,
            multiline = true,
            onValueChange = { onIntent(Task3Intent.MessageChanged(it)) }
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    focusManager.clearFocus()
                    onIntent(Task3Intent.SubmitClicked)
                },
                enabled = !loading,
                modifier = Modifier.weight(1f)
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                    Text(stringResource(R.string.loading), Modifier.padding(start = 8.dp))
                } else {
                    Text(stringResource(R.string.submit))
                }
            }
            OutlinedButton(
                onClick = {
                    focusManager.clearFocus()
                    onIntent(Task3Intent.ClearClicked)
                },
                enabled = !loading
            ) {
                Text(stringResource(R.string.clear))
            }
        }

        when (val status = state.uiState) {
            is UiState.Success -> ResultCard(isError = false) {
                Text(status.result.message)
                Text(
                    text = stringResource(R.string.submission_id, status.result.id),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            is UiState.Error -> ResultCard(isError = true) {
                Text(status.message)
                Button(
                    onClick = {
                        focusManager.clearFocus()
                        onIntent(Task3Intent.RetryClicked)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.retry))
                }
            }
            UiState.Idle, UiState.Loading, is UiState.ValidationError -> Unit
        }
    }
}

@Composable
private fun FormField(
    @StringRes label: Int,
    value: String,
    error: String?,
    enabled: Boolean,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    multiline: Boolean = false
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        label = { Text(stringResource(label)) },
        singleLine = !multiline,
        minLines = if (multiline) 4 else 1,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = if (multiline) ImeAction.Default else ImeAction.Next
        ),
        isError = error != null,
        supportingText = error?.let { { Text(it) } }
    )
}

@Composable
private fun ResultCard(isError: Boolean, content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
        colors = CardDefaults.cardColors(
            containerColor = if (isError) colors.errorContainer else colors.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(if (isError) R.string.submit_error else R.string.submit_success),
                style = MaterialTheme.typography.titleMedium
            )
            content()
        }
    }
}

@Preview(showBackground = true, locale = "ru")
@Composable
private fun Task3ScreenPreview() {
    MaterialTheme {
        Task3Form(Task3State()) {}
    }
}
