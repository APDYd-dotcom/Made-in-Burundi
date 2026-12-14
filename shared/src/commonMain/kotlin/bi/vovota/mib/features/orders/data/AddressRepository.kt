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
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Address(
    val id: Int,
    val street: String? = null,
    val city: String? = null,
    val phone: String? = null,
    @SerialName("is_default") val isDefault: Boolean? = false
)

@Serializable
data class CreateAddressRequest(
    val street: String = "Bujumbura",
    val city: String = "Bujumbura",
    val phone: String = ""
)

class AddressRepository(private val client: HttpClient) {
    suspend fun getAddresses(): NetworkResult<List<Address>> = apiCall("/api/addresses/") {
        client.getJson("/api/addresses/").toItemList<Address>()
    }

    suspend fun createAddress(street: String = "Bujumbura", city: String = "Bujumbura", phone: String = ""): NetworkResult<Address> = apiCall("/api/addresses/") {
        val response = client.post("/api/addresses/") {
            contentType(ContentType.Application.Json)
            setBody(CreateAddressRequest(street, city, phone))
        }
        if (!response.status.isSuccess()) {
            throw ApiStatusException(response.status.value, response.bodyAsText())
        }
        AppJson.parseToJsonElement(response.bodyAsText()).toItem<Address>()
    }

    suspend fun getOrCreateDefaultAddressId(): Int? {
        val addressesResult = getAddresses()
        if (addressesResult is NetworkResult.Success && addressesResult.data.isNotEmpty()) {
            return addressesResult.data.first().id
        }
        val createResult = createAddress()
        if (createResult is NetworkResult.Success) {
            return createResult.data.id
        }
        return null
    }
}
