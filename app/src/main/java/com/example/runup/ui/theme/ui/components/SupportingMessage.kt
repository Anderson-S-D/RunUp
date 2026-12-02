package com.example.runup.ui.theme.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

fun supportingMessage(messageRes: Int?): (@Composable () -> Unit)? {
    if (messageRes == null) return null
    return { Text(stringResource(messageRes)) }
}
