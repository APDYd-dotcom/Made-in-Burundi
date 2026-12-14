package bi.vovota.mib.features.orders.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import bi.vovota.mib.core.i18n.Strings
import bi.vovota.mib.core.ui.FormField
import bi.vovota.mib.features.orders.data.AddressInput
import bi.vovota.mib.features.orders.data.LocationRepository
import org.koin.compose.koinInject

/**
 * Form for the delivery address. Province, commune, zone and colline/quartier are picked
 * from Burundi's official divisions (see [LocationRepository]); each choice narrows the next list.
 */
@Composable
fun AddressFormDialog(
    initial: AddressInput,
    isSaving: Boolean,
    confirmLabel: String,
    /** Show a "default address" checkbox; when false the address is always saved as default. */
    showDefaultOption: Boolean = false,
    onSave: (AddressInput) -> Unit,
    onDismiss: () -> Unit,
    locations: LocationRepository = koinInject()
) {
    var label by remember { mutableStateOf(initial.label) }
    var recipient by remember { mutableStateOf(initial.recipientName) }
    var phone by remember { mutableStateOf(initial.phoneNumber) }
    var province by remember { mutableStateOf(initial.province) }
    var commune by remember { mutableStateOf(initial.commune) }
    var zone by remember { mutableStateOf(initial.zone) }
    var colline by remember { mutableStateOf(initial.colline) }

    var provinces by remember { mutableStateOf(emptyList<String>()) }
    var communes by remember { mutableStateOf(emptyList<String>()) }
    var zones by remember { mutableStateOf(emptyList<String>()) }
    var collines by remember { mutableStateOf(emptyList<String>()) }
    LaunchedEffect(Unit) { provinces = locations.provinces() }
    LaunchedEffect(province) { communes = if (province.isBlank()) emptyList() else locations.communes(province) }
    LaunchedEffect(province, commune) {
        zones = if (commune.isBlank()) emptyList() else locations.zones(province, commune)
    }
    LaunchedEffect(province, commune, zone) {
        collines = if (zone.isBlank()) emptyList() else locations.collines(province, commune, zone)
    }
    var details by remember { mutableStateOf(initial.details) }
    var isDefault by remember { mutableStateOf(initial.isDefault || !showDefaultOption) }
    // Errors appear only after a first Save attempt, not while the form is being filled.
    var showErrors by remember { mutableStateOf(false) }
    fun required(value: String) = if (showErrors && value.isBlank()) Strings.requiredField else null

    val input = AddressInput(
        label = label.trim(),
        recipientName = recipient.trim(),
        phoneNumber = phone.trim(),
        province = province.trim(),
        commune = commune.trim(),
        zone = zone.trim(),
        colline = colline.trim(),
        details = details.trim(),
        isDefault = isDefault
    )

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = { Text(Strings.deliveryAddress) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    Strings.requiredFieldsHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FormField("${Strings.recipientName} *", recipient, { recipient = it }, KeyboardCapitalization.Words, error = required(recipient))
                FormField("${Strings.phoneNumber} *", phone, { phone = it }, keyboardType = KeyboardType.Phone, error = required(phone))
                LocationPicker(
                    label = "${Strings.province} *",
                    selected = province,
                    options = provinces,
                    error = required(province),
                    onSelected = { province = it; commune = ""; zone = ""; colline = "" }
                )
                LocationPicker(
                    label = "${Strings.commune} *",
                    selected = commune,
                    options = communes,
                    error = required(commune),
                    enabled = province.isNotBlank(),
                    onSelected = { commune = it; zone = ""; colline = "" }
                )
                LocationPicker(
                    label = "${Strings.zone} *",
                    selected = zone,
                    options = zones,
                    error = required(zone),
                    enabled = commune.isNotBlank(),
                    onSelected = { zone = it; colline = "" }
                )
                LocationPicker(
                    label = "${Strings.colline} *",
                    selected = colline,
                    options = collines,
                    error = required(colline),
                    enabled = zone.isNotBlank(),
                    onSelected = { colline = it }
                )
                FormField(Strings.addressDetails, details, { details = it }, KeyboardCapitalization.Sentences, singleLine = false)
                FormField(Strings.addressLabelField, label, { label = it }, KeyboardCapitalization.Words)
                Text(
                    Strings.locationsCredit,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (showDefaultOption) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isDefault, onCheckedChange = { isDefault = it })
                        Text(Strings.defaultAddress, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        },
        confirmButton = {
            val canSave = input.isComplete && input.zone.isNotBlank() && input.colline.isNotBlank()
            // Always tappable: with a field missing, it marks what is missing instead of doing nothing.
            Button(onClick = { if (canSave) onSave(input) else showErrors = true }, enabled = !isSaving) {
                if (isSaving) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text(confirmLabel)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) { Text(Strings.cancel) }
        }
    )
}
