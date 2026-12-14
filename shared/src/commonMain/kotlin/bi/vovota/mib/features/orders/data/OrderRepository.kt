package bi.vovota.mib.features.orders.data

import bi.vovota.mib.core.network.NetworkResult
import bi.vovota.mib.core.network.apiCall
import bi.vovota.mib.core.network.getJson
import bi.vovota.mib.core.network.toItem
import bi.vovota.mib.core.network.toItemList
import io.ktor.client.HttpClient

class OrderRepository(private val client: HttpClient) {

    suspend fun getOrders(): NetworkResult<List<Order>> = apiCall("/api/orders/") {
        client.getJson("/api/orders/").toItemList<Order>()
    }

    suspend fun getOrder(id: Int): NetworkResult<Order> = apiCall("/api/orders/$id/") {
        client.getJson("/api/orders/$id/").toItem<Order>()
    }
}
