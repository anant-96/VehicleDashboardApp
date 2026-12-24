package com.anantdesai.vehiclepractice.data

import android.os.Build
import androidx.annotation.RequiresApi
import com.anantdesai.vehiclepractice.domain.DataError
import com.anantdesai.vehiclepractice.domain.DataResult
import com.anantdesai.vehiclepractice.domain.Vehicle
import com.anantdesai.vehiclepractice.domain.VehicleDetails
import com.anantdesai.vehiclepractice.domain.VehicleRepository
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

/** Retrofit suspend functions are already main-safe, so no dispatcher switch is needed. */
class VehicleRepositoryImpl(private val api: VehicleApi) : VehicleRepository {

    override suspend fun getVehicles(): DataResult<List<Vehicle>> = safeCall {
        val records = api.getVehicles()
        // Duplicate ids would crash a keyed LazyColumn.
        val vehicles = records.mapNotNull { it.toVehicle() }.distinctBy { it.id }
        if (records.isNotEmpty() && vehicles.isEmpty()) {
            DataResult.Failure(DataError.INVALID_DATA)
        } else {
            DataResult.Success(vehicles)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun getVehicleDetails(id: String): DataResult<VehicleDetails> = safeCall {
        val details = api.getVehicle(id).toDetails()
        if (details == null || details.vehicle.id != id) {
            DataResult.Failure(DataError.INVALID_DATA)
        } else {
            DataResult.Success(details)
        }
    }

    private suspend fun <T> safeCall(block: suspend () -> DataResult<T>): DataResult<T> =
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            DataResult.Failure(e.toDataError())
        }

    private fun Exception.toDataError(): DataError = when (this) {
        is HttpException -> when (code()) {
            404 -> DataError.NOT_FOUND
            in 500..599 -> DataError.SERVER
            else -> DataError.UNKNOWN
        }
        is SerializationException -> DataError.INVALID_DATA
        is IOException -> DataError.NO_CONNECTION
        else -> DataError.UNKNOWN
    }
}
