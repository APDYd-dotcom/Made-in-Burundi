package bi.vovota.mib.core.i18n

import bi.vovota.mib.core.storage.StorageManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LanguageManager(private val storageManager: StorageManager) {

    private val _currentLanguage = MutableStateFlow(determineInitialLanguage())
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    init {
        Strings.currentLanguage = _currentLanguage.value
    }

    fun setLanguage(language: AppLanguage) {
        _currentLanguage.value = language
        Strings.currentLanguage = language
        storageManager.saveLanguage(language.code)
    }

    private fun determineInitialLanguage(): AppLanguage {
        val saved = storageManager.getLanguage()
        if (saved != null) {
            val matched = AppLanguage.entries.find { it.code.equals(saved, ignoreCase = true) }
            if (matched != null) return matched
        }
        val deviceLang = getDeviceLanguageCode()
        return if (deviceLang.startsWith("fr", ignoreCase = true)) {
            AppLanguage.FRENCH
        } else {
            AppLanguage.ENGLISH
        }
    }
}
