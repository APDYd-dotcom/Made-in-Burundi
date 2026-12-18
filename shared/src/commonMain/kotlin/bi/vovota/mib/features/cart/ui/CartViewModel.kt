package bi.vovota.mib.features.cart.ui

import androidx.lifecycle.ViewModel
import bi.vovota.mib.core.telemetry.Telemetry
import bi.vovota.mib.core.telemetry.TelemetryEvents
import androidx.lifecycle.viewModelScope
import bi.vovota.mib.core.network.NetworkResult
import bi.vovota.mib.core.network.toFriendlyMessage
import bi.vovota.mib.core.storage.StorageManager
import bi.vovota.mib.features.auth.data.AuthRepository
import bi.vovota.mib.features.cart.data.CartItem
import bi.vovota.mib.features.cart.data.CartRepository
import bi.vovota.mib.features.cart.data.lineTotal
import bi.vovota.mib.features.orders.data.Address
import bi.vovota.mib.features.orders.data.AddressInput
import bi.vovota.mib.features.orders.data.AddressRepository
import bi.vovota.mib.features.orders.data.OrderItemRequest
import bi.vovota.mib.features.orders.data.OrderRepository
import bi.vovota.mib.features.orders.data.toInput
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Delivery address part of the checkout. */
data class CheckoutState(
    val address: Address? = null,
    val isLoadingAddress: Boolean = false,
    val isAddressFormOpen: Boolean = false,
    val isSavingAddress: Boolean = false,
    val isPlacingOrder: Boolean = false
)

data class CartUiState(
    val items: List<CartItem> = emptyList(),
    val total: Double = 0.0,
    val isLoggedIn: Boolean = false,
    val checkout: CheckoutState = CheckoutState()
)

sealed interface CartEvent {
    data class OrderCreated(val orderId: Int) : CartEvent
    data class Error(val message: String) : CartEvent
}

class CartViewModel(
    private val cartRepository: CartRepository,
    authRepository: AuthRepository,
    private val orderRepository: OrderRepository,
    private val addressRepository: AddressRepository,
    private val storage: StorageManager
) : ViewModel() {

    private val checkout = MutableStateFlow(CheckoutState())
    private val _events = Channel<CartEvent>(Channel.BUFFERED)
    val events: Flow<CartEvent> = _events.receiveAsFlow()

    /** Place the order right after the address is saved, when the form was opened by "Place order". */
    private var orderAfterAddress = false

    val state: StateFlow<CartUiState> = combine(
        cartRepository.items,
        authRepository.isLoggedIn,
        checkout
    ) { items, loggedIn, checkoutState ->
        CartUiState(items = items, total = items.sumOf { it.lineTotal }, isLoggedIn = loggedIn, checkout = checkoutState)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = CartUiState(
            items = cartRepository.items.value,
            total = cartRepository.items.value.sumOf { it.lineTotal },
            isLoggedIn = authRepository.isLoggedIn.value
        )
    )

    init {
        viewModelScope.launch {
            authRepository.isLoggedIn.collect { loggedIn ->
                if (loggedIn) loadAddress() else checkout.value = CheckoutState()
            }
        }
    }

    fun increase(item: CartItem) = cartRepository.setQuantity(item.productId, item.quantity + 1)
    fun decrease(item: CartItem) = cartRepository.setQuantity(item.productId, item.quantity - 1)
    fun remove(item: CartItem) = cartRepository.remove(item.productId)

    fun loadAddress() {
        viewModelScope.launch {
            checkout.update { it.copy(isLoadingAddress = true) }
            val result = addressRepository.getDefaultAddress()
            checkout.update {
                it.copy(
                    isLoadingAddress = false,
                    address = (result as? NetworkResult.Success)?.data ?: it.address
                )
            }
        }
    }

    /** Values to show in the address form: the current address, or a blank one with the user's name. */
    fun addressFormDefaults(): AddressInput =
        checkout.value.address?.toInput() ?: AddressInput(
            recipientName = storage.getUserName().orEmpty(),
            phoneNumber = "",
            province = "",
            commune = ""
        )

    fun openAddressForm() = checkout.update { it.copy(isAddressFormOpen = true) }

    fun closeAddressForm() {
        orderAfterAddress = false
        checkout.update { it.copy(isAddressFormOpen = false) }
    }

    fun saveAddress(input: AddressInput) {
        if (!input.isComplete || checkout.value.isSavingAddress) return
        viewModelScope.launch {
            checkout.update { it.copy(isSavingAddress = true) }
            val existing = checkout.value.address
            val result = if (existing != null) {
                addressRepository.updateAddress(existing.id, input.copy(isDefault = true))
            } else {
                addressRepository.createAddress(input.copy(isDefault = true))
            }
            when (result) {
                is NetworkResult.Success -> {
                    checkout.update { it.copy(address = result.data, isSavingAddress = false, isAddressFormOpen = false) }
                    if (orderAfterAddress) {
                        orderAfterAddress = false
                        placeOrder()
                    }
                }
                is NetworkResult.Error -> {
                    checkout.update { it.copy(isSavingAddress = false) }
                    _events.send(CartEvent.Error(result.toFriendlyMessage()))
                }
                NetworkResult.Loading -> Unit
            }
        }
    }

    fun placeOrder(customerNotes: String? = null) {
        val items = cartRepository.items.value
        if (items.isEmpty() || checkout.value.isPlacingOrder) return

        val address = checkout.value.address
        if (address == null) {
            // The server needs an address: ask for one, then come back here.
            orderAfterAddress = true
            openAddressForm()
            return
        }

        viewModelScope.launch {
            checkout.update { it.copy(isPlacingOrder = true) }
            val requestItems = items.map { OrderItemRequest(productId = it.productId, quantity = it.quantity) }
            val result = orderRepository.createOrder(requestItems, address.id, customerNotes)
            checkout.update { it.copy(isPlacingOrder = false) }
            when (result) {
                is NetworkResult.Success -> {
                    Telemetry.logEvent(
                        TelemetryEvents.PURCHASE,
                        mapOf(
                            "transaction_id" to result.data.id.toString(),
                            "value" to items.sumOf { it.lineTotal },
                            "currency" to "BIF",
                            "items" to items.size
                        )
                    )
                    cartRepository.clear()
                    _events.send(CartEvent.OrderCreated(result.data.id))
                }
                is NetworkResult.Error -> _events.send(CartEvent.Error(result.toFriendlyMessage()))
                NetworkResult.Loading -> Unit
            }
        }
    }
}
