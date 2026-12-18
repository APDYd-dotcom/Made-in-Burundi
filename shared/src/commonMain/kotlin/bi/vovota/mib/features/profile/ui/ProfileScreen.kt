package bi.vovota.mib.features.profile.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AddLocationAlt
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bi.vovota.mib.core.config.toImageUrl
import bi.vovota.mib.core.i18n.AppLanguage
import bi.vovota.mib.core.i18n.LanguageManager
import bi.vovota.mib.core.i18n.Strings
import bi.vovota.mib.core.theme.BurundiGreenDark
import bi.vovota.mib.core.theme.BurundiGreenPrimary
import bi.vovota.mib.core.theme.BurundiRedAccent
import bi.vovota.mib.core.ui.FormField
import bi.vovota.mib.core.ui.MibTopBar
import bi.vovota.mib.core.ui.RemoteImage
import bi.vovota.mib.features.orders.data.Address
import bi.vovota.mib.features.orders.data.summary
import bi.vovota.mib.features.orders.ui.AddressFormDialog
import bi.vovota.mib.features.profile.data.CLIENT_BUSINESS
import bi.vovota.mib.features.profile.data.CLIENT_INDIVIDUAL
import bi.vovota.mib.features.profile.data.Profile
import bi.vovota.mib.features.profile.data.ProfileUpdateRequest
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

private val CardShape = RoundedCornerShape(16.dp)
private val SubtleText = Color(0xFF6B7280)

@Composable
fun ProfileScreen(
    isLoggedIn: Boolean = false,
    userName: String = "",
    userEmail: String = "",
    onNavigateToLogin: () -> Unit = {},
    onLogout: () -> Unit = {},
    viewModel: ProfileViewModel = koinViewModel(),
    languageManager: LanguageManager = koinInject()
) {
    val state by viewModel.state.collectAsState()
    val language by languageManager.currentLanguage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var confirmLogout by remember { mutableStateOf(false) }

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

    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            icon = { Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, tint = BurundiRedAccent) },
            title = { Text(Strings.logoutConfirmTitle) },
            text = { Text(Strings.logoutConfirmText) },
            confirmButton = {
                Button(
                    onClick = { confirmLogout = false; onLogout() },
                    colors = ButtonDefaults.buttonColors(containerColor = BurundiRedAccent)
                ) { Text(Strings.logout) }
            },
            dismissButton = { TextButton(onClick = { confirmLogout = false }) { Text(Strings.cancel) } }
        )
    }

    Scaffold(
        topBar = { MibTopBar(title = Strings.navProfile) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val profile = state.profile
            if (isLoggedIn) {
                Spacer(Modifier.height(65.dp))
                ProfileHeader(
                    name = profile?.fullName?.takeIf { it.isNotBlank() } ?: userName.ifBlank { Strings.navProfile },
                    email = profile?.user?.email?.takeIf { it.isNotBlank() } ?: userEmail,
                    pictureUrl = profile?.user?.profilePicture,
                    isBusiness = profile?.isBusiness == true,
                    onEdit = if (profile != null && !state.isEditing) viewModel::startEditing else null
                )

                SectionTitle(Strings.accountSection)
                when {
                    profile != null && state.isEditing -> ProfileEditCard(
                        profile = profile,
                        isSaving = state.isSaving,
                        onSave = viewModel::saveProfile,
                        onCancel = viewModel::cancelEditing
                    )
                    profile != null -> AccountGroup(profile = profile, onEdit = viewModel::startEditing)
                    state.isLoading -> GroupCard { LoadingRow() }
                    else -> GroupCard {
                        ErrorRow(state.profileError ?: Strings.profileLoadFailed, onRetry = viewModel::load)
                    }
                }

                SectionTitle(Strings.myAddresses)
                AddressesGroup(
                    addresses = state.addresses,
                    isLoading = state.isLoadingAddresses,
                    error = state.addressesError,
                    onAdd = { viewModel.openAddressForm() },
                    onEdit = viewModel::openAddressForm,
                    onRetry = viewModel::load
                )
            } else {
                SignedOutHeader(onLogin = onNavigateToLogin)
            }

            SectionTitle(Strings.preferencesSection)
            GroupCard {
                LanguageRow(selected = language, onSelect = languageManager::setLanguage)
            }

            if (isLoggedIn) {
                Spacer(Modifier.height(8.dp))
                GroupCard {
                    SettingsRow(
                        icon = Icons.AutoMirrored.Outlined.Logout,
                        title = Strings.logout,
                        tint = BurundiRedAccent,
                        showChevron = false,
                        onClick = { confirmLogout = true }
                    )
                }
            }

            Text(
                text = Strings.appName,
                style = MaterialTheme.typography.labelSmall,
                color = SubtleText,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 8.dp)
            )
        }
    }
}

// ---------- Header ----------

/** White card with a brand-green band at the top, behind the avatar. */
@Composable
private fun HeaderCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = CardShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .background(Brush.horizontalGradient(listOf(BurundiGreenPrimary, BurundiGreenDark)))
            )
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 28.dp, bottom = 20.dp, start = 16.dp, end = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                content = content
            )
        }
    }
}

@Composable
private fun ProfileHeader(
    name: String,
    email: String,
    pictureUrl: String?,
    isBusiness: Boolean,
    onEdit: (() -> Unit)?
) {
    HeaderCard {
        Avatar(url = pictureUrl)
        Spacer(Modifier.height(12.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        if (email.isNotBlank()) {
            Text(
                text = email,
                style = MaterialTheme.typography.bodyMedium,
                color = SubtleText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.height(10.dp))
        Pill(
            icon = if (isBusiness) Icons.Outlined.Business else Icons.Filled.Person,
            text = if (isBusiness) Strings.clientBusiness else Strings.clientIndividual
        )
        if (onEdit != null) {
            Spacer(Modifier.height(16.dp))
            OutlinedButton(
                onClick = onEdit,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, BurundiGreenPrimary),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Outlined.Edit, contentDescription = null, tint = BurundiGreenPrimary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(Strings.editProfile, color = BurundiGreenPrimary, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun SignedOutHeader(onLogin: () -> Unit) {
    HeaderCard {
        Avatar(url = null)
        Spacer(Modifier.height(12.dp))
        Text(Strings.loginTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(
            text = Strings.loginSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = SubtleText,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onLogin,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) { Text(Strings.continueWithGoogle, fontWeight = FontWeight.SemiBold) }
    }
}

/** Round photo with a white ring; a person icon when there is no photo. */
@Composable
private fun Avatar(url: String?) {
    val imageUrl = url.toImageUrl()
    val ring = Modifier
        .size(92.dp)
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.surface)
        .padding(3.dp)
        .clip(CircleShape)
    if (imageUrl != null) {
        RemoteImage(url = imageUrl, contentDescription = Strings.navProfile, modifier = ring)
    } else {
        Box(ring.background(Color(0xFFE7F2E9)), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Person, contentDescription = null, tint = BurundiGreenPrimary, modifier = Modifier.size(48.dp))
        }
    }
}

@Composable
private fun Pill(icon: ImageVector, text: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(BurundiGreenPrimary.copy(alpha = 0.10f))
            .padding(horizontal = 12.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = BurundiGreenPrimary, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, color = BurundiGreenPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

// ---------- Sections ----------

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.8.sp,
        color = SubtleText,
        modifier = Modifier.padding(start = 4.dp, top = 16.dp, bottom = 2.dp)
    )
}

@Composable
private fun GroupCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = CardShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(content = content)
    }
}

@Composable
private fun RowDivider() =
    HorizontalDivider(
        modifier = Modifier.padding(start = 64.dp),
        thickness = 0.5.dp,
        color = MaterialTheme.colorScheme.outlineVariant
    )

@Composable
private fun IconTile(icon: ImageVector, tint: Color) {
    Box(
        modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(tint.copy(alpha = 0.10f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
    }
}

/** Icon tile, title and optional value; tappable (with a chevron) when [onClick] is set. */
@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    value: String? = null,
    tint: Color = BurundiGreenPrimary,
    showChevron: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconTile(icon, tint)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = if (tint == BurundiRedAccent) BurundiRedAccent else MaterialTheme.colorScheme.onSurface
            )
            if (value != null) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SubtleText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        when {
            trailing != null -> trailing()
            onClick != null && showChevron -> Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = SubtleText
            )
        }
    }
}

@Composable
private fun AccountGroup(profile: Profile, onEdit: () -> Unit) {
    GroupCard {
        SettingsRow(Icons.Outlined.Email, Strings.emailLabel, profile.user.email.ifBlank { Strings.notSet })
        RowDivider()
        SettingsRow(Icons.Outlined.Phone, Strings.phoneNumber, profile.user.phoneNumber.ifBlank { Strings.notSet }, onClick = onEdit)
        RowDivider()
        SettingsRow(
            Icons.Outlined.Storefront,
            Strings.clientTypeLabel,
            if (profile.isBusiness) Strings.clientBusiness else Strings.clientIndividual,
            onClick = onEdit
        )
        if (profile.isBusiness) {
            RowDivider()
            SettingsRow(Icons.Outlined.Business, Strings.businessName, profile.businessName.ifBlank { Strings.notSet }, onClick = onEdit)
            RowDivider()
            SettingsRow(
                Icons.Outlined.Badge,
                Strings.businessRegistration,
                profile.businessRegistration.ifBlank { Strings.notSet },
                onClick = onEdit
            )
            RowDivider()
            SettingsRow(
                Icons.AutoMirrored.Outlined.ReceiptLong,
                Strings.taxNumber,
                profile.taxNumber.ifBlank { Strings.notSet },
                onClick = onEdit
            )
        }
    }
}

@Composable
private fun AddressesGroup(
    addresses: List<Address>,
    isLoading: Boolean,
    error: String?,
    onAdd: () -> Unit,
    onEdit: (Address) -> Unit,
    onRetry: () -> Unit
) {
    GroupCard {
        when {
            isLoading && addresses.isEmpty() -> LoadingRow()
            error != null && addresses.isEmpty() -> ErrorRow(error, onRetry)
            else -> {
                addresses.forEach { address ->
                    AddressRow(address = address, onEdit = { onEdit(address) })
                    RowDivider()
                }
                SettingsRow(
                    icon = Icons.Outlined.AddLocationAlt,
                    title = Strings.addAddress,
                    value = if (addresses.isEmpty()) Strings.noAddressYet else null,
                    onClick = onAdd
                )
            }
        }
    }
}

@Composable
private fun AddressRow(address: Address, onEdit: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onEdit).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        IconTile(Icons.Outlined.LocationOn, BurundiGreenPrimary)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = address.label.ifBlank { address.recipientName },
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (address.isDefault) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = Strings.defaultAddress,
                        color = BurundiGreenPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(BurundiGreenPrimary.copy(alpha = 0.10f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            val contact = listOf(address.recipientName, address.phoneNumber).filter { it.isNotBlank() }.joinToString(" · ")
            if (contact.isNotBlank()) {
                Text(contact, style = MaterialTheme.typography.bodyMedium, color = SubtleText, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (address.summary.isNotBlank()) {
                Text(address.summary, style = MaterialTheme.typography.bodyMedium, color = SubtleText)
            }
            if (address.details.isNotBlank()) {
                Text(
                    address.details,
                    style = MaterialTheme.typography.bodySmall,
                    color = SubtleText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Icon(
            Icons.Outlined.Edit,
            contentDescription = Strings.editLabel,
            tint = SubtleText,
            modifier = Modifier.padding(start = 8.dp, top = 8.dp).size(18.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LanguageRow(selected: AppLanguage, onSelect: (AppLanguage) -> Unit) {
    SettingsRow(
        icon = Icons.Outlined.Language,
        title = Strings.languageLabel,
        trailing = {
            val options = listOf(AppLanguage.ENGLISH to "EN", AppLanguage.FRENCH to "FR")
            SingleChoiceSegmentedButtonRow(Modifier.width(120.dp)) {
                options.forEachIndexed { index, (language, label) ->
                    SegmentedButton(
                        selected = selected == language,
                        onClick = { onSelect(language) },
                        shape = SegmentedButtonDefaults.itemShape(index, options.size),
                        icon = {},
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = BurundiGreenPrimary.copy(alpha = 0.12f),
                            activeContentColor = BurundiGreenPrimary,
                            activeBorderColor = BurundiGreenPrimary
                        )
                    ) { Text(label, fontWeight = FontWeight.SemiBold) }
                }
            }
        }
    )
}

// ---------- Edit form ----------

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

    GroupCard {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(Strings.personalInfo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            FormField(Strings.firstName, firstName, { firstName = it }, KeyboardCapitalization.Words)
            FormField(Strings.lastName, lastName, { lastName = it }, KeyboardCapitalization.Words)
            FormField(Strings.phoneNumber, phone, { phone = it }, keyboardType = KeyboardType.Phone)

            Text(Strings.clientTypeLabel, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !isBusiness,
                    onClick = { clientType = CLIENT_INDIVIDUAL },
                    label = { Text(Strings.clientIndividual, fontWeight = FontWeight.Medium) },
                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    shape = RoundedCornerShape(20.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    border = null
                )
                FilterChip(
                    selected = isBusiness,
                    onClick = { clientType = CLIENT_BUSINESS },
                    label = { Text(Strings.clientBusiness, fontWeight = FontWeight.Medium) },
                    leadingIcon = { Icon(Icons.Outlined.Business, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    shape = RoundedCornerShape(20.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    border = null
                )
            }

            if (isBusiness) {
                Text(
                    Strings.businessInfo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 8.dp)
                )
                FormField(Strings.businessName, businessName, { businessName = it }, KeyboardCapitalization.Words)
                FormField(Strings.businessRegistration, registration, { registration = it }, KeyboardCapitalization.Characters)
                FormField(Strings.taxNumber, taxNumber, { taxNumber = it }, KeyboardCapitalization.Characters)
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    enabled = !isSaving,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.weight(1f).height(46.dp)
                ) { Text(Strings.cancel) }
                Button(
                    enabled = !isSaving,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.weight(1f).height(46.dp),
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
                        Text(Strings.save, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

// ---------- States ----------

@Composable
private fun LoadingRow() {
    Box(Modifier.fillMaxWidth().padding(vertical = 20.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
    }
}

@Composable
private fun ErrorRow(message: String, onRetry: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = onRetry) { Text(Strings.retry) }
    }
}
