package bi.vovota.mib.features.orders.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import bi.vovota.mib.core.i18n.Strings

/** Lists this long or shorter are picked from directly; longer ones can also be filtered by typing. */
private const val SEARCH_FROM = 8

/**
 * Drop-down that only accepts a value from [options]. Typing filters the list; the value is set
 * when an entry is tapped, when the typed text matches an entry exactly, or on Done when one entry is left.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationPicker(
    label: String,
    selected: String,
    options: List<String>,
    onSelected: (String) -> Unit,
    enabled: Boolean = true,
    /** Message shown under the field in error colour, e.g. "Required"; null = no error. */
    error: String? = null,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf(selected) }
    val searchable = options.size > SEARCH_FROM

    // Back to the picked value whenever the menu closes or the value changes from outside.
    LaunchedEffect(selected, expanded) { if (!expanded) query = selected }

    fun pick(option: String) {
        query = option
        expanded = false
        if (option != selected) onSelected(option)
    }

    val shown = if (searchable && expanded && query != selected) {
        options.filter { it.contains(query.trim(), ignoreCase = true) }
    } else {
        options
    }

    ExposedDropdownMenuBox(
        expanded = expanded && enabled,
        onExpandedChange = { if (enabled) expanded = it },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { text ->
                query = text
                expanded = true
                // A name typed in full counts as picked, so the form does not stay incomplete.
                options.firstOrNull { it.equals(text.trim(), ignoreCase = true) }?.let { match ->
                    if (match != selected) onSelected(match)
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { shown.singleOrNull()?.let(::pick) ?: run { expanded = false } }),
            isError = error != null,
            supportingText = error?.let { { Text(it) } },
            readOnly = !searchable,
            enabled = enabled,
            singleLine = true,
            label = { Text(label) },
            placeholder = if (searchable) ({ Text(Strings.typeToSearch) }) else null,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded && enabled) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(
                    if (searchable) ExposedDropdownMenuAnchorType.PrimaryEditable
                    else ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                    enabled
                )
        )
        ExposedDropdownMenu(
            expanded = expanded && enabled,
            onDismissRequest = { expanded = false },
            modifier = Modifier.heightIn(max = 280.dp)
        ) {
            if (shown.isEmpty()) {
                DropdownMenuItem(text = { Text(Strings.noMatch) }, onClick = {}, enabled = false)
            }
            shown.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = { pick(option) },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}
