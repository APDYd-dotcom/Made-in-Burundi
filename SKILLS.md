# Skills & Technologies — Made in Burundi Mobile App

The skills put into practice to build the **Made in Burundi** app: one Kotlin codebase that runs as a native Android and iOS app,
connected to a live REST API for a B2B marketplace with cash-on-delivery orders.

Each skill links to where it is used in the code, so it can be checked.

---

## At a glance

| Area | Skills |
| :--- | :--- |
| **Languages** | Kotlin, Swift (iOS entry point), Gradle Kotlin DSL, XML (Android resources), JSON |
| **Cross-platform** | Kotlin Multiplatform, Compose Multiplatform, `expect`/`actual` platform code |
| **UI** | Jetpack Compose, Material 3, custom components, animation, theming, splash screens |
| **Architecture** | MVVM, repository pattern, feature-based modules, unidirectional state, dependency injection |
| **Networking** | Ktor client, REST/OpenAPI integration, token authentication, error handling |
| **Data** | kotlinx.serialization, local persistence, bundled offline datasets |
| **Auth** | Google Sign-In (Credential Manager on Android), server token exchange |
| **Quality & release** | Unit tests, Ktor MockEngine, GitHub Actions CI, release signing, Firebase Crashlytics & Analytics |
| **Tooling** | Android Studio, Gradle version catalogs, Xcode, adb, logcat, Git & GitHub |

---

## 1. Kotlin Multiplatform & Compose Multiplatform

- Sharing **all UI and business logic** between Android and iOS in `shared/src/commonMain`, with small platform layers in `androidMain` / `iosMain`.
- **`expect` / `actual`** declarations for platform features: Google sign-in, settings storage, device language
  (`core/auth/`, `core/storage/`, `core/i18n/DeviceLanguage*`).
- **Compose resources** shared by both platforms: the logo image and a bundled JSON dataset (`composeResources/`).
- Hosting Compose inside a native shell: `MainActivity` on Android, `ComposeUIViewController` + SwiftUI on iOS.

## 2. UI Development with Compose & Material 3

- **Declarative UI** for every screen: home, catalog, product detail, manufacturers, cart, checkout, orders, profile.
- **Design system**: brand colour palette and `MaterialTheme` (`core/theme/`), consistent spacing, shapes and typography.
- **Reusable components**: `MibTopBar` (main-tab and detail variants), `MibBottomBar`, `FormField`, `LocationPicker`, `RemoteImage`, shimmer loading placeholders.
- **Custom navigation bar** with animated colours and pill indicator (`animateColorAsState`, `animateDpAsState`), filled/outlined icon states and a cart badge.
- **Forms and validation**: cascading drop-downs (province → commune → zone → colline), searchable menus, inline "Required" errors, keyboard types and capitalisation.
- **Dialogs and feedback**: confirmation dialogs (log out), snackbars for errors and success, loading / empty / error states on every screen.
- **Professional settings-style layouts**: grouped rows with icon tiles, segmented buttons, gradient header card with avatar.
- **Edge-to-edge display**: transparent system bars with forced dark icons; light theme kept even when the phone is in dark mode.
- **Splash screens**: AndroidX SplashScreen API (logo sized to the 192 dp safe circle) and an iOS launch screen from the asset catalog.

## 3. Architecture & Clean Code

- **MVVM**: each screen has a `ViewModel` exposing an immutable `StateFlow<UiState>`; the screen only renders state and sends events.
- **Repository pattern**: one repository per domain (`ProductRepository`, `OrderRepository`, `AddressRepository`, `ProfileRepository`, `LocationRepository`…) hides HTTP and storage from the UI.
- **Feature-based structure**: `features/<feature>/data` and `features/<feature>/ui`, with shared code in `core/`.
- **Dependency injection with Koin**: modules per area (`core/di/AppModule.kt`), `koinViewModel()` and `koinInject()` in Compose, eager singletons where start-up order matters.
- **One-shot events** with `Channel` → `Flow` (order created, error messages) kept separate from screen state.
- **Coroutines**: `viewModelScope`, `async`/`await` for parallel requests (profile and addresses load together), `Mutex` for thread-safe lazy loading, cancellation handled correctly.

## 4. Networking & API Integration

- **Ktor 3 HTTP client** configured once (`core/network/HttpClientFactory.kt`): base URL, JSON content negotiation, timeouts, logging, `Authorization: Token …` header.
- **Reading an OpenAPI 3 specification** and matching the app's models exactly to the server schema (field names, required fields, read-only vs write-only fields).
- **Generic helpers** for GET and JSON bodies (`getJson`, `sendJson`) and for paginated or plain list responses.
- **Error handling**: HTTP errors carry the server's message, network vs server errors are told apart, friendly messages are shown to the user (`NetworkResult`, `apiCall`).
- Endpoints used: Google auth, products (search and filters), categories, manufacturers, profile (`GET`/`PATCH`), addresses (`GET`/`POST`/`PUT`), orders (`GET`/`POST`).

## 5. Data, Serialization & Persistence

- **kotlinx.serialization** models with `@SerialName` mapping between Kotlin and the API's snake_case JSON; tolerant decoding (`ignoreUnknownKeys`, `coerceInputValues`).
- **On-device storage** with multiplatform-settings: auth token, user name and email, language and the cart (saved as JSON).
- **Offline dataset**: Burundi's 2025 administrative divisions (5 provinces, 42 communes, 451 zones, 3,044 collines) converted from CSV to a compact JSON tree and bundled in the app.
- **Open-data licensing**: using a CC BY 3.0 IGO dataset correctly, with credit in the app and the documentation.

## 6. Authentication

- **Google Sign-In** on Android through Credential Manager and Google ID tokens; iOS through the Google Sign-In SDK.
- **Token exchange**: Google ID token sent to the backend, server token stored and attached to every authenticated request.
- **Session state** shared by all screens (`AuthRepository.isLoggedIn` as a `StateFlow`): screens react to sign-in and sign-out instantly.

## 7. Internationalisation

- **English and French** for every label (`core/i18n/Strings.kt`).
- Language held in **Compose state**, so the whole UI switches instantly, and saved so the app reopens in the chosen language.
- Initial language taken from the device settings on each platform.

## 8. E-commerce Domain

- **Cart** with per-product minimum order quantities, totals and a live badge.
- **Checkout** with cash on delivery, default delivery address, and an address form shown at the right moment when none exists.
- **Order tracking** with statuses from pending to delivered, shown as coloured chips.
- **B2B profiles**: individual or business buyers, with business name, trade register number (RC) and tax number (NIF).
- **Local formatting**: prices in Burundian francs (`45 000 BIF`).

## 9. Build, Debugging & Tooling

- **Gradle** with a version catalog (`gradle/libs.versions.toml`), Kotlin DSL build scripts and multiplatform targets.
- **Android**: resources, themes, manifest, launcher icons, splash theme, APK builds and installs with `adb`.
- **iOS**: Xcode project settings, `Info.plist`, asset catalogs (image sets, colour sets).
- **Debugging on real devices**: reading `logcat` and crash buffers, inspecting HTTP traffic in logs, screenshots with `adb`.
- **Diagnosing build problems**: a corrupt Gradle build cache that dropped classes from the APK (found by inspecting the APK's dex files), and Gradle cache-lock conflicts between Android Studio and the terminal.
- **Image processing**: trimming and resizing the logo for each screen density and platform.

## 10. Version Control & Collaboration

- **Git** with a `dev` branch for work and `main` for releases, pushed to **GitHub**.
- Clear, descriptive commit messages.
- **Resolving divergence and merge conflicts** safely (choosing the right version of a conflicted file, avoiding force pushes).
- Project documentation: `README.md` (features, API, setup, troubleshooting) and `GOOGLE_SETUP.md`.

---

## Tech stack versions

| Library | Version |
| :--- | :--- |
| Kotlin | 2.1.0 |
| Compose Multiplatform | 1.12.2 |
| Material 3 | 1.12.0-alpha03 |
| Ktor | 3.1.0 |
| Koin | 4.0.0 |
| kotlinx.serialization | 1.8.0 |
| kotlinx.coroutines | 1.10.1 |
| Navigation Compose | 2.8.0-alpha10 |
| Coil | 3.1.0 |
| multiplatform-settings | 1.3.0 |
| AndroidX SplashScreen | 1.2.0 |
| Android SDK | min 24 · target 37 |

---

## 11. Testing, CI/CD & Release

- **Unit tests** in `shared/src/commonTest` with `kotlin.test` and `kotlinx-coroutines-test`: price formatting, API helpers, cart rules, address repository.
- **HTTP mocking** with Ktor `MockEngine` to check the exact JSON sent to the API. These tests found two real bugs: default values such as `is_default` and cleared business fields were never sent.
- **In-memory storage** (`MapSettings`) to test persistence without a device.
- **GitHub Actions CI** (`.github/workflows/ci.yml`): tests and a debug APK on every push; a signed release bundle (AAB) on version tags, using encrypted secrets.
- **Release signing** read from a git-ignored `keystore.properties` or CI environment variables.
- **Firebase Crashlytics & Analytics** behind a platform-neutral `Telemetry` interface. It is switched on only when the config file is present, sends nothing from debug builds, and never sends personal data.
- **Store preparation**: Play listing texts (EN/FR), data safety and release checklist (`RELEASE.md`).

---

## Next steps

- UI tests for the main flow (sign in → cart → order).
- Code shrinking (R8) for smaller release builds.
- iOS build in CI and Firebase on iOS.
