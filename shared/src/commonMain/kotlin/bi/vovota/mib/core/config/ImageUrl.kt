package bi.vovota.mib.core.config

fun String?.toImageUrl(): String? {
    val value = this?.trim()
    if (value.isNullOrEmpty()) return null
    return when {
        value.startsWith("https://") -> value
        value.startsWith("http://") -> "https://" + value.removePrefix("http://")
        value.startsWith("/") -> AppConfig.BASE_URL + value
        else -> AppConfig.BASE_URL + "/" + value
    }
}
