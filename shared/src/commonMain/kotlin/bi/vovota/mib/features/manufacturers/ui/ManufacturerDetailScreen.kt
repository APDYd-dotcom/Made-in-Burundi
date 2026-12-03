package bi.vovota.mib.features.manufacturers.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import bi.vovota.mib.core.i18n.Strings
import bi.vovota.mib.core.theme.BurundiGreenPrimary
import bi.vovota.mib.core.theme.SurfaceVariantLight
import bi.vovota.mib.core.ui.CenteredBox
import bi.vovota.mib.core.ui.ErrorView
import bi.vovota.mib.core.ui.RemoteImage
import bi.vovota.mib.core.ui.ShimmerBox
import bi.vovota.mib.features.manufacturers.data.Manufacturer
import bi.vovota.mib.features.manufacturers.data.logoUrl
import bi.vovota.mib.features.products.ui.ProductCard
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManufacturerDetailScreen(
    slug: String,
    onBack: () -> Unit,
    onProductClick: (String) -> Unit,
    viewModel: ManufacturerDetailViewModel = koinViewModel()
) {
    LaunchedEffect(slug) { viewModel.load(slug) }
    val state by viewModel.state.collectAsState()
    val manufacturer = state.manufacturer

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(manufacturer?.name.orEmpty(), maxLines = 1, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = Strings.backDescription)
                    }
                }
            )
        }
    ) { padding ->
        val error = state.errorMessage
        when {
            state.isLoading -> Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
                ShimmerBox(Modifier.size(96.dp).clip(RoundedCornerShape(16.dp)))
                Spacer(Modifier.height(16.dp))
                ShimmerBox(Modifier.fillMaxWidth(0.6f).height(24.dp))
                Spacer(Modifier.height(12.dp))
                ShimmerBox(Modifier.fillMaxWidth().height(80.dp))
            }
            error != null || manufacturer == null -> CenteredBox(Modifier.padding(padding)) {
                ErrorView(error ?: Strings.errorServer, onRetry = { viewModel.load(slug, force = true) })
            }
            else -> LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    ManufacturerHeader(manufacturer)
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        text = Strings.productsTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (state.products.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = Strings.noProductsForManufacturer,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(state.products, key = { it.id }) { product ->
                        ProductCard(product = product, onClick = { onProductClick(product.slug) })
                    }
                }
            }
        }
    }
}

@Composable
private fun ManufacturerHeader(manufacturer: Manufacturer) {
    Column(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RemoteImage(
                url = manufacturer.logoUrl,
                contentDescription = manufacturer.name,
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceVariantLight),
                contentScale = ContentScale.Fit
            )
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = manufacturer.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                if (manufacturer.isVerified) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Verified,
                            contentDescription = null,
                            tint = BurundiGreenPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = Strings.verifiedLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = BurundiGreenPrimary
                        )
                    }
                }
                val subtitle = listOfNotNull(
                    manufacturer.sector?.takeIf { it.isNotBlank() },
                    manufacturer.location?.takeIf { it.isNotBlank() }
                ).joinToString(" • ")
                if (subtitle.isNotEmpty()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        manufacturer.description?.takeIf { it.isNotBlank() }?.let { description ->
            Spacer(Modifier.height(16.dp))
            InfoBlock(Strings.aboutLabel, description)
        }
        manufacturer.certifications?.takeIf { it.isNotBlank() }?.let { certifications ->
            Spacer(Modifier.height(12.dp))
            InfoBlock(Strings.certificationsLabel, certifications)
        }
        val contact = listOfNotNull(
            manufacturer.phone?.takeIf { it.isNotBlank() },
            manufacturer.email?.takeIf { it.isNotBlank() }
        ).joinToString("\n")
        if (contact.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            InfoBlock(Strings.contactLabel, contact)
        }
    }
}

@Composable
private fun InfoBlock(title: String, text: String) {
    Column {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
