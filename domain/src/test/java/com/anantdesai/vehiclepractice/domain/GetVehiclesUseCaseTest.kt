package com.anantdesai.vehiclepractice.domain

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class GetVehiclesUseCaseTest {

    @Test
    fun `online vehicles come first and each group is sorted by name`() = runBlocking {
        val repository = repositoryReturning(
            DataResult.Success(
                listOf(vehicle("Zeta", true), vehicle("Alpha", false), vehicle("beta", true)),
            ),
        )

        val result = GetVehiclesUseCase(repository)() as DataResult.Success

        assertEquals(listOf("beta", "Zeta", "Alpha"), result.data.map { it.name })
    }

    @Test
    fun `failure is passed through unchanged`() = runBlocking {
        val failure = DataResult.Failure(DataError.SERVER)

        assertEquals(failure, GetVehiclesUseCase(repositoryReturning(failure))())
    }

    private fun vehicle(name: String, online: Boolean) = Vehicle(name, name, "M", 50, 80, online)

    private fun repositoryReturning(result: DataResult<List<Vehicle>>) = object : VehicleRepository {
        override suspend fun getVehicles() = result
        override suspend fun getVehicleDetails(id: String): DataResult<VehicleDetails> = error("unused")
    }
}
