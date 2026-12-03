package bi.vovota.mib.features.manufacturers.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import bi.vovota.mib.core.i18n.Strings
import bi.vovota.mib.core.ui.CenteredBox
import bi.vovota.mib.core.ui.EmptyView
import bi.vovota.mib.core.ui.ErrorView
import bi.vovota.mib.core.ui.ShimmerBox
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManufacturersScreen(
    onManufacturerClick: (String) -> Unit = {},
    viewModel: ManufacturersViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(Strings.navManufacturers, fontWeight = FontWeight.Bold) })
        }
    ) { padding ->
        val error = state.errorMessage
        when {
            state.isLoading -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                userScrollEnabled = false
            ) {
                items(5) {
                    ShimmerBox(Modifier.fillMaxWidth().height(88.dp).clip(RoundedCornerShape(16.dp)))
                }
            }
            error != null -> CenteredBox(Modifier.padding(padding)) {
                ErrorView(error, onRetry = viewModel::load)
            }
            state.manufacturers.isEmpty() -> CenteredBox(Modifier.padding(padding)) {
                EmptyView(Strings.noManufacturers)
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.manufacturers, key = { it.id }) { manufacturer ->
                    ManufacturerCard(
                        manufacturer = manufacturer,
                        onClick = { onManufacturerClick(manufacturer.slug) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
