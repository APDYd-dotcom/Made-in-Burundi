package bi.vovota.mib.core.storage

import com.russhwolf.settings.Settings
import com.russhwolf.settings.get
import com.russhwolf.settings.set

class StorageManager(private val settings: Settings = createSettings()) {

    companion object {
        private const val KEY_AUTH_TOKEN = "key_auth_token"
        private const val KEY_USER_EMAIL = "key_user_email"
        private const val KEY_USER_NAME = "key_user_name"
        private const val KEY_CART_JSON = "key_cart_json"
        private const val KEY_LANGUAGE = "key_language"
    }

    fun saveAuthToken(token: String) {
        settings[KEY_AUTH_TOKEN] = token
    }

    fun getAuthToken(): String? {
        return settings.getStringOrNull(KEY_AUTH_TOKEN)
    }

    fun clearAuthToken() {
        settings.remove(KEY_AUTH_TOKEN)
    }

    fun saveUser(name: String, email: String) {
        settings[KEY_USER_NAME] = name
        settings[KEY_USER_EMAIL] = email
    }

    fun getUserName(): String? = settings.getStringOrNull(KEY_USER_NAME)
    fun getUserEmail(): String? = settings.getStringOrNull(KEY_USER_EMAIL)

    fun clearUserData() {
        settings.remove(KEY_AUTH_TOKEN)
        settings.remove(KEY_USER_NAME)
        settings.remove(KEY_USER_EMAIL)
    }

    fun saveCartJson(json: String) {
        settings[KEY_CART_JSON] = json
    }

    fun getCartJson(): String? = settings.getStringOrNull(KEY_CART_JSON)

    fun saveLanguage(languageCode: String) {
        settings[KEY_LANGUAGE] = languageCode
    }

    fun getLanguage(): String? = settings.getStringOrNull(KEY_LANGUAGE)
}
