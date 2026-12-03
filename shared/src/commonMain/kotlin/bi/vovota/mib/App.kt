package bi.vovota.mib

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import bi.vovota.mib.core.storage.StorageManager
import bi.vovota.mib.core.theme.MibTheme
import bi.vovota.mib.features.auth.data.AuthRepository
import bi.vovota.mib.features.auth.ui.LoginScreen
import bi.vovota.mib.features.cart.ui.CartScreen
import bi.vovota.mib.features.home.ui.HomeScreen
import bi.vovota.mib.features.manufacturers.ui.ManufacturersScreen
import bi.vovota.mib.features.orders.ui.OrdersScreen
import bi.vovota.mib.features.profile.ui.ProfileScreen
import bi.vovota.mib.navigation.BottomNavItem
import bi.vovota.mib.navigation.Screen
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.network.ktor3.KtorNetworkFetcherFactory
import org.koin.compose.koinInject

@Composable
fun App() {
    setSingletonImageLoaderFactory { context ->
        ImageLoader.Builder(context)
            .components { add(KtorNetworkFetcherFactory()) }
            .build()
    }

    MibTheme {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        val showBottomBar = BottomNavItem.items.any { it.route == currentRoute }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ) {
                        BottomNavItem.items.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (currentRoute != item.route) {
                                        navController.navigate(item.route) {
                                            navController.graph.findStartDestination().route?.let { startRoute ->
                                                popUpTo(startRoute) {
                                                    saveState = true
                                                }
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.title()
                                    )
                                },
                                label = { Text(item.title()) }
                            )
                        }
                    }
                }
            }
        ) { paddingValues ->
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier.padding(paddingValues)
            ) {
                composable(Screen.Home.route) {
                    HomeScreen()
                }
                composable(Screen.Manufacturers.route) {
                    ManufacturersScreen()
                }
                composable(Screen.Cart.route) {
                    CartScreen()
                }
                composable(Screen.Orders.route) {
                    OrdersScreen()
                }
                composable(Screen.Profile.route) {
                    val authRepository: AuthRepository = koinInject()
                    val storage: StorageManager = koinInject()
                    val isLoggedIn by authRepository.isLoggedIn.collectAsState()
                    ProfileScreen(
                        isLoggedIn = isLoggedIn,
                        userName = storage.getUserName().orEmpty(),
                        userEmail = storage.getUserEmail().orEmpty(),
                        onNavigateToLogin = { navController.navigate(Screen.Login.route) },
                        onLogout = { authRepository.logout() }
                    )
                }
                composable(Screen.Login.route) {
                    LoginScreen(
                        onLoginSuccess = { navController.popBackStack() },
                        onSkip = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
