package bi.vovota.mib.features.orders.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import bi.vovota.mib.core.config.AppConfig
import bi.vovota.mib.core.i18n.Strings
import bi.vovota.mib.core.theme.BurundiGreenPrimary
import bi.vovota.mib.core.ui.CenteredBox
import bi.vovota.mib.core.ui.ErrorView
import bi.vovota.mib.core.ui.ShimmerBox
import bi.vovota.mib.features.orders.data.Order
import bi.vovota.mib.features.orders.data.OrderItem
import bi.vovota.mib.features.orders.data.toDisplayDate
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailScreen(
    orderId: Int,
    onBack: () -> Unit,
    viewModel: OrderDetailViewModel = koinViewModel()
) {
    LaunchedEffect(orderId) { viewModel.load(orderId) }
    val state by viewModel.state.collectAsState()
    val order = state.order

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(order?.orderNumber?.ifBlank { null } ?: Strings.orderDetails, fontWeight = FontWeight.Bold) },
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
            state.isLoading -> Column(
                Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ShimmerBox(Modifier.fillMaxWidth().height(90.dp).clip(RoundedCornerShape(16.dp)))
                ShimmerBox(Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(16.dp)))
            }
            error != null || order == null -> CenteredBox(Modifier.padding(padding)) {
                ErrorView(error ?: Strings.errorServer, onRetry = { viewModel.load(orderId, force = true) })
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { OrderHeaderCard(order) }
                item {
                    SectionCard(title = Strings.itemsLabel) {
                        order.items.forEachIndexed { index, item ->
                            if (index > 0) HorizontalDivider(Modifier.padding(vertical = 10.dp))
                            OrderItemRow(item)
                        }
                    }
                }
                item { SummaryCard(order) }
                order.customerNotes?.takeIf { it.isNotBlank() }?.let { notes ->
                    item {
                        SectionCard(title = Strings.notesLabel) {
                            Text(notes, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun OrderHeaderCard(order: Order) {
    SectionCard(title = order.orderNumber.ifBlank { "#${order.id}" }) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = order.createdAt.toDisplayDate(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OrderStatusChip(order.status)
        }
    }
}

@Composable
private fun OrderItemRow(item: OrderItem) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(Modifier.weight(1f)) {
            Text(item.productName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            item.manufacturerName?.takeIf { it.isNotBlank() }?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                text = "${item.quantity} × ${AppConfig.formatPriceBif(item.unitPrice)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = AppConfig.formatPriceBif(item.totalPrice),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun SummaryCard(order: Order) {
    SectionCard(title = Strings.orderSummary) {
        SummaryLine(Strings.subtotalLabel, AppConfig.formatPriceBif(order.subtotal))
        SummaryLine(Strings.deliveryFeeLabel, AppConfig.formatPriceBif(order.deliveryFee))
        if (!order.discount.isNullOrBlank() && (order.discount.toDoubleOrNull() ?: 0.0) != 0.0) {
            SummaryLine(Strings.discountLabel, "- " + AppConfig.formatPriceBif(order.discount))
        }
        HorizontalDivider(Modifier.padding(vertical = 8.dp))
        SummaryLine(
            label = Strings.totalLabel,
            value = AppConfig.formatPriceBif(order.totalAmount),
            bold = true,
            valueColor = BurundiGreenPrimary
        )
        Spacer(Modifier.height(10.dp))
        SummaryLine(Strings.paymentLabel, Strings.paymentMethodLabel(order.paymentMethod))
        SummaryLine(Strings.paymentStatusLabel, order.paymentStatus?.takeIf { it.isNotBlank() }?.lowercase()?.replaceFirstChar { it.uppercase() } ?: "-")
    }
}

@Composable
private fun SummaryLine(
    label: String,
    value: String,
    bold: Boolean = false,
    valueColor: androidx.compose.ui.graphics.Color = androidx.compose.ui.graphics.Color.Unspecified
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            color = valueColor
        )
    }
}
