package bi.vovota.mib.features.cart.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bi.vovota.mib.features.auth.data.AuthRepository
import bi.vovota.mib.features.cart.data.CartItem
import bi.vovota.mib.features.cart.data.CartRepository
import bi.vovota.mib.features.cart.data.lineTotal
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class CartUiState(
    val items: List<CartItem> = emptyList(),
    val total: Double = 0.0,
    val isLoggedIn: Boolean = false
)

class CartViewModel(
    private val cartRepository: CartRepository,
    authRepository: AuthRepository
) : ViewModel() {

    val state: StateFlow<CartUiState> = combine(
        cartRepository.items,
        authRepository.isLoggedIn
    ) { items, loggedIn ->
        CartUiState(items = items, total = items.sumOf { it.lineTotal }, isLoggedIn = loggedIn)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = CartUiState(
            items = cartRepository.items.value,
            total = cartRepository.items.value.sumOf { it.lineTotal },
            isLoggedIn = authRepository.isLoggedIn.value
        )
    )

    fun increase(item: CartItem) = cartRepository.setQuantity(item.productId, item.quantity + 1)
    fun decrease(item: CartItem) = cartRepository.setQuantity(item.productId, item.quantity - 1)
    fun remove(item: CartItem) = cartRepository.remove(item.productId)
}
