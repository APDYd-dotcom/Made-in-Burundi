package bi.vovota.mib.features.profile.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import bi.vovota.mib.core.i18n.AppLanguage
import bi.vovota.mib.core.i18n.Strings

@Composable
fun ProfileScreen(
    isLoggedIn: Boolean = false,
    userName: String = "",
    userEmail: String = "",
    onNavigateToLogin: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    var selectedLanguage by remember { mutableStateOf(Strings.currentLanguage) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(Strings.navProfile, fontWeight = FontWeight.Bold) }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            if (isLoggedIn) {
                Text(
                    text = userName.ifBlank { Strings.navProfile },
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                if (userEmail.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = userEmail,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Text(
                    text = Strings.navProfile,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(32.dp))

            // Language Selector Card
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Language / Langue",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        FilterChip(
                            selected = selectedLanguage == AppLanguage.ENGLISH,
                            onClick = {
                                selectedLanguage = AppLanguage.ENGLISH
                                Strings.currentLanguage = AppLanguage.ENGLISH
                            },
                            label = { Text("English") }
                        )
                        FilterChip(
                            selected = selectedLanguage == AppLanguage.FRENCH,
                            onClick = {
                                selectedLanguage = AppLanguage.FRENCH
                                Strings.currentLanguage = AppLanguage.FRENCH
                            },
                            label = { Text("Français") }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (isLoggedIn) {
                OutlinedButton(
                    onClick = onLogout,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(Strings.logout)
                }
            } else {
                Button(
                    onClick = onNavigateToLogin,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(Strings.continueWithGoogle)
                }
            }
        }
    }
}
