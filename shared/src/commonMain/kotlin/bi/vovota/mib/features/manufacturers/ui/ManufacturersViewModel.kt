package bi.vovota.mib.features.manufacturers.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bi.vovota.mib.core.network.NetworkResult
import bi.vovota.mib.core.network.toFriendlyMessage
import bi.vovota.mib.features.manufacturers.data.Manufacturer
import bi.vovota.mib.features.manufacturers.data.ManufacturerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ManufacturersUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val manufacturers: List<Manufacturer> = emptyList()
)

class ManufacturersViewModel(
    private val repository: ManufacturerRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ManufacturersUiState())
    val state: StateFlow<ManufacturersUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.getManufacturers(forceRefresh = true)) {
                is NetworkResult.Success -> _state.update {
                    it.copy(isLoading = false, manufacturers = result.data)
                }
                is NetworkResult.Error -> _state.update {
                    it.copy(isLoading = false, errorMessage = result.toFriendlyMessage())
                }
                NetworkResult.Loading -> Unit
            }
        }
    }
}
