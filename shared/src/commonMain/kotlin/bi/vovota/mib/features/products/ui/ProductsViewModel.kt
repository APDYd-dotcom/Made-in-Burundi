package bi.vovota.mib.features.products.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bi.vovota.mib.core.network.NetworkResult
import bi.vovota.mib.core.network.toFriendlyMessage
import bi.vovota.mib.features.products.data.Category
import bi.vovota.mib.features.products.data.Product
import bi.vovota.mib.features.products.data.ProductRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProductsUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val products: List<Product> = emptyList(),
    val categories: List<Category> = emptyList(),
    val query: String = "",
    val selectedCategoryId: Int? = null,
    val manufacturerId: Int? = null,
    val featuredOnly: Boolean = false
)

@OptIn(FlowPreview::class)
class ProductsViewModel(
    private val repository: ProductRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ProductsUiState())
    val state: StateFlow<ProductsUiState> = _state.asStateFlow()

    private var started = false
    private var loadJob: Job? = null
    private var appliedQuery = ""
    private val queryFlow = MutableStateFlow("")

    init {
        viewModelScope.launch {
            queryFlow.debounce(400).distinctUntilChanged().collect { query ->
                if (started && query != appliedQuery) loadProducts()
            }
        }
    }

    fun start(categoryId: Int?, manufacturerId: Int?, featuredOnly: Boolean) {
        if (started) return
        started = true
        _state.update {
            it.copy(selectedCategoryId = categoryId, manufacturerId = manufacturerId, featuredOnly = featuredOnly)
        }
        loadCategories()
        loadProducts()
    }

    fun onQueryChange(query: String) {
        _state.update { it.copy(query = query) }
        queryFlow.value = query
    }

    fun onCategorySelected(categoryId: Int?) {
        if (_state.value.selectedCategoryId == categoryId) return
        _state.update { it.copy(selectedCategoryId = categoryId) }
        loadProducts()
    }

    fun retry() {
        if (_state.value.categories.isEmpty()) loadCategories()
        loadProducts()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            val result = repository.getCategories()
            if (result is NetworkResult.Success) _state.update { it.copy(categories = result.data) }
        }
    }

    private fun loadProducts() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val current = _state.value
            appliedQuery = current.query
            _state.update { it.copy(isLoading = true, errorMessage = null) }

            val result = repository.getProducts(
                search = current.query,
                categoryId = current.selectedCategoryId,
                manufacturerId = current.manufacturerId,
                featuredOnly = current.featuredOnly
            )
            when (result) {
                is NetworkResult.Success -> _state.update { it.copy(isLoading = false, products = result.data) }
                is NetworkResult.Error -> _state.update {
                    it.copy(isLoading = false, errorMessage = result.toFriendlyMessage())
                }
                NetworkResult.Loading -> Unit
            }
        }
    }
}
