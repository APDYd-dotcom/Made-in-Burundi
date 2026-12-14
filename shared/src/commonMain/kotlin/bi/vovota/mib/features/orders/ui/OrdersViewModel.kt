package bi.vovota.mib.features.orders.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bi.vovota.mib.core.network.NetworkResult
import bi.vovota.mib.core.network.toFriendlyMessage
import bi.vovota.mib.features.auth.data.AuthRepository
import bi.vovota.mib.features.orders.data.Order
import bi.vovota.mib.features.orders.data.OrderRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OrdersUiState(
    val isLoggedIn: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val orders: List<Order> = emptyList()
)

class OrdersViewModel(
    private val orderRepository: OrderRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(OrdersUiState(isLoggedIn = authRepository.isLoggedIn.value))
    val state: StateFlow<OrdersUiState> = _state.asStateFlow()

    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            authRepository.isLoggedIn.collect { loggedIn ->
                if (loggedIn) {
                    _state.update { it.copy(isLoggedIn = true) }
                    load()
                } else {
                    loadJob?.cancel()
                    _state.value = OrdersUiState(isLoggedIn = false)
                }
            }
        }
    }

    fun refresh() {
        if (_state.value.isLoggedIn) load()
    }

    fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.update { it.copy(isLoading = it.orders.isEmpty(), errorMessage = null) }

            when (val result = orderRepository.getOrders()) {
                is NetworkResult.Success -> _state.update {
                    it.copy(
                        isLoading = false,
                        orders = result.data.sortedByDescending { order -> order.createdAt.orEmpty() }
                    )
                }
                is NetworkResult.Error -> {
                    if (result.statusCode == 401) {
                        authRepository.logout()
                    } else {
                        _state.update { it.copy(isLoading = false, errorMessage = result.toFriendlyMessage()) }
                    }
                }
                NetworkResult.Loading -> Unit
            }
        }
    }
}
