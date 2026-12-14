package bi.vovota.mib.features.orders.data

import bi.vovota.mib.core.network.ApiStatusException
import bi.vovota.mib.core.network.AppJson
import bi.vovota.mib.core.network.NetworkResult
import bi.vovota.mib.core.network.apiCall
import bi.vovota.mib.core.network.getJson
import bi.vovota.mib.core.network.toItem
import bi.vovota.mib.core.network.toItemList
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess

class OrderRepository(private val client: HttpClient) {

    suspend fun getOrders(): NetworkResult<List<Order>> = apiCall("/api/orders/") {
        client.getJson("/api/orders/").toItemList<Order>()
    }

    suspend fun getOrder(id: Int): NetworkResult<Order> = apiCall("/api/orders/$id/") {
        client.getJson("/api/orders/$id/").toItem<Order>()
    }

    suspend fun createOrder(items: List<OrderItemRequest>, addressId: Int? = null, customerNotes: String? = null): NetworkResult<Order> = apiCall("/api/orders/") {
        val response = client.post("/api/orders/") {
            contentType(ContentType.Application.Json)
            setBody(CreateOrderRequest(addressId = addressId, items = items, customerNotes = customerNotes))
        }
        if (!response.status.isSuccess()) {
            throw ApiStatusException(response.status.value, response.bodyAsText())
        }
        AppJson.parseToJsonElement(response.bodyAsText()).toItem<Order>()
    }
}
