package bi.vovota.mib.features.cart.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bi.vovota.mib.core.network.NetworkResult
import bi.vovota.mib.core.network.toFriendlyMessage
import bi.vovota.mib.features.auth.data.AuthRepository
import bi.vovota.mib.features.cart.data.CartItem
import bi.vovota.mib.features.cart.data.CartRepository
import bi.vovota.mib.features.cart.data.lineTotal
import bi.vovota.mib.features.orders.data.AddressRepository
import bi.vovota.mib.features.orders.data.OrderItemRequest
import bi.vovota.mib.features.orders.data.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CartUiState(
    val items: List<CartItem> = emptyList(),
    val total: Double = 0.0,
    val isLoggedIn: Boolean = false,
    val isPlacingOrder: Boolean = false
)

class CartViewModel(
    private val cartRepository: CartRepository,
    authRepository: AuthRepository,
    private val orderRepository: OrderRepository,
    private val addressRepository: AddressRepository
) : ViewModel() {

    private val _isPlacingOrder = MutableStateFlow(false)

    val state: StateFlow<CartUiState> = combine(
        cartRepository.items,
        authRepository.isLoggedIn,
        _isPlacingOrder
    ) { items, loggedIn, placing ->
        CartUiState(items = items, total = items.sumOf { it.lineTotal }, isLoggedIn = loggedIn, isPlacingOrder = placing)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = CartUiState(
            items = cartRepository.items.value,
            total = cartRepository.items.value.sumOf { it.lineTotal },
            isLoggedIn = authRepository.isLoggedIn.value,
            isPlacingOrder = false
        )
    )

    fun increase(item: CartItem) = cartRepository.setQuantity(item.productId, item.quantity + 1)
    fun decrease(item: CartItem) = cartRepository.setQuantity(item.productId, item.quantity - 1)
    fun remove(item: CartItem) = cartRepository.remove(item.productId)

    fun placeOrder(
        customerNotes: String? = null,
        onSuccess: (Int) -> Unit,
        onError: (String) -> Unit
    ) {
        val items = cartRepository.items.value
        if (items.isEmpty()) return

        viewModelScope.launch {
            _isPlacingOrder.value = true
            val addressId = addressRepository.getOrCreateDefaultAddressId()
            val requestItems = items.map { OrderItemRequest(productId = it.productId, quantity = it.quantity) }
            when (val result = orderRepository.createOrder(requestItems, addressId, customerNotes)) {
                is NetworkResult.Success -> {
                    _isPlacingOrder.value = false
                    cartRepository.clear()
                    onSuccess(result.data.id)
                }
                is NetworkResult.Error -> {
                    _isPlacingOrder.value = false
                    onError(result.toFriendlyMessage())
                }
                NetworkResult.Loading -> Unit
            }
        }
    }
}
