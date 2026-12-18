package bi.vovota.mib.core.network

import bi.vovota.mib.features.profile.data.ProfileUpdateRequest
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ApiHelpersTest {

    @Serializable
    data class Item(val id: Int, val name: String = "")

    @Test
    fun toItemListReadsPlainArray() {
        val json = AppJson.parseToJsonElement("""[{"id":1,"name":"A"},{"id":2,"name":"B"}]""")
        assertEquals(listOf(Item(1, "A"), Item(2, "B")), json.toItemList<Item>())
    }

    @Test
    fun toItemListReadsPaginatedResults() {
        val json = AppJson.parseToJsonElement("""{"count":1,"next":null,"results":[{"id":7,"name":"X"}]}""")
        assertEquals(listOf(Item(7, "X")), json.toItemList<Item>())
    }

    @Test
    fun toItemListIgnoresUnknownKeysAndMissingResults() {
        assertEquals(listOf(Item(3)), AppJson.parseToJsonElement("""[{"id":3,"extra":true}]""").toItemList<Item>())
        assertEquals(emptyList(), AppJson.parseToJsonElement("""{"detail":"x"}""").toItemList<Item>())
    }

    @Test
    fun apiCallWrapsSuccess() = runTest {
        val result = apiCall("/test") { 42 }
        assertEquals(42, assertIs<NetworkResult.Success<Int>>(result).data)
    }

    @Test
    fun apiCallKeepsServerMessageAndStatus() = runTest {
        val result = apiCall<Int>("/test") { throw ApiStatusException(400, """{"commune":["Required"]}""") }
        val error = assertIs<NetworkResult.Error>(result)
        assertEquals(400, error.statusCode)
        assertEquals("""{"commune":["Required"]}""", error.message)
    }

    @Test
    fun apiCallTurnsOtherFailuresIntoNetworkError() = runTest {
        val result = apiCall<Int>("/test") { throw IllegalStateException("offline") }
        val error = assertIs<NetworkResult.Error>(result)
        assertEquals(null, error.statusCode)
        assertEquals("offline", error.message)
    }

    @Test
    fun requestBodiesIncludeClearedFieldsButNotNulls() {
        val profile = AppJson.encodeToString(
            ProfileUpdateRequest.serializer(),
            ProfileUpdateRequest(firstName = "A", lastName = "B", phoneNumber = "1", clientType = "INDIVIDUAL")
        )
        // A business name cleared to "" must reach the server, or the old one stays.
        assertTrue("\"business_name\":\"\"" in profile, profile)

        val order = AppJson.encodeToString(
            bi.vovota.mib.features.orders.data.CreateOrderRequest.serializer(),
            bi.vovota.mib.features.orders.data.CreateOrderRequest(items = emptyList())
        )
        assertFalse("null" in order, order)
    }
}
