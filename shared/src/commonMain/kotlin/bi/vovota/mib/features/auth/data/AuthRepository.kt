package bi.vovota.mib.features.auth.data

import bi.vovota.mib.core.network.NetworkResult
import bi.vovota.mib.core.telemetry.Telemetry
import bi.vovota.mib.core.telemetry.TelemetryEvents
import bi.vovota.mib.core.storage.StorageManager
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/**
 * Single source of truth for the login state.
 * Any screen can observe [isLoggedIn].
 */
class AuthRepository(
    private val api: AuthApi,
    private val storage: StorageManager
) {
    private val _isLoggedIn = MutableStateFlow(storage.getAuthToken() != null)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    suspend fun loginWithGoogle(idToken: String): NetworkResult<LoginResult> {
        return try {
            val response = api.loginWithGoogle(idToken)
            if (!response.isSuccess) {
                // We log the status only, never the token.
                Napier.e("Google login refused by server, status=${response.statusCode}")
                return NetworkResult.Error("Server refused the login", response.statusCode)
            }

            val body = response.body
            val token = body?.findToken()
            if (body == null || token == null) {
                // Show only the KEY NAMES to help debugging, never the values.
                Napier.e("Login OK but no token found. Keys in response: ${body?.keys}")
                return NetworkResult.Error("Login response has no token", response.statusCode)
            }

            val (name, email) = body.findUser()
            storage.saveAuthToken(token)
            storage.saveUser(name, email)
            _isLoggedIn.value = true
            Telemetry.logEvent(TelemetryEvents.LOGIN, mapOf("method" to "google"))
            NetworkResult.Success(LoginResult(token, name, email))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Napier.e("Google login failed: ${e.message}")
            NetworkResult.Error(e.message ?: "Network error")
        }
    }

    fun logout() {
        storage.clearUserData()
        _isLoggedIn.value = false
    }

    // The exact field name is not documented yet (see /api/docs/).
    // We try the common names. Adjust here if the real response is different.
    private fun JsonObject.findToken(): String? =
        listOf("token", "key", "auth_token", "access_token", "access")
            .firstNotNullOfOrNull { (this[it] as? JsonPrimitive)?.contentOrNull }

    private fun JsonObject.findUser(): Pair<String, String> {
        val user = this["user"] as? JsonObject ?: this
        fun text(key: String) = (user[key] as? JsonPrimitive)?.contentOrNull
        val fullName = text("name")
            ?: listOfNotNull(text("first_name"), text("last_name")).joinToString(" ").ifBlank { null }
            ?: ""
        return fullName to (text("email") ?: "")
    }
}
