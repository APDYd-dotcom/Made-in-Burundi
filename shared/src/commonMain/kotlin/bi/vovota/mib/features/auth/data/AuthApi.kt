package bi.vovota.mib.features.auth.data

import bi.vovota.mib.core.config.AppConfig
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/** Raw answer of the server (status + JSON body). Parsing is done in AuthRepository. */
data class AuthApiResponse(val statusCode: Int, val isSuccess: Boolean, val body: JsonObject?)

class AuthApi(private val client: HttpClient) {

    suspend fun loginWithGoogle(idToken: String): AuthApiResponse {
        val response = client.post("${AppConfig.BASE_URL}/api/auth/google/") {
            contentType(ContentType.Application.Json)
            setBody(GoogleLoginRequest(idToken))
        }
        val text = response.bodyAsText()
        val json = runCatching { Json.parseToJsonElement(text) as? JsonObject }.getOrNull()
        return AuthApiResponse(response.status.value, response.status.isSuccess(), json)
    }
}
