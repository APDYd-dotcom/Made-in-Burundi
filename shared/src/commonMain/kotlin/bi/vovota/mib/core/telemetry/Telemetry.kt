package bi.vovota.mib.core.telemetry

/**
 * Crash reporting and analytics, behind one small interface so shared code never depends on Firebase.
 * Android installs a Firebase implementation at start (MibApplication); everywhere else it does nothing.
 *
 * Privacy: send only event names and non-personal values (ids, counts, amounts). Never names, emails or phones.
 */
interface TelemetryReporter {
    fun logEvent(name: String, params: Map<String, Any> = emptyMap())
    fun recordError(throwable: Throwable)
    fun log(message: String)
}

object Telemetry : TelemetryReporter {

    private var reporter: TelemetryReporter = NoOp

    fun install(reporter: TelemetryReporter) {
        this.reporter = reporter
    }

    override fun logEvent(name: String, params: Map<String, Any>) = safely { reporter.logEvent(name, params) }
    override fun recordError(throwable: Throwable) = safely { reporter.recordError(throwable) }
    override fun log(message: String) = safely { reporter.log(message) }

    // Telemetry must never crash the app.
    private inline fun safely(block: () -> Unit) {
        try { block() } catch (_: Throwable) { }
    }

    private object NoOp : TelemetryReporter {
        override fun logEvent(name: String, params: Map<String, Any>) = Unit
        override fun recordError(throwable: Throwable) = Unit
        override fun log(message: String) = Unit
    }
}

/** Event names, following Google Analytics' recommended e-commerce names where one exists. */
object TelemetryEvents {
    const val LOGIN = "login"
    const val ADD_TO_CART = "add_to_cart"
    const val PURCHASE = "purchase"
}
