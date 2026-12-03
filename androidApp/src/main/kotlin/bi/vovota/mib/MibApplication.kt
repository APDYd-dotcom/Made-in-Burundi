package bi.vovota.mib

import android.app.Application
import bi.vovota.mib.core.di.initKoin
import org.koin.android.ext.koin.androidContext

class MibApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@MibApplication)
        }
    }
}
