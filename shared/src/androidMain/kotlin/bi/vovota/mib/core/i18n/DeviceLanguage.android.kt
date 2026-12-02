package bi.vovota.mib.core.i18n

import java.util.Locale

actual fun getDeviceLanguageCode(): String = Locale.getDefault().language
