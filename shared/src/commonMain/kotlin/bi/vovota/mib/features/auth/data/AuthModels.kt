package bi.vovota.mib.features.auth.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Body sent to POST /api/auth/google/ */
@Serializable
data class GoogleLoginRequest(
    @SerialName("id_token") val idToken: String
)

/** What we keep after a successful login. */
data class LoginResult(
    val token: String,
    val name: String,
    val email: String
)
