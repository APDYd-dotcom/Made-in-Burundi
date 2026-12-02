package bi.vovota.mib.core.i18n

import platform.Foundation.NSLocale
import platform.Foundation.currentLocale
import platform.Foundation.languageCode

actual fun getDeviceLanguageCode(): String = NSLocale.currentLocale.languageCode
