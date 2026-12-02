# Google Sign-In setup (do this once)

The app sends a Google **ID token** to `POST https://madeinburundi.shop/api/auth/google/`
with the JSON body `{"id_token": "..."}`.

## 1. Google Cloud Console (https://console.cloud.google.com/apis/credentials)
Use the SAME project as the website backend.

1. **OAuth consent screen**: app name "Made in Burundi", support email, add your test Google accounts while in "Testing".
2. **Web client ID** (type "Web application"): the backend already uses one. Copy it.
   It must be the one the backend checks the token against.
3. **Android client ID** (type "Android"):
   - Package name: `bi.vovota.mib`
   - SHA-1 of your debug key: run `./gradlew signingReport` and copy the SHA-1 of the `debug` variant.
   - Add the release SHA-1 later, before publishing.
4. **iOS client ID** (type "iOS"): bundle ID of the iOS app (see `iosApp/Configuration/Config.xcconfig`).

## 2. Put the IDs in the project
- Android + shared: `shared/.../core/config/AppConfig.kt` -> `GOOGLE_WEB_CLIENT_ID` = the **Web** client ID.
  (The Android client ID is NOT written in code. Google matches it by package name + SHA-1.)
- iOS: `iosApp/iosApp/Info.plist`
  - `GIDClientID` = iOS client ID
  - `GIDServerClientID` = Web client ID
  - URL scheme = the iOS client ID reversed: `com.googleusercontent.apps.<number-part-of-ios-client-id>`

## 3. iOS only: add the GoogleSignIn package in Xcode
File > Add Package Dependencies > `https://github.com/google/GoogleSignIn-iOS` > add **GoogleSignIn** to the `iosApp` target.
