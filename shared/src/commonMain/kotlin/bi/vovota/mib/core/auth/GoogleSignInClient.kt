package bi.vovota.mib.core.auth

import androidx.compose.runtime.Composable

/**
 * Simple contract used by shared code.
 * Android and iOS each implement it with their own Google SDK.
 * signIn() returns the Google ID token (a String) or a failure.
 */
interface GoogleSignInClient {
    suspend fun signIn(): Result<String>
}

/** The user closed the Google popup. This is not an error to show. */
class GoogleSignInCancelledException : Exception("Google sign-in cancelled")

/** Android: Credential Manager. iOS: GoogleSignIn SDK (through Swift). */
@Composable
expect fun rememberGoogleSignInClient(): GoogleSignInClient
