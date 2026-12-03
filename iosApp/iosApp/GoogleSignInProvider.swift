import UIKit
import Shared
import GoogleSignIn

/// Connects the Kotlin app to the Google Sign-In SDK on iOS.
/// Client IDs are read by the SDK from Info.plist (GIDClientID, GIDServerClientID).
final class GoogleSignInProvider: IosGoogleSignInProvider {

    func signIn(onResult: @escaping (String?, String?) -> Void) {
        guard let rootViewController = Self.topViewController() else {
            onResult(nil, "No view controller to present Google sign-in")
            return
        }

        GIDSignIn.sharedInstance.signIn(withPresenting: rootViewController) { result, error in
            if let error = error as NSError? {
                // -5 = user cancelled
                if error.code == GIDSignInError.canceled.rawValue {
                    onResult(nil, "cancelled")
                } else {
                    onResult(nil, error.localizedDescription)
                }
                return
            }
            guard let idToken = result?.user.idToken?.tokenString else {
                onResult(nil, "Google did not return an ID token")
                return
            }
            onResult(idToken, nil)
        }
    }

    private static func topViewController() -> UIViewController? {
        let scene = UIApplication.shared.connectedScenes
            .compactMap { $0 as? UIWindowScene }
            .first { $0.activationState == .foregroundActive }
        var top = scene?.windows.first(where: { $0.isKeyWindow })?.rootViewController
        while let presented = top?.presentedViewController {
            top = presented
        }
        return top
    }
}
