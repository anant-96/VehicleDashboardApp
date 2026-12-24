package com.anantdesai.vehiclepractice.data

import kotlinx.serialization.Serializable

/** Every field is nullable: the server is not trusted to send complete records. */
@Serializable
data class VehicleDto(
    val id: String? = null,
    val name: String? = null,
    val model: String? = null,
    val batteryPercent: Int? = null,
    val rangeKm: Int? = null,
    val online: Boolean? = null,
    val speedKmh: Int? = null,
    val odometerKm: Int? = null,
    val lastUpdated: String? = null,
)
