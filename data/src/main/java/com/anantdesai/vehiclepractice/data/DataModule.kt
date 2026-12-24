package com.anantdesai.vehiclepractice.data

import com.anantdesai.vehiclepractice.domain.VehicleRepository
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/** Builds the repository. Pass mockMode "off" to call a real server. */
fun createVehicleRepository(baseUrl: String, mockMode: String): VehicleRepository {
    val client = OkHttpClient.Builder()
        .apply { if (mockMode != "off") addInterceptor(MockApiInterceptor(mockMode)) }
        .build()
    val json = Json { ignoreUnknownKeys = true }
    return VehicleRepositoryImpl(
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(VehicleApi::class.java),
    )
}
