package bi.vovota.mib.features.products.data

import bi.vovota.mib.core.config.AppConfig
import bi.vovota.mib.core.config.toImageUrl
import bi.vovota.mib.core.i18n.Strings
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProductImage(
    val id: Int = 0,
    val image: String? = null,
    @SerialName("is_primary") val isPrimary: Boolean = false
)

@Serializable
data class Product(
    val id: Int,
    @SerialName("manufacturer_name") val manufacturerName: String? = null,
    @SerialName("category_name") val categoryName: String? = null,
    val images: List<ProductImage> = emptyList(),
    val name: String = "",
    val slug: String = "",
    val sku: String? = null,
    val description: String? = null,
    val unit: String? = null,
    @SerialName("minimum_order_quantity") val minimumOrderQuantity: Long = 1,
    @SerialName("price_bif") val priceBif: String? = null,
    val image: String? = null,
    @SerialName("is_featured") val isFeatured: Boolean = false,
    @SerialName("is_active") val isActive: Boolean = true,
    @SerialName("created_at") val createdAt: String? = null,
    val manufacturer: Int? = null,
    val category: Int? = null
)

@Serializable
data class Category(
    val id: Int,
    val name: String = "",
    val slug: String = "",
    val description: String? = null
)

val Product.coverImageUrl: String?
    get() = (image ?: images.firstOrNull { it.isPrimary }?.image ?: images.firstOrNull()?.image).toImageUrl()

val Product.galleryUrls: List<String>
    get() {
        val fromImages = images
            .sortedByDescending { it.isPrimary }
            .mapNotNull { it.image.toImageUrl() }
        return (fromImages.ifEmpty { listOfNotNull(coverImageUrl) }).distinct()
    }

val Product.displayPrice: String
    get() = if (priceBif.isNullOrBlank()) Strings.priceOnRequest else AppConfig.formatPriceBif(priceBif)

val Product.unitSuffix: String
    get() = unit?.takeIf { it.isNotBlank() }?.let { " / $it" } ?: ""
