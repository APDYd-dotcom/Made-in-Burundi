package bi.vovota.mib.features.products.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import bi.vovota.mib.core.i18n.Strings
import bi.vovota.mib.core.theme.BurundiGreenPrimary
import bi.vovota.mib.core.theme.BorderLight
import bi.vovota.mib.core.ui.CenteredBox
import bi.vovota.mib.core.ui.ErrorView
import bi.vovota.mib.core.ui.RemoteImage
import bi.vovota.mib.core.ui.ShimmerBox
import bi.vovota.mib.features.manufacturers.ui.ManufacturerCard
import bi.vovota.mib.features.products.data.Product
import bi.vovota.mib.features.products.data.displayPrice
import bi.vovota.mib.features.products.data.galleryUrls
import bi.vovota.mib.features.products.data.unitSuffix
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    slug: String,
    onBack: () -> Unit,
    onManufacturerClick: (String) -> Unit,
    onViewCart: () -> Unit = {},
    viewModel: ProductDetailViewModel = koinViewModel()
) {
    LaunchedEffect(slug) { viewModel.load(slug) }
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val product = state.product

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = product?.name.orEmpty(),
                        maxLines = 1,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = Strings.backDescription)
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (product != null) {
                AddToCartBar(
                    product = product,
                    onAddToCart = {
                        viewModel.addToCart()
                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            val result = snackbarHostState.showSnackbar(
                                message = Strings.addedToCart,
                                actionLabel = Strings.viewCart
                            )
                            if (result == SnackbarResult.ActionPerformed) onViewCart()
                        }
                    }
                )
            }
        }
    ) { padding ->
        val error = state.errorMessage
        when {
            state.isLoading -> Column(Modifier.fillMaxSize().padding(padding)) {
                ShimmerBox(Modifier.fillMaxWidth().aspectRatio(1.2f))
                Spacer(Modifier.height(16.dp))
                ShimmerBox(Modifier.padding(horizontal = 16.dp).fillMaxWidth(0.7f).height(24.dp))
                Spacer(Modifier.height(12.dp))
                ShimmerBox(Modifier.padding(horizontal = 16.dp).fillMaxWidth(0.4f).height(20.dp))
            }
            error != null || product == null -> CenteredBox(Modifier.padding(padding)) {
                ErrorView(error ?: Strings.errorServer, onRetry = { viewModel.load(slug, force = true) })
            }
            else -> Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
            ) {
                ProductGallery(product)
                Column(Modifier.padding(16.dp)) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = product.displayPrice + product.unitSuffix,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = BurundiGreenPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = Strings.minimumOrder(product.minimumOrderQuantity, product.unit),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        product.categoryName?.takeIf { it.isNotBlank() }?.let { name ->
                            AssistChip(onClick = {}, label = { Text(name) })
                        }
                        product.sku?.takeIf { it.isNotBlank() }?.let { sku ->
                            AssistChip(onClick = {}, label = { Text("${Strings.sku}: $sku") })
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = Strings.descriptionLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = product.description?.takeIf { it.isNotBlank() } ?: Strings.noDescription,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    val manufacturer = state.manufacturer
                    if (manufacturer != null) {
                        Spacer(Modifier.height(24.dp))
                        Text(
                            text = Strings.manufacturerLabel,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        ManufacturerCard(
                            manufacturer = manufacturer,
                            onClick = { onManufacturerClick(manufacturer.slug) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun ProductGallery(product: Product) {
    val urls = product.galleryUrls
    if (urls.size <= 1) {
        RemoteImage(
            url = urls.firstOrNull(),
            contentDescription = product.name,
            modifier = Modifier.fillMaxWidth().aspectRatio(1.2f)
        )
        return
    }

    val pagerState = rememberPagerState(pageCount = { urls.size })
    Box {
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxWidth().aspectRatio(1.2f)) { page ->
            RemoteImage(
                url = urls[page],
                contentDescription = product.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
        Row(
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            repeat(urls.size) { index ->
                Box(
                    Modifier
                        .size(if (pagerState.currentPage == index) 10.dp else 8.dp)
                        .background(
                            if (pagerState.currentPage == index) BurundiGreenPrimary else BorderLight,
                            CircleShape
                        )
                )
            }
        }
    }
}

@Composable
private fun AddToCartBar(product: Product, onAddToCart: () -> Unit) {
    Surface(shadowElevation = 8.dp, color = MaterialTheme.colorScheme.surface) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = Strings.total,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = product.displayPrice,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BurundiGreenPrimary
                )
            }
            Spacer(Modifier.width(12.dp))
            Button(onClick = onAddToCart, shape = RoundedCornerShape(24.dp)) {
                Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(Strings.addToCart)
            }
        }
    }
}
