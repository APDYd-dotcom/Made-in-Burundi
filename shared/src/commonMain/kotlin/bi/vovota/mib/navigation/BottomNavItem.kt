package bi.vovota.mib.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.ui.graphics.vector.ImageVector
import bi.vovota.mib.core.i18n.Strings

sealed class BottomNavItem(
    val route: String,
    val title: () -> String,
    val icon: ImageVector
) {
    object Home : BottomNavItem(Screen.Home.route, { Strings.navHome }, Icons.Default.Home)
    object Manufacturers : BottomNavItem(Screen.Manufacturers.route, { Strings.navManufacturers }, Icons.Default.Storefront)
    object Cart : BottomNavItem(Screen.Cart.route, { Strings.navCart }, Icons.Default.ShoppingCart)
    object Orders : BottomNavItem(Screen.Orders.route, { Strings.navOrders }, Icons.Default.Receipt)
    object Profile : BottomNavItem(Screen.Profile.route, { Strings.navProfile }, Icons.Default.Person)

    companion object {
        val items = listOf(Home, Manufacturers, Cart, Orders, Profile)
    }
}
