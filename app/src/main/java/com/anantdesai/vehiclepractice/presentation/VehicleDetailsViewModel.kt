package com.anantdesai.vehiclepractice.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anantdesai.vehiclepractice.domain.DataError
import com.anantdesai.vehiclepractice.domain.DataResult
import com.anantdesai.vehiclepractice.domain.GetVehicleDetailsUseCase
import com.anantdesai.vehiclepractice.domain.VehicleDetails
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** [details] is null until the first successful load. */
data class VehicleDetailsState(
    val isLoading: Boolean = false,
    val details: VehicleDetails? = null,
    val error: DataError? = null,
)

class VehicleDetailsViewModel(
    private val vehicleId: String,
    private val getVehicleDetails: GetVehicleDetailsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(VehicleDetailsState())
    val state: StateFlow<VehicleDetailsState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        if (_state.value.isLoading) return // ignore repeated taps
        _state.value = _state.value.copy(isLoading = true, error = null)

        viewModelScope.launch {
            _state.value = when (val result = getVehicleDetails(vehicleId)) {
                is DataResult.Success -> VehicleDetailsState(details = result.data)
                is DataResult.Failure -> VehicleDetailsState(
                    // A vehicle that no longer exists must not stay on screen.
                    details = _state.value.details.takeIf { result.error != DataError.NOT_FOUND },
                    error = result.error,
                )
            }
        }
    }
}
