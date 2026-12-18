package bi.vovota.mib

import android.app.Application
import bi.vovota.mib.core.di.initKoin
import bi.vovota.mib.core.telemetry.Telemetry
import org.koin.android.ext.koin.androidContext

class MibApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseTelemetry.createOrNull(this)?.let(Telemetry::install)
        initKoin {
            androidContext(this@MibApplication)
        }
    }
}
