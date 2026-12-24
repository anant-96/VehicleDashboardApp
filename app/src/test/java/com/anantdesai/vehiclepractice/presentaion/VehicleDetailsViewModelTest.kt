package com.anantdesai.vehiclepractice.presentaion

import com.anantdesai.vehiclepractice.domain.DataError
import com.anantdesai.vehiclepractice.domain.DataResult
import com.anantdesai.vehiclepractice.domain.GetVehicleDetailsUseCase
import com.anantdesai.vehiclepractice.domain.Vehicle
import com.anantdesai.vehiclepractice.domain.VehicleDetails
import com.anantdesai.vehiclepractice.domain.VehicleRepository
import com.anantdesai.vehiclepractice.presentation.VehicleDetailsState
import com.anantdesai.vehiclepractice.presentation.VehicleDetailsViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VehicleDetailsViewModelTest {

    private val details = VehicleDetails(Vehicle("1", "A", "M", 50, 80, true), 20, 100, null)
    private val repository = FakeRepository()

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `failed refresh keeps earlier data and reports the error`() = runTest {
        val viewModel = createViewModel()
        repository.respond(DataResult.Success(details))

        viewModel.refresh()
        assertEquals(VehicleDetailsState(isLoading = true, details = details), viewModel.state.value)
        repository.respond(DataResult.Failure(DataError.NO_CONNECTION))

        assertEquals(
            VehicleDetailsState(details = details, error = DataError.NO_CONNECTION),
            viewModel.state.value,
        )
    }

    @Test
    fun `not found on refresh discards earlier data`() = runTest {
        val viewModel = createViewModel()
        repository.respond(DataResult.Success(details))

        viewModel.refresh()
        repository.respond(DataResult.Failure(DataError.NOT_FOUND))

        assertEquals(VehicleDetailsState(error = DataError.NOT_FOUND), viewModel.state.value)
    }

    @Test
    fun `refresh is ignored while a request is in flight`() = runTest {
        val viewModel = createViewModel()

        viewModel.refresh()
        viewModel.refresh()

        assertEquals(1, repository.calls)
    }

    @Test
    fun `retry after an initial failure loads content`() = runTest {
        val viewModel = createViewModel()
        repository.respond(DataResult.Failure(DataError.SERVER))
        assertEquals(VehicleDetailsState(error = DataError.SERVER), viewModel.state.value)

        viewModel.refresh()
        repository.respond(DataResult.Success(details))

        assertEquals(VehicleDetailsState(details = details), viewModel.state.value)
    }

    private fun createViewModel() =
        VehicleDetailsViewModel("1", GetVehicleDetailsUseCase(repository))

    /** Each request stays pending until the test answers it. */
    private class FakeRepository : VehicleRepository {
        var calls = 0
        private var pending = CompletableDeferred<DataResult<VehicleDetails>>()

        fun respond(result: DataResult<VehicleDetails>) {
            val current = pending
            pending = CompletableDeferred()
            current.complete(result)
        }

        override suspend fun getVehicles(): DataResult<List<Vehicle>> = error("unused")

        override suspend fun getVehicleDetails(id: String): DataResult<VehicleDetails> {
            calls++
            return pending.await()
        }
    }
}
