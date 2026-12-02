package bi.vovota.mib.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Manufacturers : Screen("manufacturers")
    object Cart : Screen("cart")
    object Orders : Screen("orders")
    object Profile : Screen("profile")
    object ProductDetail : Screen("product/{slug}") {
        fun createRoute(slug: String) = "product/$slug"
    }
    object ManufacturerDetail : Screen("manufacturer/{slug}") {
        fun createRoute(slug: String) = "manufacturer/$slug"
    }
    object Login : Screen("login")
    object Checkout : Screen("checkout")
}
