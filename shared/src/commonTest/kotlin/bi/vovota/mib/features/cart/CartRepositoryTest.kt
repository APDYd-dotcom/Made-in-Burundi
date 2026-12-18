package bi.vovota.mib.features.cart

import bi.vovota.mib.core.storage.StorageManager
import bi.vovota.mib.features.cart.data.CartRepository
import bi.vovota.mib.features.cart.data.lineTotal
import bi.vovota.mib.features.products.data.Product
import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CartRepositoryTest {

    private val soap = Product(id = 1, name = "Soap", slug = "soap", priceBif = "2500", minimumOrderQuantity = 10)
    private val tea = Product(id = 2, name = "Tea", slug = "tea", priceBif = "4000")

    private fun newStorage() = StorageManager(MapSettings())

    @Test
    fun addStartsAtMinimumOrderQuantity() {
        val cart = CartRepository(newStorage())
        cart.add(soap)
        cart.add(tea)
        assertEquals(listOf(10L, 1L), cart.items.value.map { it.quantity })
    }

    @Test
    fun addingSameProductAgainIncreasesQuantity() {
        val cart = CartRepository(newStorage())
        cart.add(tea)
        cart.add(tea)
        assertEquals(1, cart.items.value.size)
        assertEquals(2L, cart.items.value.single().quantity)
    }

    @Test
    fun quantityNeverGoesBelowMinimum() {
        val cart = CartRepository(newStorage())
        cart.add(soap)
        cart.setQuantity(soap.id, 3)
        assertEquals(10L, cart.items.value.single().quantity)
        cart.setQuantity(soap.id, 25)
        assertEquals(25L, cart.items.value.single().quantity)
    }

    @Test
    fun lineTotalIsPriceTimesQuantity() {
        val cart = CartRepository(newStorage())
        cart.add(soap)
        assertEquals(25_000.0, cart.items.value.single().lineTotal)
    }

    @Test
    fun removeAndClear() {
        val cart = CartRepository(newStorage())
        cart.add(soap)
        cart.add(tea)
        cart.remove(soap.id)
        assertEquals(listOf(tea.id), cart.items.value.map { it.productId })
        cart.clear()
        assertTrue(cart.items.value.isEmpty())
    }

    @Test
    fun cartIsRestoredFromStorage() {
        val storage = newStorage()
        CartRepository(storage).apply { add(soap); add(tea) }
        val reopened = CartRepository(storage)
        assertEquals(listOf(soap.id, tea.id), reopened.items.value.map { it.productId })
    }

    @Test
    fun corruptSavedCartStartsEmpty() {
        val storage = newStorage()
        storage.saveCartJson("not json")
        assertTrue(CartRepository(storage).items.value.isEmpty())
    }
}
