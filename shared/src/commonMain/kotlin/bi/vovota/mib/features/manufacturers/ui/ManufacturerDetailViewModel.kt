package bi.vovota.mib.features.manufacturers.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bi.vovota.mib.core.network.NetworkResult
import bi.vovota.mib.core.network.toFriendlyMessage
import bi.vovota.mib.features.manufacturers.data.Manufacturer
import bi.vovota.mib.features.manufacturers.data.ManufacturerRepository
import bi.vovota.mib.features.products.data.Product
import bi.vovota.mib.features.products.data.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ManufacturerDetailUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val manufacturer: Manufacturer? = null,
    val products: List<Product> = emptyList()
)

class ManufacturerDetailViewModel(
    private val manufacturerRepository: ManufacturerRepository,
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ManufacturerDetailUiState())
    val state: StateFlow<ManufacturerDetailUiState> = _state.asStateFlow()

    private var loadedSlug: String? = null

    fun load(slug: String, force: Boolean = false) {
        if (!force && loadedSlug == slug) return
        loadedSlug = slug

        viewModelScope.launch {
            _state.value = ManufacturerDetailUiState(isLoading = true)
            when (val result = manufacturerRepository.getManufacturer(slug)) {
                is NetworkResult.Success -> {
                    _state.update { it.copy(isLoading = false, manufacturer = result.data) }
                    val products = productRepository.getProducts(manufacturerId = result.data.id)
                    if (products is NetworkResult.Success) {
                        _state.update { it.copy(products = products.data) }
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
