package com.anantdesai.vehiclepractice.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.anantdesai.vehiclepractice.domain.DataError

/** Shows data if there is any, otherwise a spinner or an error with Retry. */
@Composable
fun <T> ScreenContent(
    data: T?,
    isLoading: Boolean,
    error: DataError?,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit,
) {
    if (data != null) {
        Column(modifier.fillMaxSize()) {
            if (isLoading) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (error != null) {
                Text(
                    text = "${error.message()} Showing earlier data.",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp),
                )
            }
            content(data)
        }
    } else {
        Column(
            modifier = modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (error != null) {
                Text(error.message())
                Button(onClick = onRetry) { Text("Retry") }
            } else {
                CircularProgressIndicator()
            }
        }
    }
}

private fun DataError.message(): String = when (this) {
    DataError.NO_CONNECTION -> "No connection."
    DataError.NOT_FOUND -> "Vehicle not found."
    DataError.SERVER -> "Server error."
    DataError.INVALID_DATA -> "Unreadable data."
    DataError.UNKNOWN -> "Something went wrong."
}

fun Int?.withUnit(unit: String): String = if (this == null) "—" else "$this $unit"

fun percentText(value: Int?): String = if (value == null) "—" else "$value%"

fun statusText(isOnline: Boolean): String = if (isOnline) "Online" else "Offline"
