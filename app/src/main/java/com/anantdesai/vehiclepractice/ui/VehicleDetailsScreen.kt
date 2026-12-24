package com.anantdesai.vehiclepractice.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.anantdesai.vehiclepractice.presentation.VehicleDetailsState
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleDetailsScreen(
    state: VehicleDetailsState,
    onRefresh: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Vehicle details") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } },
                actions = { TextButton(onClick = onRefresh) { Text("Refresh") } },
            )
        },
    ) { padding ->
        ScreenContent(
            state.details,
            state.isLoading,
            state.error,
            onRefresh,
            Modifier.padding(padding)
        ) { details ->
            val vehicle = details.vehicle
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(vehicle.name, style = MaterialTheme.typography.headlineSmall)
                Text(vehicle.model, style = MaterialTheme.typography.titleMedium)
                if (!vehicle.isOnline) {
                    Text("Vehicle is offline. Values are the last ones reported.")
                }
                HorizontalDivider()
                Reading(
                    "Battery",
                    percentText(vehicle.batteryPercent)
                )
                Reading("Estimated range", vehicle.rangeKm.withUnit("km"))
                // A last-known speed must not be presented as the current speed.
                Reading(
                    "Current speed",
                    details.speedKmh.takeIf { vehicle.isOnline }.withUnit("km/h")
                )
                Reading("Odometer", details.odometerKm.withUnit("km"))
                Reading(
                    "Connectivity",
                    statusText(vehicle.isOnline)
                )
                Reading("Last updated", details.lastUpdated.formatted())
            }
        }
    }
}

@Composable
private fun Reading(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label)
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}

private fun Instant?.formatted(): String =
    if (this == null) {
        "—"
    } else {
        DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM)
            .withZone(ZoneId.systemDefault())
            .format(this)
    }
