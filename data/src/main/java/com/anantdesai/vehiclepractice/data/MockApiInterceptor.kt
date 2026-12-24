package com.anantdesai.vehiclepractice.data

import java.io.IOException
import java.time.Instant
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

/**
 * Fake server inside OkHttp. Modes: "normal", "offline" (always fails)
 * and "flaky" (every second request fails).
 */
internal class MockApiInterceptor(private val mode: String) : Interceptor {
    private var requestCount = 0

    override fun intercept(chain: Interceptor.Chain): Response {
        Thread.sleep(700) // background thread, so the UI is not blocked
        val failNow = synchronized(this) { ++requestCount % 2 == 0 }
        if (mode == "offline" || (mode == "flaky" && failNow)) throw IOException("Simulated failure")

        val request = chain.request()
        val id = request.url.pathSegments.last()
        val vehicles = vehicles()
        val body = if (id == "vehicles") vehicles.values.joinToString(",", "[", "]") else vehicles[id]

        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(if (body == null) 404 else 200)
            .message("Mock")
            .body((body ?: "{}").toResponseBody("application/json".toMediaType()))
            .build()
    }

    /** v3 is deliberately incomplete, to show missing-value handling. */
    private fun vehicles(): Map<String, String> {
        val now = Instant.now()
        return mapOf(
            "v1" to """{"id":"v1","name":"City Runner","model":"Model S1","batteryPercent":82,
                "rangeKm":148,"online":true,"speedKmh":34,"odometerKm":4210,"lastUpdated":"$now"}""",
            "v2" to """{"id":"v2","name":"Office Commute","model":"Model S1 Pro","batteryPercent":46,
                "rangeKm":96,"online":false,"speedKmh":0,"odometerKm":11875,
                "lastUpdated":"2026-12-22T18:40:00Z"}""",
            "v3" to """{"id":"v3","name":"Test Unit","model":"Model S1 Pro","online":false}""",
        )
    }
}
