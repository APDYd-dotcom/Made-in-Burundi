package bi.vovota.mib.features.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bi.vovota.mib.core.i18n.Strings
import bi.vovota.mib.core.theme.BurundiGreenPrimary
import bi.vovota.mib.core.theme.BurundiRedAccent
import bi.vovota.mib.core.ui.CenteredBox
import bi.vovota.mib.core.ui.EmptyView
import bi.vovota.mib.core.ui.ErrorView
import bi.vovota.mib.core.ui.SectionHeader
import bi.vovota.mib.core.ui.ShimmerBox
import bi.vovota.mib.features.manufacturers.ui.ManufacturerCard
import bi.vovota.mib.features.products.data.Product
import bi.vovota.mib.features.products.ui.ProductCard
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onProductClick: (String) -> Unit = {},
    onManufacturerClick: (String) -> Unit = {},
    onCategoryClick: (Int) -> Unit = {},
    onSeeAllProducts: () -> Unit = {},
    onSeeAllFeatured: () -> Unit = {},
    onSeeAllManufacturers: () -> Unit = {},
    viewModel: HomeViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("MADE IN ", fontWeight = FontWeight.Bold, color = BurundiRedAccent, fontSize = 18.sp)
                        Text("BURUNDI", fontWeight = FontWeight.Black, color = BurundiGreenPrimary, fontSize = 18.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        val error = state.errorMessage
        when {
            state.isLoading && !state.hasContent -> HomeSkeleton(Modifier.padding(padding))
            error != null -> CenteredBox(Modifier.padding(padding)) {
                ErrorView(error, onRetry = viewModel::load)
            }
            !state.hasContent -> CenteredBox(Modifier.padding(padding)) {
                EmptyView(Strings.noProductsFound)
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        Text(
                            text = Strings.homeTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = Strings.homeSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))
                        SearchBarButton(onClick = onSeeAllProducts)
                    }
                }

                if (state.categories.isNotEmpty()) {
                    item {
                        Column {
                            SectionHeader(Strings.categories)
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(state.categories, key = { it.id }) { category ->
                                    AssistChip(
                                        onClick = { onCategoryClick(category.id) },
                                        label = { Text(category.name) }
                                    )
                                }
                            }
                        }
                    }
                }

                if (state.featured.isNotEmpty()) {
                    item {
                        ProductRowSection(
                            title = Strings.featuredProducts,
                            products = state.featured,
                            onSeeAll = onSeeAllFeatured,
                            onProductClick = onProductClick
                        )
                    }
                }

                if (state.latest.isNotEmpty()) {
                    item {
                        ProductRowSection(
                            title = Strings.latestProducts,
                            products = state.latest,
                            onSeeAll = onSeeAllProducts,
                            onProductClick = onProductClick
                        )
                    }
                }

                if (state.manufacturers.isNotEmpty()) {
                    item {
                        Column {
                            SectionHeader(
                                title = Strings.featuredManufacturers,
                                actionText = Strings.seeAll,
                                onAction = onSeeAllManufacturers
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(state.manufacturers, key = { it.id }) { manufacturer ->
                                    ManufacturerCard(
                                        manufacturer = manufacturer,
                                        onClick = { onManufacturerClick(manufacturer.slug) },
                                        modifier = Modifier.width(280.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchBarButton(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(12.dp))
            Text(
                text = Strings.searchProducts,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ProductRowSection(
    title: String,
    products: List<Product>,
    onSeeAll: () -> Unit,
    onProductClick: (String) -> Unit
) {
    Column {
        SectionHeader(title = title, actionText = Strings.seeAll, onAction = onSeeAll)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(products, key = { it.id }) { product ->
                ProductCard(
                    product = product,
                    onClick = { onProductClick(product.slug) },
                    modifier = Modifier.width(170.dp)
                )
            }
        }
    }
}

@Composable
private fun HomeSkeleton(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ShimmerBox(Modifier.fillMaxWidth(0.6f).height(26.dp).clip(RoundedCornerShape(8.dp)))
        ShimmerBox(Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(24.dp)))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(2) {
                ShimmerBox(Modifier.weight(1f).aspectRatio(0.75f).clip(RoundedCornerShape(16.dp)))
            }
        }
        ShimmerBox(Modifier.fillMaxWidth().height(80.dp).clip(RoundedCornerShape(16.dp)))
    }
}
