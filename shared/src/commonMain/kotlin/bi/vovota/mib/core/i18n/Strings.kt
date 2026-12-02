package bi.vovota.mib.core.i18n

enum class AppLanguage(val code: String, val label: String) {
    ENGLISH("en", "English"),
    FRENCH("fr", "Français")
}

object Strings {
    var currentLanguage: AppLanguage = AppLanguage.ENGLISH

    fun get(en: String, fr: String): String {
        return if (currentLanguage == AppLanguage.FRENCH) fr else en
    }

    // App Title
    val appName get() = "Made in Burundi"

    // Navigation Tabs
    val navHome get() = get("Home", "Accueil")
    val navManufacturers get() = get("Manufacturers", "Fabricants")
    val navCart get() = get("Cart", "Panier")
    val navOrders get() = get("Orders", "Commandes")
    val navProfile get() = get("Profile", "Profil")

    // Common Actions
    val retry get() = get("Retry", "Réessayer")
    val search get() = get("Search products, manufacturers...", "Rechercher des produits, fabricants...")
    val continueWithGoogle get() = get("Continue with Google", "Continuer avec Google")
    val logout get() = get("Logout", "Se déconnecter")
    val placeOrder get() = get("Place Order", "Passer la commande")
    val cashOnDelivery get() = get("Cash on Delivery", "Paiement à la livraison")
    val addToCart get() = get("Add to Cart", "Ajouter au panier")
    val quantity get() = get("Quantity", "Quantité")
    val total get() = get("Total", "Total")
    val emptyCart get() = get("Your cart is empty", "Votre panier est vide")
    val startShopping get() = get("Explore Products", "Explorer les produits")
    val loading get() = get("Loading...", "Chargement...")
    val errorOccurred get() = get("Something went wrong", "Une erreur est survenue")

    // Screen Titles
    val homeTitle get() = get("Source from Burundi", "Achetez au Burundi")
    val homeSubtitle get() = get("B2B Industrial Platform for Burundian Products", "Plateforme B2B des produits Burundais")
    val featuredManufacturers get() = get("Featured Manufacturers", "Fabricants en Vedette")
    val featuredProducts get() = get("Featured Products", "Produits en Vedette")
    val categories get() = get("Categories", "Catégories")
}
