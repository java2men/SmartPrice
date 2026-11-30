package ru.embtlab.smartprice.core.ui.components

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.collectLatest

@Composable
fun rememberSyncedTextFieldState(
    value: String,
    isExternalSyncEnabled: Boolean = true,
    onValueChange: (String) -> Unit
): TextFieldState {
    val state = rememberTextFieldState(initialText = value)
    val currentValue by rememberUpdatedState(value)
    val currentOnValueChange by rememberUpdatedState(onValueChange)

    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }.collectLatest { newText ->
            if (newText != currentValue) {
                currentOnValueChange(newText)
            }
        }
    }

    LaunchedEffect(value, isExternalSyncEnabled) {
        if (isExternalSyncEnabled && state.text.toString() != value) {
            state.setTextAndPlaceCursorAtEnd(value)
        }
    }

    return state
}
