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
    object Products : Screen("products/{categoryId}/{manufacturerId}/{featured}") {
        fun createRoute(categoryId: Int = 0, manufacturerId: Int = 0, featured: Boolean = false) =
            "products/$categoryId/$manufacturerId/$featured"
    }
    object OrderDetail : Screen("order/{orderId}") {
        fun createRoute(orderId: Int) = "order/$orderId"
    }
    object Login : Screen("login")
    object Checkout : Screen("checkout")
}
