package com.anantdesai.vehiclepractice.domain

interface VehicleRepository {
    suspend fun getVehicles(): DataResult<List<Vehicle>>
    suspend fun getVehicleDetails(id: String): DataResult<VehicleDetails>
}
