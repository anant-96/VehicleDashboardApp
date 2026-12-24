package com.anantdesai.vehiclepractice.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.anantdesai.vehiclepractice.domain.Vehicle
import com.anantdesai.vehiclepractice.presentation.VehicleListState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleListScreen(
    state: VehicleListState,
    onRefresh: () -> Unit,
    onVehicleClick: (String) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Vehicles") },
                actions = { TextButton(onClick = onRefresh) { Text("Refresh") } },
            )
        },
    ) { padding ->
        ScreenContent(
            state.vehicles,
            state.isLoading,
            state.error,
            onRefresh,
            Modifier.padding(padding)
        ) { vehicles ->
            if (vehicles.isEmpty()) {
                Text("No vehicles found.", Modifier.padding(16.dp))
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(vehicles, key = { it.id }) { vehicle ->
                        VehicleCard(vehicle, onClick = { onVehicleClick(vehicle.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun VehicleCard(vehicle: Vehicle, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(vehicle.name, style = MaterialTheme.typography.titleMedium)
            Text(vehicle.model, style = MaterialTheme.typography.bodyMedium)
            Text("Battery ${percentText(vehicle.batteryPercent)}  •  Range ${vehicle.rangeKm.withUnit("km")}")
            Text(
                statusText(vehicle.isOnline),
                color = if (vehicle.isOnline) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outline
                },
            )
        }
    }
}
