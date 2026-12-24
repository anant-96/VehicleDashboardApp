package com.anantdesai.vehiclepractice.domain

import java.time.Instant

data class Vehicle(
    val id: String,
    val name: String,
    val model: String,
    val batteryPercent: Int?,
    val rangeKm: Int?,
    val isOnline: Boolean,
)

data class VehicleDetails(
    val vehicle: Vehicle,
    val speedKmh: Int?,
    val odometerKm: Int?,
    val lastUpdated: Instant?,
)
