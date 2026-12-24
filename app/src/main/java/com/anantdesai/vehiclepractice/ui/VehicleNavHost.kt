package com.anantdesai.vehiclepractice.ui

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.anantdesai.vehiclepractice.VehicleApp
import com.anantdesai.vehiclepractice.presentation.VehicleDetailsViewModel
import com.anantdesai.vehiclepractice.presentation.VehicleListViewModel

@Composable
fun VehicleNavHost(app: VehicleApp) {
    val navController = rememberNavController()

    NavHost(navController, startDestination = "vehicles") {
        composable("vehicles") {
            val viewModel: VehicleListViewModel = viewModel(
                factory = viewModelFactory { initializer { VehicleListViewModel(app.getVehicles) } },
            )
            val state by viewModel.state.collectAsStateWithLifecycle()
            VehicleListScreen(
                state = state,
                onRefresh = viewModel::refresh,
                onVehicleClick = { id ->
                    // launchSingleTop stops a double tap opening the screen twice.
                    navController.navigate("vehicles/${Uri.encode(id)}") { launchSingleTop = true }
                },
            )
        }
        composable("vehicles/{vehicleId}") { entry ->
            val id = requireNotNull(entry.arguments?.getString("vehicleId"))
            val viewModel: VehicleDetailsViewModel = viewModel(
                factory = viewModelFactory {
                    initializer { VehicleDetailsViewModel(id, app.getVehicleDetails) }
                },
            )
            val state by viewModel.state.collectAsStateWithLifecycle()
            VehicleDetailsScreen(
                state = state,
                onRefresh = viewModel::refresh,
                onBack = dropUnlessResumed { navController.popBackStack() },
            )
        }
    }
}
