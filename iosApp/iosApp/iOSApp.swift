import SwiftUI
import Shared
import GoogleSignIn

@main
struct iOSApp: App {

    init() {
        // 1) Start Koin (dependency injection) once.
        KoinIosKt.startKoinForIos()
        // 2) Give the Kotlin code access to Google Sign-In.
        IosGoogleSignIn.shared.provider = GoogleSignInProvider()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
                .onOpenURL { url in
                    // Google redirects back to the app with this URL.
                    GIDSignIn.sharedInstance.handle(url)
                }
        }
    }
}
