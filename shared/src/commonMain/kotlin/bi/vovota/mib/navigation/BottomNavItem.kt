package bi.vovota.mib.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.ui.graphics.vector.ImageVector
import bi.vovota.mib.core.i18n.Strings

/** A tab of the bottom bar: filled icon when selected, outlined otherwise. */
sealed class BottomNavItem(
    val route: String,
    val title: () -> String,
    val selectedIcon: ImageVector,
    val icon: ImageVector
) {
    object Home : BottomNavItem(Screen.Home.route, { Strings.navHome }, Icons.Filled.Home, Icons.Outlined.Home)
    object Manufacturers : BottomNavItem(
        Screen.Manufacturers.route, { Strings.navManufacturersShort }, Icons.Filled.Storefront, Icons.Outlined.Storefront
    )
    object Cart : BottomNavItem(Screen.Cart.route, { Strings.navCart }, Icons.Filled.ShoppingCart, Icons.Outlined.ShoppingCart)
    object Orders : BottomNavItem(Screen.Orders.route, { Strings.navOrders }, Icons.AutoMirrored.Filled.ReceiptLong, Icons.AutoMirrored.Outlined.ReceiptLong)
    object Profile : BottomNavItem(Screen.Profile.route, { Strings.navProfile }, Icons.Filled.Person, Icons.Outlined.Person)

    companion object {
        val items = listOf(Home, Manufacturers, Cart, Orders, Profile)
    }
}
