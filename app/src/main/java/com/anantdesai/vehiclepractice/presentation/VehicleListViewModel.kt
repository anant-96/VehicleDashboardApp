package com.anantdesai.vehiclepractice.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anantdesai.vehiclepractice.domain.DataError
import com.anantdesai.vehiclepractice.domain.DataResult
import com.anantdesai.vehiclepractice.domain.GetVehiclesUseCase
import com.anantdesai.vehiclepractice.domain.Vehicle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** [vehicles] is null until the first successful load. */
data class VehicleListState(
    val isLoading: Boolean = false,
    val vehicles: List<Vehicle>? = null,
    val error: DataError? = null,
)

class VehicleListViewModel(private val getVehicles: GetVehiclesUseCase) : ViewModel() {

    private val _state = MutableStateFlow(VehicleListState())
    val state: StateFlow<VehicleListState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        if (_state.value.isLoading) return // ignore repeated taps
        _state.value = _state.value.copy(isLoading = true, error = null)

        viewModelScope.launch {
            _state.value = when (val result = getVehicles()) {
                is DataResult.Success -> VehicleListState(vehicles = result.data)
                // copy() keeps the earlier list on screen
                is DataResult.Failure -> _state.value.copy(isLoading = false, error = result.error)
            }
        }
    }
}
