package bi.vovota.mib.features.manufacturers.data

import bi.vovota.mib.core.network.NetworkResult
import bi.vovota.mib.core.network.apiCall
import bi.vovota.mib.core.network.getJson
import bi.vovota.mib.core.network.toItem
import bi.vovota.mib.core.network.toItemList
import io.ktor.client.HttpClient

class ManufacturerRepository(private val client: HttpClient) {

    private var cache: List<Manufacturer>? = null

    suspend fun getManufacturers(forceRefresh: Boolean = false): NetworkResult<List<Manufacturer>> {
        val cached = cache
        if (cached != null && !forceRefresh) return NetworkResult.Success(cached)

        val result = apiCall("/api/manufacturers/") {
            client.getJson("/api/manufacturers/").toItemList<Manufacturer>().filter { it.isActive }
        }
        if (result is NetworkResult.Success) cache = result.data
        return result
    }

    suspend fun getManufacturer(slug: String): NetworkResult<Manufacturer> =
        apiCall("/api/manufacturers/$slug/") {
            client.getJson("/api/manufacturers/$slug/").toItem<Manufacturer>()
        }

    suspend fun findById(id: Int): Manufacturer? =
        (getManufacturers() as? NetworkResult.Success)?.data?.firstOrNull { it.id == id }
}
