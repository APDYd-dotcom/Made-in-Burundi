package bi.vovota.mib.features.products.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bi.vovota.mib.core.network.NetworkResult
import bi.vovota.mib.core.network.toFriendlyMessage
import bi.vovota.mib.features.cart.data.CartRepository
import bi.vovota.mib.features.manufacturers.data.Manufacturer
import bi.vovota.mib.features.manufacturers.data.ManufacturerRepository
import bi.vovota.mib.features.products.data.Product
import bi.vovota.mib.features.products.data.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProductDetailUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val product: Product? = null,
    val manufacturer: Manufacturer? = null
)

class ProductDetailViewModel(
    private val productRepository: ProductRepository,
    private val manufacturerRepository: ManufacturerRepository,
    private val cartRepository: CartRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ProductDetailUiState())
    val state: StateFlow<ProductDetailUiState> = _state.asStateFlow()

    private var loadedSlug: String? = null

    fun addToCart() {
        _state.value.product?.let { cartRepository.add(it) }
    }

    fun load(slug: String, force: Boolean = false) {
        if (!force && loadedSlug == slug) return
        loadedSlug = slug

        viewModelScope.launch {
            _state.value = ProductDetailUiState(isLoading = true)
            when (val result = productRepository.getProduct(slug)) {
                is NetworkResult.Success -> {
                    _state.update { it.copy(isLoading = false, product = result.data) }
                    val manufacturerId = result.data.manufacturer
                    if (manufacturerId != null) {
                        val manufacturer = manufacturerRepository.findById(manufacturerId)
                        _state.update { it.copy(manufacturer = manufacturer) }
                    }
                }
                is NetworkResult.Error -> _state.update {
                    it.copy(isLoading = false, errorMessage = result.toFriendlyMessage())
                }
                NetworkResult.Loading -> Unit
            }
        }
    }
}
