package bi.vovota.mib.features.orders.data

import bi.vovota.mib.core.network.NetworkResult
import bi.vovota.mib.core.network.apiCall
import bi.vovota.mib.core.network.getJson
import bi.vovota.mib.core.network.sendJson
import bi.vovota.mib.core.network.toItem
import bi.vovota.mib.core.network.toItemList
import io.ktor.client.HttpClient
import io.ktor.http.HttpMethod
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Delivery address, as returned by GET /api/addresses/. */
@Serializable
data class Address(
    val id: Int,
    val label: String = "",
    @SerialName("recipient_name") val recipientName: String = "",
    @SerialName("phone_number") val phoneNumber: String = "",
    val province: String = "",
    val commune: String = "",
    val zone: String = "",
    val colline: String = "",
    val details: String = "",
    @SerialName("is_default") val isDefault: Boolean = false
)

/** Body for POST /api/addresses/ and PUT /api/addresses/{id}/. Required: recipient, phone, province, commune. */
@Serializable
data class AddressInput(
    val label: String = "",
    @SerialName("recipient_name") val recipientName: String,
    @SerialName("phone_number") val phoneNumber: String,
    val province: String,
    val commune: String,
    val zone: String = "",
    val colline: String = "",
    val details: String = "",
    @SerialName("is_default") val isDefault: Boolean = true
) {
    val isComplete: Boolean
        get() = listOf(recipientName, phoneNumber, province, commune).all { it.isNotBlank() }
}

fun Address.toInput() = AddressInput(
    label = label,
    recipientName = recipientName,
    phoneNumber = phoneNumber,
    province = province,
    commune = commune,
    zone = zone,
    colline = colline,
    details = details,
    isDefault = isDefault
)

/** One-line location, e.g. "Rohero, Mukaza, Bujumbura Mairie". */
val Address.summary: String
    get() = listOf(colline, zone, commune, province).filter { it.isNotBlank() }.joinToString(", ")

class AddressRepository(private val client: HttpClient) {

    suspend fun getAddresses(): NetworkResult<List<Address>> = apiCall("/api/addresses/") {
        client.getJson("/api/addresses/").toItemList<Address>()
    }

    suspend fun createAddress(input: AddressInput): NetworkResult<Address> = apiCall("/api/addresses/") {
        client.sendJson(HttpMethod.Post, "/api/addresses/", input).toItem<Address>()
    }

    suspend fun updateAddress(id: Int, input: AddressInput): NetworkResult<Address> = apiCall("/api/addresses/$id/") {
        client.sendJson(HttpMethod.Put, "/api/addresses/$id/", input).toItem<Address>()
    }

    /** The address marked as default, else the first one, else null (user has none yet). */
    suspend fun getDefaultAddress(): NetworkResult<Address?> = when (val result = getAddresses()) {
        is NetworkResult.Success -> NetworkResult.Success(result.data.firstOrNull { it.isDefault } ?: result.data.firstOrNull())
        is NetworkResult.Error -> result
        NetworkResult.Loading -> NetworkResult.Loading
    }
}
