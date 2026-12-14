package bi.vovota.mib.features.orders.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OrderItem(
    val id: Int = 0,
    @SerialName("product_name") val productName: String = "",
    @SerialName("manufacturer_name") val manufacturerName: String? = null,
    val quantity: Long = 0,
    @SerialName("unit_price") val unitPrice: String? = null,
    @SerialName("total_price") val totalPrice: String? = null,
    val order: Int? = null,
    val product: Int? = null
)

@Serializable
data class OrderItemRequest(
    @SerialName("product_id") val productId: Int,
    val quantity: Long
)

@Serializable
data class CreateOrderRequest(
    @SerialName("address_id") val addressId: Int? = null,
    val items: List<OrderItemRequest>,
    @SerialName("customer_notes") val customerNotes: String? = null
)

@Serializable
data class Order(
    val id: Int,
    val items: List<OrderItem> = emptyList(),
    @SerialName("order_number") val orderNumber: String = "",
    val subtotal: String? = null,
    @SerialName("delivery_fee") val deliveryFee: String? = null,
    val discount: String? = null,
    @SerialName("total_amount") val totalAmount: String? = null,
    @SerialName("payment_method") val paymentMethod: String? = null,
    @SerialName("payment_status") val paymentStatus: String? = null,
    val status: String = "",
    @SerialName("customer_notes") val customerNotes: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    val client: Int? = null,
    @SerialName("address_id") val addressId: Int? = null,
    @SerialName("delivery_address") val deliveryAddress: Int? = null
)

fun String?.toDisplayDate(): String {
    val value = this ?: return ""
    if (value.length < 10) return value
    return "${value.substring(8, 10)}/${value.substring(5, 7)}/${value.substring(0, 4)}"
}
