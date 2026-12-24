package com.anantdesai.vehiclepractice

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.anantdesai.vehiclepractice.ui.theme.VehiclePracticeTheme


data class Vehicle(
    val id: String,
    val name: String,
    val model: String,
    val battery: Int,
    val rangeKm: Int,
    val isOnline: Boolean,
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val vehicles = listOf(
            Vehicle("1", "City Runner", "Model S1", 82, 148, true),
            Vehicle("2", "Office Commute", "Model S1 Pro", 46, 96, false),
        )

        setContent {
            VehiclePracticeTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        VehicleList(
                            vehicles = vehicles,
                            onClick = { vehicle ->
                                Log.d("MainActivity", "Clicked ${vehicle.name}")
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VehicleList(vehicles: List<Vehicle>, onClick: (Vehicle) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(vehicles, key = { it.id }) { vehicle ->
            VehicleItem(vehicle, onClick = { onClick(vehicle) })
        }
    }
}

@Composable
fun VehicleItem(vehicle: Vehicle, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(vehicle.name, style = MaterialTheme.typography.titleMedium)
            Text(vehicle.model)
            Text("Battery: ${vehicle.battery}%  |  Range: ${vehicle.rangeKm} km")
            Text(if (vehicle.isOnline) "Online" else "Offline")
        }
    }
}
