package bi.vovota.mib

import androidx.compose.ui.window.ComposeUIViewController
import bi.vovota.mib.core.di.initKoin

fun MainViewController() = ComposeUIViewController(
    configure = {
        initKoin()
    }
) {
    App()
}
