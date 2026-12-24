package com.anantdesai.vehiclepractice

import android.app.Application
import com.anantdesai.vehiclepractice.data.createVehicleRepository
import com.anantdesai.vehiclepractice.domain.GetVehicleDetailsUseCase
import com.anantdesai.vehiclepractice.domain.GetVehiclesUseCase
import kotlin.getValue

/** Manual dependency injection: objects are created once, here. */
class VehicleApp : Application() {
    private val repository by lazy {
        createVehicleRepository(BuildConfig.API_BASE_URL, BuildConfig.MOCK_MODE)
    }
    val getVehicles by lazy { GetVehiclesUseCase(repository) }
    val getVehicleDetails by lazy { GetVehicleDetailsUseCase(repository) }
}
