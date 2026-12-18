package bi.vovota.mib.features.cart.data

import bi.vovota.mib.core.network.AppJson
import bi.vovota.mib.core.storage.StorageManager
import bi.vovota.mib.core.telemetry.Telemetry
import bi.vovota.mib.core.telemetry.TelemetryEvents
import bi.vovota.mib.features.products.data.Product
import bi.vovota.mib.features.products.data.coverImageUrl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.builtins.ListSerializer

class CartRepository(private val storage: StorageManager) {

    private val serializer = ListSerializer(CartItem.serializer())

    private val _items = MutableStateFlow(readSaved())
    val items: StateFlow<List<CartItem>> = _items.asStateFlow()

    fun add(product: Product) {
        val current = _items.value
        val existing = current.firstOrNull { it.productId == product.id }
        val updated = if (existing != null) {
            current.map { if (it.productId == product.id) it.copy(quantity = it.quantity + 1) else it }
        } else {
            current + CartItem(
                productId = product.id,
                slug = product.slug,
                name = product.name,
                imageUrl = product.coverImageUrl,
                unitPrice = product.priceBif,
                unit = product.unit,
                manufacturerName = product.manufacturerName,
                minimumOrderQuantity = product.minimumOrderQuantity.coerceAtLeast(1),
                quantity = product.minimumOrderQuantity.coerceAtLeast(1)
            )
        }
        save(updated)
        Telemetry.logEvent(TelemetryEvents.ADD_TO_CART, mapOf("item_id" to product.id.toString(), "currency" to "BIF"))
    }

    fun setQuantity(productId: Int, quantity: Long) {
        save(_items.value.map {
            if (it.productId == productId) it.copy(quantity = quantity.coerceAtLeast(it.minimumOrderQuantity)) else it
        })
    }

    fun remove(productId: Int) {
        save(_items.value.filterNot { it.productId == productId })
    }

    fun clear() {
        save(emptyList())
    }

    private fun save(list: List<CartItem>) {
        _items.value = list
        storage.saveCartJson(AppJson.encodeToString(serializer, list))
    }

    private fun readSaved(): List<CartItem> {
        val json = storage.getCartJson() ?: return emptyList()
        return runCatching { AppJson.decodeFromString(serializer, json) }.getOrDefault(emptyList())
    }
}
