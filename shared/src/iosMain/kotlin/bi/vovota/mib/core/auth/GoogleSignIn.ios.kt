package bi.vovota.mib.core.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * Implemented in Swift (iosApp/GoogleSignInProvider.swift) with the GoogleSignIn SDK.
 * onResult(idToken, error): idToken is set on success; error is "cancelled" or a message.
 */
interface IosGoogleSignInProvider {
    fun signIn(onResult: (String?, String?) -> Unit)
}

/** Swift registers its provider here when the app starts. */
object IosGoogleSignIn {
    var provider: IosGoogleSignInProvider? = null
}

class IosGoogleSignInClient : GoogleSignInClient {
    override suspend fun signIn(): Result<String> = suspendCancellableCoroutine { continuation ->
        val provider = IosGoogleSignIn.provider
        if (provider == null) {
            continuation.resume(Result.failure(Exception("Google sign-in is not set up on iOS")))
            return@suspendCancellableCoroutine
        }
        provider.signIn { idToken, error ->
            val result = when {
                idToken != null -> Result.success(idToken)
                error == "cancelled" -> Result.failure(GoogleSignInCancelledException())
                else -> Result.failure(Exception(error ?: "Unknown Google sign-in error"))
            }
            if (continuation.isActive) continuation.resume(result)
        }
    }
}

@Composable
actual fun rememberGoogleSignInClient(): GoogleSignInClient = remember { IosGoogleSignInClient() }
