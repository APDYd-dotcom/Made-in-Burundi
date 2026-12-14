package bi.vovota.mib.features.orders.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import bi.vovota.mib.core.i18n.Strings
import bi.vovota.mib.core.theme.BurundiGreenPrimary
import bi.vovota.mib.core.theme.BurundiRedAccent
import bi.vovota.mib.core.theme.TextSecondary

private fun statusColor(status: String?): Color = when (status?.uppercase()) {
    "PENDING" -> Color(0xFFB26A00)
    "CONFIRMED", "PROCESSING", "READY", "OUT_FOR_DELIVERY", "SHIPPED" -> Color(0xFF1A5FB4)
    "DELIVERED", "COMPLETED" -> BurundiGreenPrimary
    "CANCELLED", "CANCELED" -> BurundiRedAccent
    else -> TextSecondary
}

@Composable
fun OrderStatusChip(status: String?, modifier: Modifier = Modifier) {
    val color = statusColor(status)
    Surface(
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Text(
            text = Strings.orderStatus(status),
            color = color,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
