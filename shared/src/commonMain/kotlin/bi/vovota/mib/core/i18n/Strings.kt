package bi.vovota.mib.core.i18n

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class AppLanguage(val code: String, val label: String) {
    ENGLISH("en", "English"),
    FRENCH("fr", "Français")
}

object Strings {
    /** Compose state: every screen that shows a string redraws when the language changes. */
    var currentLanguage: AppLanguage by mutableStateOf(AppLanguage.ENGLISH)

    fun get(en: String, fr: String): String {
        return if (currentLanguage == AppLanguage.FRENCH) fr else en
    }

    // App Title
    val appName get() = "Made in Burundi"

    // Navigation Tabs
    val navHome get() = get("Home", "Accueil")
    val navManufacturers get() = get("Manufacturers", "Fabricants")
    /** Bottom-bar label: short enough for one line. */
    val navManufacturersShort get() = get("Makers", "Fabricants")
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

    // Cart
    val viewCart get() = get("View cart", "Voir le panier")
    val addedToCart get() = get("Added to cart", "Ajouté au panier")
    val checkoutComingSoon get() = get("Checkout is coming next", "La commande arrive bientôt")
    val estimatedTotal get() = get("Estimated total", "Total estimé")
    val removeLabel get() = get("Remove", "Retirer")
    val decreaseQuantity get() = get("Decrease quantity", "Diminuer la quantité")
    val increaseQuantity get() = get("Increase quantity", "Augmenter la quantité")
    val signInToOrder get() = get("Sign in to place your order", "Connectez-vous pour commander")
    val cartHint get() = get("Add products to start your order.", "Ajoutez des produits pour commencer votre commande.")
    val deliveryFeeNote get() = get("Delivery fee is added when you place the order.", "Les frais de livraison sont ajoutés lors de la commande.")
    fun itemsCount(count: Int): String = get(if (count == 1) "1 item" else "$count items", if (count == 1) "1 article" else "$count articles")

    // Orders
    val ordersEmptyTitle get() = get("No orders yet", "Aucune commande pour le moment")
    val ordersEmptyHint get() = get("Your orders will appear here.", "Vos commandes apparaîtront ici.")
    val signInToSeeOrders get() = get("Sign in to see your orders", "Connectez-vous pour voir vos commandes")
    val orderDetails get() = get("Order details", "Détails de la commande")
    val orderSummary get() = get("Summary", "Récapitulatif")
    val subtotalLabel get() = get("Subtotal", "Sous-total")
    val deliveryFeeLabel get() = get("Delivery fee", "Frais de livraison")
    val discountLabel get() = get("Discount", "Réduction")
    val totalLabel get() = get("Total", "Total")
    val paymentLabel get() = get("Payment", "Paiement")
    val paymentStatusLabel get() = get("Payment status", "Statut du paiement")
    val notesLabel get() = get("Notes", "Notes")
    val itemsLabel get() = get("Items", "Articles")
    val orderDetailsTitle get() = get("Order Details", "Détails de la commande")

    // Delivery address
    val deliveryAddress get() = get("Delivery address", "Adresse de livraison")
    val noAddressYet get() = get("No delivery address yet", "Pas encore d'adresse de livraison")
    val addAddress get() = get("Add address", "Ajouter une adresse")
    val changeLabel get() = get("Change", "Modifier")
    val addressLabelField get() = get("Label (e.g. Shop, Home)", "Libellé (ex. Boutique, Maison)")
    val recipientName get() = get("Recipient name", "Nom du destinataire")
    val phoneNumber get() = get("Phone number", "Numéro de téléphone")
    val province get() = get("Province", "Province")
    val commune get() = get("Commune", "Commune")
    val zone get() = get("Zone", "Zone")
    val colline get() = get("Colline / Quarter", "Colline / Quartier")
    val addressDetails get() = get("Directions (landmark, street...)", "Indications (repère, rue...)")
    val requiredFieldsHint get() = get("Fields marked * are required", "Les champs marqués * sont obligatoires")
    val defaultAddress get() = get("Default address", "Adresse par défaut")
    val myAddresses get() = get("My addresses", "Mes adresses")
    val editLabel get() = get("Edit", "Modifier")
    val emailLabel get() = get("Email", "E-mail")
    val typeToSearch get() = get("Type to search", "Tapez pour chercher")
    val noMatch get() = get("No match", "Aucun résultat")
    val locationsCredit get() = get(
        "Place names: burundi-map by Blixy4, CC BY 3.0 IGO",
        "Noms des lieux : burundi-map par Blixy4, CC BY 3.0 IGO"
    )
    val requiredField get() = get("Required", "Obligatoire")
    val save get() = get("Save", "Enregistrer")
    val saveAndOrder get() = get("Save and order", "Enregistrer et commander")
    val cancel get() = get("Cancel", "Annuler")

    // Profile
    val editProfile get() = get("Edit profile", "Modifier le profil")
    val personalInfo get() = get("Personal information", "Informations personnelles")
    val firstName get() = get("First name", "Prénom")
    val lastName get() = get("Last name", "Nom")
    val clientTypeLabel get() = get("I buy as", "J'achète en tant que")
    val clientIndividual get() = get("Individual", "Particulier")
    val clientBusiness get() = get("Business", "Entreprise")
    val businessInfo get() = get("Business information", "Informations de l'entreprise")
    val businessName get() = get("Business name", "Nom de l'entreprise")
    val businessRegistration get() = get("Registration number (RC)", "Numéro du registre de commerce (RC)")
    val taxNumber get() = get("Tax number (NIF)", "Numéro d'identification fiscale (NIF)")
    val profileSaved get() = get("Profile saved", "Profil enregistré")
    val accountSection get() = get("Account", "Compte")
    val preferencesSection get() = get("Preferences", "Préférences")
    val languageLabel get() = get("Language", "Langue")
    val notSet get() = get("Not set", "Non renseigné")
    val logoutConfirmTitle get() = get("Log out?", "Se déconnecter ?")
    val logoutConfirmText get() = get(
        "You will need to sign in again to place orders.",
        "Vous devrez vous reconnecter pour passer des commandes."
    )
    val profileLoadFailed get() = get("Could not load your profile", "Impossible de charger votre profil")

    fun orderStatus(status: String?): String = when (status?.uppercase()) {
        "PENDING" -> get("Pending", "En attente")
        "CONFIRMED" -> get("Confirmed", "Confirmée")
        "PROCESSING" -> get("Processing", "En préparation")
        "READY" -> get("Ready", "Prête")
        "OUT_FOR_DELIVERY" -> get("Out for delivery", "En cours de livraison")
        "SHIPPED" -> get("Shipped", "Expédiée")
        "DELIVERED" -> get("Delivered", "Livrée")
        "COMPLETED" -> get("Completed", "Terminée")
        "CANCELLED", "CANCELED" -> get("Cancelled", "Annulée")
        null, "" -> "-"
        else -> status.lowercase().replaceFirstChar { it.uppercase() }
    }
    fun paymentMethodLabel(method: String?): String = when (method?.uppercase()) {
        "COD", "CASH", "CASH_ON_DELIVERY" -> cashOnDelivery
        null, "" -> "-"
        else -> method.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }
    }
}
