package bi.vovota.mib.core.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bi.vovota.mib.core.i18n.Strings

/*
 * One look for every screen's top bar: white, hairline bottom border, no colour shift on scroll.
 *  - Main tabs:    MibTopBar(title)                 bold title on the left
 *  - Detail pages: MibTopBar(title, onBack = ...)   round back button, centred title
 *  - Home:         MibTopBar(content = { logo })    any custom content on the left
 * Height is 48dp (Material's default is 64dp).
 */

private val BarHeight = 42.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun barColors(): TopAppBarColors = TopAppBarDefaults.topAppBarColors(
    containerColor = MaterialTheme.colorScheme.surface,
    scrolledContainerColor = MaterialTheme.colorScheme.surface,
    titleContentColor = MaterialTheme.colorScheme.onSurface,
    actionIconContentColor = MaterialTheme.colorScheme.onSurface,
    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MibTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Column {
        if (onBack != null) {
            TopAppBar(
                title = {
                    Text(
                        text = title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = { BackButton(onBack) },
                actions = actions,
                colors = barColors(),
                expandedHeight = BarHeight
            )
        } else {
            TopAppBar(
                title = {
                    Text(
                        text = title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.3).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                actions = actions,
                colors = barColors(),
                expandedHeight = BarHeight
            )
        }
    }
}

/** Top bar with custom content on the left (the logo on Home). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MibTopBar(
    content: @Composable () -> Unit,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Column {
        TopAppBar(title = content, actions = actions, colors = barColors(),
                expandedHeight = BarHeight)

    }
}

/** Round, lightly filled icon button used for the back button and bar actions. */
@Composable
fun TopBarIconButton(icon: ImageVector, contentDescription: String?, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = Modifier.padding(horizontal = 6.dp).size(38.dp)
    ) {
        Icon(icon, contentDescription = contentDescription, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun BackButton(onBack: () -> Unit) =
    TopBarIconButton(Icons.AutoMirrored.Filled.ArrowBack, Strings.backDescription, onBack)

@Composable
private fun TopBarDivider() =
    HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
