package bi.vovota.mib.features.products.data

import bi.vovota.mib.core.network.NetworkResult
import bi.vovota.mib.core.network.apiCall
import bi.vovota.mib.core.network.getJson
import bi.vovota.mib.core.network.toItem
import bi.vovota.mib.core.network.toItemList
import io.ktor.client.HttpClient

class ProductRepository(private val client: HttpClient) {

    suspend fun getProducts(
        search: String? = null,
        categoryId: Int? = null,
        manufacturerId: Int? = null,
        featuredOnly: Boolean = false
    ): NetworkResult<List<Product>> = apiCall("/api/products/") {
        client.getJson(
            "/api/products/",
            mapOf(
                "search" to search?.trim(),
                "category" to categoryId?.toString(),
                "manufacturer" to manufacturerId?.toString(),
                "is_featured" to if (featuredOnly) "true" else null
            )
        ).toItemList<Product>().filter { it.isActive }
    }

    suspend fun getProduct(slug: String): NetworkResult<Product> = apiCall("/api/products/$slug/") {
        client.getJson("/api/products/$slug/").toItem<Product>()
    }

    suspend fun getCategories(): NetworkResult<List<Category>> = apiCall("/api/categories/") {
        client.getJson("/api/categories/").toItemList<Category>()
    }
}
