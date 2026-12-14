package bi.vovota.mib.features.cart.data

import kotlinx.serialization.Serializable

@Serializable
data class CartItem(
    val productId: Int,
    val slug: String,
    val name: String,
    val imageUrl: String? = null,
    val unitPrice: String? = null,
    val unit: String? = null,
    val manufacturerName: String? = null,
    val minimumOrderQuantity: Long = 1,
    val quantity: Long = 1
)

val CartItem.unitPriceValue: Double get() = unitPrice?.toDoubleOrNull() ?: 0.0
val CartItem.lineTotal: Double get() = unitPriceValue * quantity
