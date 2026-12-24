package com.anantdesai.vehiclepractice.data

import com.anantdesai.vehiclepractice.domain.Vehicle
import com.anantdesai.vehiclepractice.domain.VehicleDetails
import java.time.Instant
import java.time.format.DateTimeParseException

/** Returns null when the record cannot be identified, so it cannot be shown or opened. */
internal fun VehicleDto.toVehicle(): Vehicle? {
    val safeId = id?.takeIf { it.isNotBlank() } ?: return null
    val safeName = name?.takeIf { it.isNotBlank() } ?: return null
    return Vehicle(
        id = safeId,
        name = safeName,
        model = model?.takeIf { it.isNotBlank() } ?: "Unknown model",
        batteryPercent = batteryPercent?.takeIf { it in 0..100 },
        rangeKm = rangeKm?.takeIf { it >= 0 },
        isOnline = online == true,
    )
}

internal fun VehicleDto.toDetails(): VehicleDetails? {
    val vehicle = toVehicle() ?: return null
    return VehicleDetails(
        vehicle = vehicle,
        speedKmh = speedKmh?.takeIf { it >= 0 },
        odometerKm = odometerKm?.takeIf { it >= 0 },
        lastUpdated = lastUpdated?.let(::parseInstant),
    )
}

private fun parseInstant(value: String): Instant? =
    try {
        Instant.parse(value)
    } catch (_: DateTimeParseException) {
        null
    }
