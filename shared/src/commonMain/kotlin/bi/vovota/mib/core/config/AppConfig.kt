package bi.vovota.mib.core.config

object AppConfig {
    const val BASE_URL = "https://madeinburundi.shop"

    // Google OAuth Web Client ID (configured in Google Cloud Console)
    const val GOOGLE_WEB_CLIENT_ID = "481776591848-14nqlbbmd71jq7741io7re2tanffjiom.apps.googleusercontent.com"

    fun formatPriceBif(amount: String?): String {
        if (amount == null || amount.trim().isEmpty()) return "0 BIF"
        val numeric = amount.toDoubleOrNull() ?: return "$amount BIF"
        return formatPriceBif(numeric)
    }

    fun formatPriceBif(amount: Double): String {
        val longVal = amount.toLong()
        val formatted = longVal.toString().reversed().chunked(3).joinToString(" ").reversed()
        return "$formatted BIF"
    }
}
