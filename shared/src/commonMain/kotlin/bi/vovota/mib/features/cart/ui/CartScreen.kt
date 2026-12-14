package bi.vovota.mib.features.cart.ui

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import bi.vovota.mib.core.config.AppConfig
import bi.vovota.mib.core.i18n.Strings
import bi.vovota.mib.core.theme.BurundiGreenPrimary
import bi.vovota.mib.core.ui.RemoteImage
import bi.vovota.mib.features.cart.data.CartItem
import bi.vovota.mib.features.cart.data.lineTotal
import bi.vovota.mib.features.orders.data.Address
import bi.vovota.mib.features.orders.data.summary
import bi.vovota.mib.features.orders.ui.AddressFormDialog
import org.koin.compose.viewmodel.koinViewModel
import bi.vovota.mib.core.ui.MibTopBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    onStartShopping: () -> Unit = {},
    onProductClick: (String) -> Unit = {},
    onLoginClick: () -> Unit = {},
    onOrderCreated: (Int) -> Unit = {},
    viewModel: CartViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val checkout = state.checkout

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is CartEvent.OrderCreated -> onOrderCreated(event.orderId)
                is CartEvent.Error -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    if (checkout.isAddressFormOpen) {
        AddressFormDialog(
            initial = remember { viewModel.addressFormDefaults() },
            isSaving = checkout.isSavingAddress || checkout.isPlacingOrder,
            confirmLabel = if (checkout.address == null) Strings.saveAndOrder else Strings.save,
            onSave = viewModel::saveAddress,
            onDismiss = viewModel::closeAddressForm
        )
    }

    Scaffold(
        topBar = { MibTopBar(title = Strings.navCart) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (state.items.isNotEmpty()) {
                CartSummaryBar(
                    total = state.total,
                    isLoggedIn = state.isLoggedIn,
                    address = checkout.address,
                    isLoadingAddress = checkout.isLoadingAddress,
                    isPlacingOrder = checkout.isPlacingOrder,
                    onAddressClick = viewModel::openAddressForm,
                    onOrderClick = {
                        if (state.isLoggedIn) viewModel.placeOrder() else onLoginClick()
                    }
                )
            }
        }
    ) { padding ->
        if (state.items.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(Strings.emptyCart, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = Strings.cartHint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                Button(onClick = onStartShopping) { Text(Strings.startShopping) }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.items, key = { it.productId }) { item ->
                    CartItemRow(
                        item = item,
                        onClick = { onProductClick(item.slug) },
                        onIncrease = { viewModel.increase(item) },
                        onDecrease = { viewModel.decrease(item) },
                        onRemove = { viewModel.remove(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CartItemRow(
    item: CartItem,
    onClick: () -> Unit,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(12.dp)) {
            RemoteImage(
                url = item.imageUrl,
                contentDescription = item.name,
                modifier = Modifier.size(84.dp).clip(RoundedCornerShape(12.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        item.manufacturerName?.takeIf { it.isNotBlank() }?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = Strings.removeLabel)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onDecrease,
                            enabled = item.quantity > item.minimumOrderQuantity,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = Strings.decreaseQuantity)
                        }
                        Text(
                            text = item.quantity.toString(),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        IconButton(onClick = onIncrease, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Add, contentDescription = Strings.increaseQuantity)
                        }
                    }
                    Text(
                        text = AppConfig.formatPriceBif(item.lineTotal),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = BurundiGreenPrimary
                    )
                }
                Text(
                    text = Strings.minimumOrder(item.minimumOrderQuantity, item.unit),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CartSummaryBar(
    total: Double,
    isLoggedIn: Boolean,
    address: Address?,
    isLoadingAddress: Boolean,
    isPlacingOrder: Boolean,
    onAddressClick: () -> Unit,
    onOrderClick: () -> Unit
) {
    Surface(shadowElevation = 8.dp, color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
            if (isLoggedIn) {
                DeliveryAddressRow(address = address, isLoading = isLoadingAddress, onClick = onAddressClick)
                Spacer(Modifier.height(8.dp))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(Strings.estimatedTotal, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = AppConfig.formatPriceBif(total),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BurundiGreenPrimary
                )
            }
            Text(
                text = Strings.deliveryFeeNote,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onOrderClick,
                enabled = !isPlacingOrder,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isPlacingOrder) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(if (isLoggedIn) Strings.placeOrder else Strings.signInToOrder)
                }
            }
        }
    }
}

@Composable
private fun DeliveryAddressRow(address: Address?, isLoading: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Default.LocationOn,
            contentDescription = null,
            tint = BurundiGreenPrimary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(Strings.deliveryAddress, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            when {
                address != null -> {
                    Text(
                        text = listOf(address.recipientName, address.phoneNumber).filter { it.isNotBlank() }.joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(address.summary, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                isLoading -> Text(Strings.loading, style = MaterialTheme.typography.bodySmall)
                else -> Text(Strings.noAddressYet, style = MaterialTheme.typography.bodySmall)
            }
        }
        if (!isLoading) {
            TextButton(onClick = onClick) { Text(if (address == null) Strings.addAddress else Strings.changeLabel) }
        }
    }
}
