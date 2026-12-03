package bi.vovota.mib.features.home.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bi.vovota.mib.core.network.NetworkResult
import bi.vovota.mib.core.network.toFriendlyMessage
import bi.vovota.mib.features.manufacturers.data.Manufacturer
import bi.vovota.mib.features.manufacturers.data.ManufacturerRepository
import bi.vovota.mib.features.products.data.Category
import bi.vovota.mib.features.products.data.Product
import bi.vovota.mib.features.products.data.ProductRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val categories: List<Category> = emptyList(),
    val featured: List<Product> = emptyList(),
    val latest: List<Product> = emptyList(),
    val manufacturers: List<Manufacturer> = emptyList()
) {
    val hasContent: Boolean
        get() = categories.isNotEmpty() || featured.isNotEmpty() || latest.isNotEmpty() || manufacturers.isNotEmpty()
}

class HomeViewModel(
    private val productRepository: ProductRepository,
    private val manufacturerRepository: ManufacturerRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }

            val (categories, products, manufacturers) = coroutineScope {
                val categoriesJob = async { productRepository.getCategories() }
                val productsJob = async { productRepository.getProducts() }
                val manufacturersJob = async { manufacturerRepository.getManufacturers(forceRefresh = true) }
                Triple(categoriesJob.await(), productsJob.await(), manufacturersJob.await())
            }

            val allProducts = (products as? NetworkResult.Success)?.data.orEmpty()
            val firstError = listOf(categories, products, manufacturers)
                .filterIsInstance<NetworkResult.Error>()
                .firstOrNull()
            val allFailed = categories is NetworkResult.Error &&
                products is NetworkResult.Error &&
                manufacturers is NetworkResult.Error

            _state.update {
                it.copy(
                    isLoading = false,
                    errorMessage = if (allFailed) firstError?.toFriendlyMessage() else null,
                    categories = (categories as? NetworkResult.Success)?.data.orEmpty(),
                    featured = allProducts.filter { p -> p.isFeatured }.take(10),
                    latest = allProducts.sortedByDescending { p -> p.createdAt.orEmpty() }.take(10),
                    manufacturers = (manufacturers as? NetworkResult.Success)?.data.orEmpty().take(10)
                )
            }
        }
    }
}
