package bi.vovota.mib.features.profile.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import bi.vovota.mib.core.i18n.AppLanguage
import bi.vovota.mib.core.i18n.Strings
import bi.vovota.mib.core.config.toImageUrl
import bi.vovota.mib.core.theme.BurundiGreenPrimary
import bi.vovota.mib.core.ui.FormField
import bi.vovota.mib.core.ui.RemoteImage
import bi.vovota.mib.features.orders.data.Address
import bi.vovota.mib.features.orders.ui.AddressFormDialog
import bi.vovota.mib.features.profile.data.CLIENT_BUSINESS
import bi.vovota.mib.features.profile.data.CLIENT_INDIVIDUAL
import bi.vovota.mib.features.profile.data.Profile
import bi.vovota.mib.features.profile.data.ProfileUpdateRequest
import org.koin.compose.viewmodel.koinViewModel
import bi.vovota.mib.core.ui.MibTopBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    isLoggedIn: Boolean = false,
    userName: String = "",
    userEmail: String = "",
    onNavigateToLogin: () -> Unit = {},
    onLogout: () -> Unit = {},
    viewModel: ProfileViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedLanguage by remember { mutableStateOf(Strings.currentLanguage) }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }

    if (state.isAddressFormOpen) {
        AddressFormDialog(
            initial = remember { viewModel.addressFormDefaults() },
            isSaving = state.isSavingAddress,
            confirmLabel = Strings.save,
            showDefaultOption = true,
            onSave = viewModel::saveAddress,
            onDismiss = viewModel::closeAddressForm
        )
    }

    Scaffold(
        topBar = { MibTopBar(title = Strings.navProfile) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            val profile = state.profile
            ProfileAvatar(url = profile?.user?.profilePicture)
            Spacer(modifier = Modifier.height(12.dp))
            val displayName = profile?.fullName?.takeIf { it.isNotBlank() } ?: userName
            val displayEmail = profile?.user?.email?.takeIf { it.isNotBlank() } ?: userEmail
            Text(
                text = if (isLoggedIn) displayName.ifBlank { Strings.navProfile } else Strings.navProfile,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            if (isLoggedIn && displayEmail.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = displayEmail,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(24.dp))

            if (isLoggedIn) {
                when {
                    profile != null && state.isEditing -> ProfileEditCard(
                        profile = profile,
                        isSaving = state.isSaving,
                        onSave = viewModel::saveProfile,
                        onCancel = viewModel::cancelEditing
                    )
                    profile != null -> ProfileInfoCard(profile = profile, onEdit = viewModel::startEditing)
                    state.isLoading -> SectionCard(Strings.personalInfo) { LoadingRow() }
                    else -> SectionCard(Strings.personalInfo) {
                        ErrorRow(state.profileError ?: Strings.profileLoadFailed, onRetry = viewModel::load)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                AddressesCard(
                    addresses = state.addresses,
                    isLoading = state.isLoadingAddresses,
                    error = state.addressesError,
                    onAdd = { viewModel.openAddressForm() },
                    onEdit = viewModel::openAddressForm,
                    onRetry = viewModel::load
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Language Selector Card
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Language / Langue",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        FilterChip(
                            selected = selectedLanguage == AppLanguage.ENGLISH,
                            onClick = {
                                selectedLanguage = AppLanguage.ENGLISH
                                Strings.currentLanguage = AppLanguage.ENGLISH
                            },
                            label = { Text("English") }
                        )
                        FilterChip(
                            selected = selectedLanguage == AppLanguage.FRENCH,
                            onClick = {
                                selectedLanguage = AppLanguage.FRENCH
                                Strings.currentLanguage = AppLanguage.FRENCH
                            },
                            label = { Text("Français") }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (isLoggedIn) {
                OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
                    Text(Strings.logout)
                }
            } else {
                Button(onClick = onNavigateToLogin, modifier = Modifier.fillMaxWidth()) {
                    Text(Strings.continueWithGoogle)
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, action: (@Composable () -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        action?.invoke()
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    if (value.isBlank()) return
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun ProfileInfoCard(profile: Profile, onEdit: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            SectionHeader(Strings.personalInfo) {
                TextButton(onClick = onEdit) { Text(Strings.editProfile) }
            }
            InfoLine(Strings.firstName, profile.user.firstName)
            InfoLine(Strings.lastName, profile.user.lastName)
            InfoLine(Strings.emailLabel, profile.user.email)
            InfoLine(Strings.phoneNumber, profile.user.phoneNumber)
            InfoLine(Strings.clientTypeLabel, if (profile.isBusiness) Strings.clientBusiness else Strings.clientIndividual)
            if (profile.isBusiness) {
                InfoLine(Strings.businessName, profile.businessName)
                InfoLine(Strings.businessRegistration, profile.businessRegistration)
                InfoLine(Strings.taxNumber, profile.taxNumber)
            }
        }
    }
}

@Composable
private fun ProfileEditCard(
    profile: Profile,
    isSaving: Boolean,
    onSave: (ProfileUpdateRequest) -> Unit,
    onCancel: () -> Unit
) {
    var firstName by remember { mutableStateOf(profile.user.firstName) }
    var lastName by remember { mutableStateOf(profile.user.lastName) }
    var phone by remember { mutableStateOf(profile.user.phoneNumber) }
    var clientType by remember { mutableStateOf(profile.clientType.ifBlank { CLIENT_INDIVIDUAL }) }
    var businessName by remember { mutableStateOf(profile.businessName) }
    var registration by remember { mutableStateOf(profile.businessRegistration) }
    var taxNumber by remember { mutableStateOf(profile.taxNumber) }
    val isBusiness = clientType == CLIENT_BUSINESS

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionHeader(Strings.personalInfo)
            FormField(Strings.firstName, firstName, { firstName = it }, KeyboardCapitalization.Words)
            FormField(Strings.lastName, lastName, { lastName = it }, KeyboardCapitalization.Words)
            FormField(Strings.phoneNumber, phone, { phone = it }, keyboardType = KeyboardType.Phone)

            Text(Strings.clientTypeLabel, style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !isBusiness,
                    onClick = { clientType = CLIENT_INDIVIDUAL },
                    label = { Text(Strings.clientIndividual) }
                )
                FilterChip(
                    selected = isBusiness,
                    onClick = { clientType = CLIENT_BUSINESS },
                    label = { Text(Strings.clientBusiness) }
                )
            }

            if (isBusiness) {
                SectionHeader(Strings.businessInfo)
                FormField(Strings.businessName, businessName, { businessName = it }, KeyboardCapitalization.Words)
                FormField(Strings.businessRegistration, registration, { registration = it }, KeyboardCapitalization.Characters)
                FormField(Strings.taxNumber, taxNumber, { taxNumber = it }, KeyboardCapitalization.Characters)
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onCancel, enabled = !isSaving) { Text(Strings.cancel) }
                Spacer(Modifier.width(8.dp))
                Button(
                    enabled = !isSaving,
                    onClick = {
                        onSave(
                            ProfileUpdateRequest(
                                firstName = firstName.trim(),
                                lastName = lastName.trim(),
                                phoneNumber = phone.trim(),
                                clientType = clientType,
                                // Business fields are cleared when buying as an individual.
                                businessName = if (isBusiness) businessName.trim() else "",
                                businessRegistration = if (isBusiness) registration.trim() else "",
                                taxNumber = if (isBusiness) taxNumber.trim() else ""
                            )
                        )
                    }
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                    } else {
                        Text(Strings.save)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileAvatar(url: String?) {
    val imageUrl = url.toImageUrl()
    val modifier = Modifier.size(88.dp).clip(CircleShape)
    if (imageUrl != null) {
        RemoteImage(url = imageUrl, contentDescription = Strings.navProfile, modifier = modifier)
    } else {
        Surface(modifier = modifier, color = MaterialTheme.colorScheme.primaryContainer) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(48.dp)
                )
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    action: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            SectionHeader(title, action)
            content()
        }
    }
}

@Composable
private fun LoadingRow() {
    Box(Modifier.fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
    }
}

@Composable
private fun ErrorRow(message: String, onRetry: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = onRetry) { Text(Strings.retry) }
    }
}

@Composable
private fun AddressesCard(
    addresses: List<Address>,
    isLoading: Boolean,
    error: String?,
    onAdd: () -> Unit,
    onEdit: (Address) -> Unit,
    onRetry: () -> Unit
) {
    SectionCard(
        title = Strings.myAddresses,
        action = { if (!isLoading && error == null) TextButton(onClick = onAdd) { Text(Strings.addAddress) } }
    ) {
        when {
            isLoading && addresses.isEmpty() -> LoadingRow()
            error != null && addresses.isEmpty() -> ErrorRow(error, onRetry)
            addresses.isEmpty() -> Text(
                Strings.noAddressYet,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            else -> addresses.forEachIndexed { index, address ->
                if (index > 0) HorizontalDivider(Modifier.padding(vertical = 8.dp))
                AddressItem(address = address, onEdit = { onEdit(address) })
            }
        }
    }
}

@Composable
private fun AddressItem(address: Address, onEdit: () -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = address.label.ifBlank { address.recipientName },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f, fill = false)
            )
            if (address.isDefault) {
                Spacer(Modifier.width(8.dp))
                Surface(shape = MaterialTheme.shapes.small, color = BurundiGreenPrimary.copy(alpha = 0.12f)) {
                    Text(
                        Strings.defaultAddress,
                        style = MaterialTheme.typography.labelSmall,
                        color = BurundiGreenPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onEdit) { Text(Strings.editLabel) }
        }
        InfoLine(Strings.recipientName, address.recipientName)
        InfoLine(Strings.phoneNumber, address.phoneNumber)
        InfoLine(Strings.province, address.province)
        InfoLine(Strings.commune, address.commune)
        InfoLine(Strings.zone, address.zone)
        InfoLine(Strings.colline, address.colline)
        InfoLine(Strings.addressDetails, address.details)
    }
}
