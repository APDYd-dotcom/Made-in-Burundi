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
import bi.vovota.mib.features.cart.data.CartRepository
import bi.vovota.mib.features.cart.ui.CartScreen
import bi.vovota.mib.features.home.ui.HomeScreen
import bi.vovota.mib.features.manufacturers.ui.ManufacturerDetailScreen
import bi.vovota.mib.features.manufacturers.ui.ManufacturersScreen
import bi.vovota.mib.features.orders.ui.OrderDetailScreen
import bi.vovota.mib.features.orders.ui.OrdersScreen
import bi.vovota.mib.features.products.ui.ProductDetailScreen
import bi.vovota.mib.features.products.ui.ProductsScreen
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

        // Number of different products in the cart (badge on the Cart tab).
        val cartRepository: CartRepository = koinInject()
        val cartItems by cartRepository.items.collectAsState()

        // Same behavior as tapping a tab of the bottom bar.
        fun navigateToTab(route: String) {
            navController.navigate(route) {
                navController.graph.findStartDestination().route?.let { startRoute ->
                    popUpTo(startRoute) { saveState = true }
                }
                launchSingleTop = true
                restoreState = true
            }
        }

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
                                    if (item.route == Screen.Cart.route && cartItems.isNotEmpty()) {
                                        BadgedBox(badge = { Badge { Text(cartItems.size.toString()) } }) {
                                            Icon(imageVector = item.icon, contentDescription = item.title())
                                        }
                                    } else {
                                        Icon(imageVector = item.icon, contentDescription = item.title())
                                    }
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
                    HomeScreen(
                        onProductClick = { slug -> navController.navigate(Screen.ProductDetail.createRoute(slug)) },
                        onManufacturerClick = { slug ->
                            navController.navigate(Screen.ManufacturerDetail.createRoute(slug))
                        },
                        onCategoryClick = { id -> navController.navigate(Screen.Products.createRoute(categoryId = id)) },
                        onSeeAllProducts = { navController.navigate(Screen.Products.createRoute()) },
                        onSeeAllFeatured = { navController.navigate(Screen.Products.createRoute(featured = true)) },
                        onSeeAllManufacturers = {
                            navController.navigate(Screen.Manufacturers.route) {
                                popUpTo(Screen.Home.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
                composable(Screen.Manufacturers.route) {
                    ManufacturersScreen(
                        onManufacturerClick = { slug ->
                            navController.navigate(Screen.ManufacturerDetail.createRoute(slug))
                        }
                    )
                }
                composable(Screen.Cart.route) {
                    CartScreen(
                        onStartShopping = { navigateToTab(Screen.Home.route) },
                        onProductClick = { slug -> navController.navigate(Screen.ProductDetail.createRoute(slug)) },
                        onLoginClick = { navController.navigate(Screen.Login.route) },
                        onOrderCreated = { orderId ->
                            navController.navigate(Screen.OrderDetail.createRoute(orderId)) {
                                popUpTo(Screen.Cart.route) { inclusive = true }
                            }
                        }
                    )
                }
                composable(Screen.Orders.route) {
                    OrdersScreen(
                        onOrderClick = { id -> navController.navigate(Screen.OrderDetail.createRoute(id)) },
                        onLoginClick = { navController.navigate(Screen.Login.route) },
                        onStartShopping = { navigateToTab(Screen.Home.route) }
                    )
                }
                composable(Screen.OrderDetail.route) { entry ->
                    OrderDetailScreen(
                        orderId = entry.arguments?.getString("id")?.toIntOrNull() ?: 0,
                        onBack = { navController.popBackStack() }
                    )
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
                composable(Screen.Products.route) { entry ->
                    val args = entry.arguments
                    ProductsScreen(
                        categoryId = args?.getString("categoryId")?.toIntOrNull()?.takeIf { it > 0 },
                        manufacturerId = args?.getString("manufacturerId")?.toIntOrNull()?.takeIf { it > 0 },
                        featuredOnly = args?.getString("featured") == "true",
                        onBack = { navController.popBackStack() },
                        onProductClick = { slug -> navController.navigate(Screen.ProductDetail.createRoute(slug)) }
                    )
                }
                composable(Screen.ProductDetail.route) { entry ->
                    ProductDetailScreen(
                        slug = entry.arguments?.getString("slug").orEmpty(),
                        onBack = { navController.popBackStack() },
                        onManufacturerClick = { slug ->
                            navController.navigate(Screen.ManufacturerDetail.createRoute(slug))
                        },
                        onViewCart = { navigateToTab(Screen.Cart.route) }
                    )
                }
                composable(Screen.ManufacturerDetail.route) { entry ->
                    ManufacturerDetailScreen(
                        slug = entry.arguments?.getString("slug").orEmpty(),
                        onBack = { navController.popBackStack() },
                        onProductClick = { slug -> navController.navigate(Screen.ProductDetail.createRoute(slug)) }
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
