package bi.vovota.mib

import bi.vovota.mib.core.di.initKoin

/** Called once from Swift (iOSApp.init) before the UI starts. */
fun startKoinForIos() {
    initKoin()
}
