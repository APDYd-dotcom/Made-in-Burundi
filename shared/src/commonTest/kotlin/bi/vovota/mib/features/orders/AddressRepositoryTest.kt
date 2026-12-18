package bi.vovota.mib.features.orders

import bi.vovota.mib.core.network.AppJson
import bi.vovota.mib.core.network.NetworkResult
import bi.vovota.mib.features.orders.data.Address
import bi.vovota.mib.features.orders.data.AddressInput
import bi.vovota.mib.features.orders.data.AddressRepository
import bi.vovota.mib.features.orders.data.summary
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AddressRepositoryTest {

    private val requests = mutableListOf<Pair<HttpRequestData, String>>()

    private fun repository(
        handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData
    ): AddressRepository {
        val engine = MockEngine { request ->
            requests += request to request.body.toByteArray().decodeToString()
            handler(request)
        }
        val client = HttpClient(engine) {
            install(ContentNegotiation) { json(AppJson) }
        }
        return AddressRepository(client)
    }

    private fun MockRequestHandleScope.json(body: String, status: HttpStatusCode = HttpStatusCode.OK) =
        respond(body, status, headersOf(HttpHeaders.ContentType, "application/json"))

    @Test
    fun defaultAddressPrefersTheOneMarkedDefault() = runTest {
        val repo = repository {
            json("""[{"id":1,"commune":"Mukaza","is_default":false},{"id":2,"commune":"Ntahangwa","is_default":true}]""")
        }
        val result = assertIs<NetworkResult.Success<Address?>>(repo.getDefaultAddress())
        assertEquals(2, result.data?.id)
    }

    @Test
    fun defaultAddressFallsBackToFirstThenNull() = runTest {
        val first = repository { json("""{"results":[{"id":5},{"id":6}]}""") }
        assertEquals(5, assertIs<NetworkResult.Success<Address?>>(first.getDefaultAddress()).data?.id)

        val none = repository { json("[]") }
        assertNull(assertIs<NetworkResult.Success<Address?>>(none.getDefaultAddress()).data)
    }

    @Test
    fun createAddressSendsSnakeCaseFieldsTheApiExpects() = runTest {
        val repo = repository { json("""{"id":9,"recipient_name":"Ana","province":"Bujumbura","commune":"Mukaza"}""", HttpStatusCode.Created) }
        val input = AddressInput(
            recipientName = "Ana", phoneNumber = "+25779000000",
            province = "Bujumbura", commune = "Mukaza", zone = "Rohero", colline = "Kiriri"
        )
        val created = assertIs<NetworkResult.Success<Address>>(repo.createAddress(input))
        assertEquals(9, created.data.id)

        val (request, body) = requests.single()
        assertEquals(HttpMethod.Post, request.method)
        assertTrue(request.url.encodedPath.endsWith("/api/addresses/"))
        val sent = AppJson.parseToJsonElement(body).jsonObject
        assertEquals("Ana", sent["recipient_name"]?.jsonPrimitive?.content)
        assertEquals("+25779000000", sent["phone_number"]?.jsonPrimitive?.content)
        assertEquals("Kiriri", sent["colline"]?.jsonPrimitive?.content)
        assertEquals("true", sent["is_default"]?.jsonPrimitive?.content)
    }

    @Test
    fun updateUsesPutOnTheAddressUrl() = runTest {
        val repo = repository { json("""{"id":4}""") }
        repo.updateAddress(4, AddressInput(recipientName = "A", phoneNumber = "1", province = "P", commune = "C"))
        val (request, _) = requests.single()
        assertEquals(HttpMethod.Put, request.method)
        assertTrue(request.url.encodedPath.endsWith("/api/addresses/4/"))
    }

    @Test
    fun serverErrorIsReturnedWithItsStatus() = runTest {
        val repo = repository { json("""{"commune":["This field is required."]}""", HttpStatusCode.BadRequest) }
        val error = assertIs<NetworkResult.Error>(repo.getAddresses())
        assertEquals(400, error.statusCode)
    }

    @Test
    fun inputIsCompleteOnlyWithRequiredFields() {
        assertTrue(AddressInput(recipientName = "A", phoneNumber = "1", province = "P", commune = "C").isComplete)
        assertFalse(AddressInput(recipientName = "A", phoneNumber = " ", province = "P", commune = "C").isComplete)
    }

    @Test
    fun summaryListsSmallestPlaceFirstAndSkipsBlanks() {
        val address = Address(id = 1, province = "Bujumbura", commune = "Mukaza", zone = "", colline = "Rohero")
        assertEquals("Rohero, Mukaza, Bujumbura", address.summary)
    }
}
