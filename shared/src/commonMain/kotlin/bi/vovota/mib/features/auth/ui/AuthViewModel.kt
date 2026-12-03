package bi.vovota.mib.features.auth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bi.vovota.mib.core.auth.GoogleSignInCancelledException
import bi.vovota.mib.core.auth.GoogleSignInClient
import bi.vovota.mib.core.i18n.Strings
import bi.vovota.mib.core.network.NetworkResult
import bi.vovota.mib.features.auth.data.AuthRepository
import io.github.aakira.napier.Napier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isLoggedIn: Boolean = false
)

class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState(isLoggedIn = repository.isLoggedIn.value))
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onGoogleSignInClick(googleClient: GoogleSignInClient) {
        if (_uiState.value.isLoading) return
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            // Step 1: ask Google for an ID token
            val tokenResult = googleClient.signIn()
            val idToken = tokenResult.getOrNull()
            if (idToken == null) {
                val error = tokenResult.exceptionOrNull()
                Napier.e("Google sign-in failed: ${error?.message}")
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        // Cancelled by the user: no error message.
                        errorMessage = if (error is GoogleSignInCancelledException) null else Strings.loginGoogleFailed
                    )
                }
                return@launch
            }

            // Step 2: send the ID token to our backend
            when (val result = repository.loginWithGoogle(idToken)) {
                is NetworkResult.Success -> _uiState.update {
                    it.copy(isLoading = false, isLoggedIn = true)
                }
                is NetworkResult.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = if (result.statusCode == null) Strings.loginNetworkError else Strings.loginServerRefused
                    )
                }
                NetworkResult.Loading -> Unit
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
