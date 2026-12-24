package com.anantdesai.vehiclepractice.domain

/** Online vehicles first, then alphabetical, so reachable vehicles are easiest to find. */
class GetVehiclesUseCase(private val repository: VehicleRepository) {
    suspend operator fun invoke(): DataResult<List<Vehicle>> =
        when (val result = repository.getVehicles()) {
            is DataResult.Success -> DataResult.Success(
                result.data.sortedWith(
                    compareByDescending<Vehicle> { it.isOnline }.thenBy { it.name.lowercase() },
                ),
            )
            is DataResult.Failure -> result
        }
}

class GetVehicleDetailsUseCase(private val repository: VehicleRepository) {
    suspend operator fun invoke(id: String): DataResult<VehicleDetails> =
        repository.getVehicleDetails(id)
}
