package com.anantdesai.vehiclepractice.data

import com.anantdesai.vehiclepractice.domain.DataError
import com.anantdesai.vehiclepractice.domain.DataResult
import kotlinx.coroutines.runBlocking
import org.junit.Assert
import org.junit.Test
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

class VehicleRepositoryImplTest {

    @Test
    fun `unusable records are dropped and impossible values become null`() = runBlocking {
        val repository = repository {
            listOf(
                VehicleDto(id = "1", name = "A", batteryPercent = 140, rangeKm = -5),
                VehicleDto(id = "1", name = "Duplicate"),
                VehicleDto(id = null, name = "No id"),
            )
        }

        val vehicle = (repository.getVehicles() as DataResult.Success).data.single()

        Assert.assertNull(vehicle.batteryPercent)
        Assert.assertNull(vehicle.rangeKm)
        Assert.assertEquals("Unknown model", vehicle.model)
        Assert.assertEquals(false, vehicle.isOnline)
    }

    @Test
    fun `a response with only unusable records is invalid, not empty`() = runBlocking {
        val result = repository { listOf(VehicleDto()) }.getVehicles()

        Assert.assertEquals(DataResult.Failure(DataError.INVALID_DATA), result)
    }

    @Test
    fun `network failure is reported as no connection`() = runBlocking {
        val result = repository { throw IOException() }.getVehicles()

        Assert.assertEquals(DataResult.Failure(DataError.NO_CONNECTION), result)
    }

    @Test
    fun `cancellation is not swallowed`() {
        val repository = repository { throw CancellationException() }

        Assert.assertThrows(CancellationException::class.java) {
            runBlocking { repository.getVehicles() }
        }
    }

    private fun repository(list: () -> List<VehicleDto>) = VehicleRepositoryImpl(
        object : VehicleApi {
            override suspend fun getVehicles() = list()
            override suspend fun getVehicle(id: String): VehicleDto = error("unused")
        },
    )
}
