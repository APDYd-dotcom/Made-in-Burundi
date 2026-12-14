package bi.vovota.mib.features.profile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bi.vovota.mib.core.i18n.Strings
import bi.vovota.mib.core.network.NetworkResult
import bi.vovota.mib.core.network.toFriendlyMessage
import bi.vovota.mib.features.auth.data.AuthRepository
import bi.vovota.mib.features.orders.data.Address
import bi.vovota.mib.features.orders.data.AddressInput
import bi.vovota.mib.features.orders.data.AddressRepository
import bi.vovota.mib.features.orders.data.toInput
import bi.vovota.mib.features.profile.data.Profile
import bi.vovota.mib.features.profile.data.ProfileRepository
import bi.vovota.mib.features.profile.data.ProfileUpdateRequest
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val profile: Profile? = null,
    val isLoading: Boolean = false,
    /** Why the profile could not be loaded, or null. */
    val profileError: String? = null,
    val addresses: List<Address> = emptyList(),
    val isLoadingAddresses: Boolean = false,
    val addressesError: String? = null,
    val isEditing: Boolean = false,
    val isSaving: Boolean = false,
    /** Address open in the form: null = closed, NEW_ADDRESS = a new one, else its id. */
    val editingAddressId: Int? = null,
    val isSavingAddress: Boolean = false
) {
    val isAddressFormOpen: Boolean get() = editingAddressId != null
    val editingAddress: Address? get() = addresses.firstOrNull { it.id == editingAddressId }
}

const val NEW_ADDRESS = -1

class ProfileViewModel(
    private val profileRepository: ProfileRepository,
    private val addressRepository: AddressRepository,
    authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages: Flow<String> = _messages.receiveAsFlow()

    init {
        viewModelScope.launch {
            authRepository.isLoggedIn.collect { loggedIn ->
                if (loggedIn) load() else _state.value = ProfileUiState()
            }
        }
    }

    fun load() {
        viewModelScope.launch {
            _state.update {
                it.copy(isLoading = true, profileError = null, isLoadingAddresses = true, addressesError = null)
            }
            val profileCall = async { profileRepository.getProfile() }
            val addressesCall = async { addressRepository.getAddresses() }
            val profile = profileCall.await()
            val addresses = addressesCall.await()
            _state.update {
                it.copy(
                    isLoading = false,
                    profile = (profile as? NetworkResult.Success)?.data ?: it.profile,
                    profileError = (profile as? NetworkResult.Error)?.toFriendlyMessage(),
                    isLoadingAddresses = false,
                    addresses = (addresses as? NetworkResult.Success)?.data?.sortedByDescending { a -> a.isDefault } ?: it.addresses,
                    addressesError = (addresses as? NetworkResult.Error)?.toFriendlyMessage()
                )
            }
        }
    }

    fun startEditing() = _state.update { it.copy(isEditing = true) }
    fun cancelEditing() = _state.update { it.copy(isEditing = false) }

    fun saveProfile(request: ProfileUpdateRequest) {
        if (_state.value.isSaving) return
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }
            when (val result = profileRepository.updateProfile(request)) {
                is NetworkResult.Success -> {
                    _state.update { it.copy(profile = result.data, isSaving = false, isEditing = false) }
                    _messages.send(Strings.profileSaved)
                }
                is NetworkResult.Error -> {
                    _state.update { it.copy(isSaving = false) }
                    _messages.send(result.toFriendlyMessage())
                }
                NetworkResult.Loading -> Unit
            }
        }
    }

    fun addressFormDefaults(): AddressInput {
        val profile = _state.value.profile
        return _state.value.editingAddress?.toInput() ?: AddressInput(
            recipientName = profile?.fullName.orEmpty(),
            phoneNumber = profile?.user?.phoneNumber.orEmpty(),
            province = "",
            commune = "",
            // The first address becomes the default one.
            isDefault = _state.value.addresses.isEmpty()
        )
    }

    fun openAddressForm(address: Address? = null) =
        _state.update { it.copy(editingAddressId = address?.id ?: NEW_ADDRESS) }

    fun closeAddressForm() = _state.update { it.copy(editingAddressId = null) }

    fun saveAddress(input: AddressInput) {
        if (!input.isComplete || _state.value.isSavingAddress) return
        viewModelScope.launch {
            _state.update { it.copy(isSavingAddress = true) }
            val existing = _state.value.editingAddress
            val result = if (existing != null) {
                addressRepository.updateAddress(existing.id, input)
            } else {
                addressRepository.createAddress(input)
            }
            when (result) {
                is NetworkResult.Success -> {
                    _state.update { it.copy(isSavingAddress = false, editingAddressId = null) }
                    // Reload: making one address the default changes the others on the server.
                    reloadAddresses()
                }
                is NetworkResult.Error -> {
                    _state.update { it.copy(isSavingAddress = false) }
                    _messages.send(result.toFriendlyMessage())
                }
                NetworkResult.Loading -> Unit
            }
        }
    }

    private suspend fun reloadAddresses() {
        when (val result = addressRepository.getAddresses()) {
            is NetworkResult.Success -> _state.update {
                it.copy(addresses = result.data.sortedByDescending { a -> a.isDefault }, addressesError = null)
            }
            is NetworkResult.Error -> _state.update { it.copy(addressesError = result.toFriendlyMessage()) }
            NetworkResult.Loading -> Unit
        }
    }
}
