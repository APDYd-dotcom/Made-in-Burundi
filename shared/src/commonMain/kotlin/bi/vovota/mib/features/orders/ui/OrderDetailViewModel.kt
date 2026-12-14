package bi.vovota.mib.features.orders.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bi.vovota.mib.core.network.NetworkResult
import bi.vovota.mib.core.network.toFriendlyMessage
import bi.vovota.mib.features.orders.data.Order
import bi.vovota.mib.features.orders.data.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class OrderDetailUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val order: Order? = null
)

class OrderDetailViewModel(
    private val repository: OrderRepository
) : ViewModel() {

    private val _state = MutableStateFlow(OrderDetailUiState())
    val state: StateFlow<OrderDetailUiState> = _state.asStateFlow()

    private var loadedId: Int? = null

    fun load(id: Int, force: Boolean = false) {
        if (!force && loadedId == id) return
        loadedId = id

        viewModelScope.launch {
            _state.value = OrderDetailUiState(isLoading = true)
            _state.value = when (val result = repository.getOrder(id)) {
                is NetworkResult.Success -> OrderDetailUiState(isLoading = false, order = result.data)
                is NetworkResult.Error -> OrderDetailUiState(isLoading = false, errorMessage = result.toFriendlyMessage())
                NetworkResult.Loading -> OrderDetailUiState(isLoading = true)
            }
        }
    }
}
