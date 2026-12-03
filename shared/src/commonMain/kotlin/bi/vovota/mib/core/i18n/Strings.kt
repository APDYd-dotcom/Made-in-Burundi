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

    // Login
    val loginTitle get() = get("Welcome back", "Bienvenue")
    val loginSubtitle get() = get(
        "Sign in to order from Burundian manufacturers and follow your orders.",
        "Connectez-vous pour commander auprès des fabricants burundais et suivre vos commandes."
    )
    val browseWithoutAccount get() = get("Browse without signing in", "Parcourir sans se connecter")
    val loginGoogleFailed get() = get(
        "Google sign-in failed. Please try again.",
        "La connexion Google a échoué. Veuillez réessayer."
    )
    val loginNetworkError get() = get(
        "No connection. Check your internet and try again.",
        "Pas de connexion. Vérifiez votre internet et réessayez."
    )
    val loginServerRefused get() = get(
        "The server could not sign you in. Please try again later.",
        "Le serveur n'a pas pu vous connecter. Veuillez réessayer plus tard."
    )
    val signedInAs get() = get("Signed in as", "Connecté en tant que")

    // Catalog
    val productsTitle get() = get("Products", "Produits")
    val latestProducts get() = get("Latest Products", "Nouveaux Produits")
    val seeAll get() = get("See all", "Voir tout")
    val allCategories get() = get("All", "Tout")
    val featuredBadge get() = get("Featured", "Vedette")
    val priceOnRequest get() = get("Price on request", "Prix sur demande")
    val noProductsFound get() = get("No products found", "Aucun produit trouvé")
    val noProductsHint get() = get("Try another search or category.", "Essayez une autre recherche ou catégorie.")
    val searchProducts get() = get("Search products", "Rechercher des produits")
    val backDescription get() = get("Back", "Retour")
    val clearSearch get() = get("Clear", "Effacer")
    val sku get() = get("SKU", "Réf.")
    val categoryLabel get() = get("Category", "Catégorie")
    val descriptionLabel get() = get("Description", "Description")
    val manufacturerLabel get() = get("Manufacturer", "Fabricant")
    val noDescription get() = get("No description available.", "Aucune description disponible.")
    val cartComingSoon get() = get("Cart is coming soon", "Le panier arrive bientôt")
    fun minimumOrder(quantity: Long, unit: String?): String {
        val suffix = unit?.takeIf { it.isNotBlank() }?.let { " $it" } ?: ""
        return get("Minimum order: $quantity$suffix", "Commande minimum : $quantity$suffix")
    }

    // Manufacturers
    val manufacturersSubtitle get() = get("Discover Burundian manufacturing companies", "Découvrez les entreprises manufacturières burundaises")
    val noManufacturers get() = get("No manufacturers available", "Aucun fabricant disponible")
    val verifiedLabel get() = get("Verified", "Vérifié")
    val certificationsLabel get() = get("Certifications", "Certifications")
    val contactLabel get() = get("Contact", "Contact")
    val aboutLabel get() = get("About", "À propos")
    val noProductsForManufacturer get() = get("This manufacturer has no products yet.", "Ce fabricant n'a pas encore de produits.")

    // Errors
    val errorNetwork get() = get("No connection. Check your internet and try again.", "Pas de connexion. Vérifiez votre internet et réessayez.")
    val errorServer get() = get("The server had a problem. Please try again later.", "Le serveur a rencontré un problème. Veuillez réessayer plus tard.")
}
