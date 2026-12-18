package bi.vovota.mib.core.network

import bi.vovota.mib.core.config.AppConfig
import bi.vovota.mib.core.i18n.Strings
import bi.vovota.mib.core.telemetry.Telemetry
import io.github.aakira.napier.Napier
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.serializer

class ApiStatusException(val statusCode: Int, val errorBody: String? = null) : Exception("HTTP $statusCode: $errorBody")

val AppJson = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
    isLenient = true
    // Send fields even when they hold their default value (e.g. is_default = true, or a business
    // name cleared to ""); otherwise the server never hears about them. Nulls are left out.
    encodeDefaults = true
    explicitNulls = false
}

suspend fun HttpClient.getJson(path: String, params: Map<String, String?> = emptyMap()): JsonElement {
    val url = if (path.startsWith("http://") || path.startsWith("https://")) path else "${AppConfig.BASE_URL}$path"
    val response = get(url) {
        params.forEach { (key, value) ->
            if (!value.isNullOrBlank()) parameter(key, value)
        }
    }
    if (!response.status.isSuccess()) throw ApiStatusException(response.status.value, response.bodyAsText())
    return AppJson.parseToJsonElement(response.bodyAsText())
}

/** Sends [body] as JSON with [method] (POST, PATCH...) and returns the parsed answer. */
suspend inline fun <reified B : Any> HttpClient.sendJson(method: HttpMethod, path: String, body: B): JsonElement {
    val response = request {
        this.method = method
        url(path)
        contentType(ContentType.Application.Json)
        setBody(body)
    }
    if (!response.status.isSuccess()) throw ApiStatusException(response.status.value, response.bodyAsText())
    return AppJson.parseToJsonElement(response.bodyAsText())
}

inline fun <reified T> JsonElement.toItemList(): List<T> {
    val array: JsonArray = when (this) {
        is JsonArray -> this
        is JsonObject -> this["results"] as? JsonArray ?: JsonArray(emptyList())
        else -> JsonArray(emptyList())
    }
    return AppJson.decodeFromJsonElement(ListSerializer(serializer<T>()), array)
}

inline fun <reified T> JsonElement.toItem(): T =
    AppJson.decodeFromJsonElement(serializer<T>(), this)

suspend fun <T> apiCall(endpoint: String, block: suspend () -> T): NetworkResult<T> {
    return try {
        NetworkResult.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: ApiStatusException) {
        Napier.e("API $endpoint failed: HTTP ${e.statusCode} - ${e.errorBody}")
        Telemetry.log("API $endpoint failed: HTTP ${e.statusCode}")
        val msg = e.errorBody?.takeIf { it.isNotBlank() } ?: "Server error (${e.statusCode})"
        NetworkResult.Error(msg, e.statusCode)
    } catch (e: Exception) {
        Napier.e("API $endpoint failed: ${e::class.simpleName} - ${e.message}")
        Telemetry.log("API $endpoint failed: ${e::class.simpleName}")
        NetworkResult.Error(e.message ?: "Network error")
    }
}

fun NetworkResult.Error.toFriendlyMessage(): String =
    if (statusCode == null) Strings.errorNetwork else Strings.errorServer
