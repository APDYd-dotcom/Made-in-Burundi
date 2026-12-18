package bi.vovota.mib

import android.content.Context
import android.os.Bundle
import bi.vovota.mib.core.telemetry.TelemetryReporter
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics

/** Sends shared-code telemetry to Firebase Analytics and Crashlytics. */
class FirebaseTelemetry(context: Context) : TelemetryReporter {

    private val analytics = FirebaseAnalytics.getInstance(context)
    private val crashlytics = FirebaseCrashlytics.getInstance().apply {
        // Debug builds don't send crash reports, so test crashes don't mix with real ones.
        isCrashlyticsCollectionEnabled = !BuildConfig.DEBUG
    }

    init {
        analytics.setAnalyticsCollectionEnabled(!BuildConfig.DEBUG)
    }

    override fun logEvent(name: String, params: Map<String, Any>) {
        val bundle = Bundle()
        params.forEach { (key, value) ->
            when (value) {
                is Int -> bundle.putLong(key, value.toLong())
                is Long -> bundle.putLong(key, value)
                is Double -> bundle.putDouble(key, value)
                is Float -> bundle.putDouble(key, value.toDouble())
                is Boolean -> bundle.putLong(key, if (value) 1 else 0)
                else -> bundle.putString(key, value.toString())
            }
        }
        analytics.logEvent(name, bundle)
    }

    override fun recordError(throwable: Throwable) = crashlytics.recordException(throwable)

    override fun log(message: String) = crashlytics.log(message)

    companion object {
        /** Null when Firebase isn't configured (no google-services.json). */
        fun createOrNull(context: Context): FirebaseTelemetry? {
            if (!BuildConfig.FIREBASE_ENABLED) return null
            if (FirebaseApp.getApps(context).isEmpty() && FirebaseApp.initializeApp(context) == null) return null
            return FirebaseTelemetry(context)
        }
    }
}
