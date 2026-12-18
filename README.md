# Made in Burundi — Mobile App (Android & iOS)

The mobile app of **Made in Burundi** ([madeinburundi.shop](https://madeinburundi.shop/)): buyers browse products from Burundian manufacturers, fill a cart and order with **cash on delivery**.

One Kotlin Multiplatform codebase; the UI is written once in Compose Multiplatform and runs on Android and iOS.

---

## ✨ Features

| Area | What the app does |
| :--- | :--- |
| **Home** | Brand logo bar, featured products, featured manufacturers, categories |
| **Catalog** | Product list with search and filters (category, manufacturer, featured), product detail with image gallery |
| **Manufacturers** | List and detail page with the manufacturer's products |
| **Cart** | Kept on the phone between visits, quantities respect each product's minimum order, badge on the tab |
| **Checkout** | Cash-on-delivery order to the default delivery address; asks for an address when there is none |
| **Delivery address** | Province → commune → zone → colline/quartier picked from lists (Burundi's 2025 divisions), no free typing |
| **Orders** | Order history and detail with status (pending → delivered) |
| **Profile** | Google photo, name, email; edit name, phone, client type (individual / business with RC and NIF); manage addresses |
| **Sign-in** | Google sign-in; the server returns a token sent as `Authorization: Token …` |
| **Languages** | English and French, switched instantly from Profile and remembered |
| **Look** | Logo splash screen, custom top and bottom bars, light mode only with dark status-bar icons |

---

## 🚀 Tech Stack

- **Kotlin Multiplatform** + **Compose Multiplatform** — shared UI and logic for Android and iOS
- **Material 3** — brand colours and components
- **Koin 4** — dependency injection (`koin-compose`, `koin-compose-viewmodel`)
- **Ktor 3** + **kotlinx.serialization** — REST client with logging, timeouts and token header
- **Navigation Compose** — tabs and screen routes
- **Coil 3** — remote images
- **multiplatform-settings** — token, user, language and cart stored on the device
- **Compose resources** — logo and the bundled location data
- **AndroidX SplashScreen** — logo splash on every Android version
- **Credential Manager / Google ID** — Google sign-in on Android
- **Firebase Crashlytics & Analytics** — crash reports and key events (on when `google-services.json` is present)
- **kotlin.test**, **Ktor MockEngine** and **GitHub Actions** — unit tests and CI

---

## 🎨 Brand

| Use | Colour |
| :--- | :--- |
| Primary (Burundi green) | `#0E7A25` |
| Accent (Burundi red) | `#CE1126` |
| Surface / background | `#FFFFFF` / `#FAFAFA` |
| Text / secondary text | `#202124` / `#5F6368` |
| Borders | `#DADCE0` |

Prices are shown in **BIF** with spaces between thousands (`45 000 BIF`).
The app always uses the light theme, even when the phone is in dark mode.

---

## 📁 Project Structure

```text
├── androidApp/                 Android entry point: MibApplication, MainActivity, splash theme, launcher icons
├── iosApp/                     iOS entry point (SwiftUI) and Xcode project; launch screen in Assets.xcassets
└── shared/src/
    ├── commonMain/kotlin/bi/vovota/mib/
    │   ├── App.kt              Root: theme, navigation host, bottom bar
    │   ├── core/
    │   │   ├── auth/           Google sign-in contract
    │   │   ├── config/         Base URL, price formatting, image URLs
    │   │   ├── di/             Koin modules
    │   │   ├── i18n/           Strings (EN/FR) and LanguageManager
    │   │   ├── network/        HTTP client and JSON helpers
    │   │   ├── storage/        Settings on the device
    │   │   ├── theme/          Colours and MaterialTheme
    │   │   └── ui/             Shared components: MibTopBar, FormField, RemoteImage…
    │   ├── features/           One folder per feature, each with data/ (models, repository) and ui/ (screens, view models)
    │   │   ├── auth/  cart/  home/  manufacturers/  orders/  products/  profile/
    │   └── navigation/         Screen routes, bottom-bar items, MibBottomBar
    ├── commonMain/composeResources/
    │   ├── drawable/           logo_made_in_burundi.png
    │   └── files/              burundi_locations.json (provinces → collines)
    ├── androidMain/            Android-only code: Google sign-in, settings, device language
    └── iosMain/                iOS-only code: MainViewController, settings, device language
```

---

## 🔌 API

Base URL: `https://madeinburundi.shop` — interactive docs at [`/api/docs/`](https://madeinburundi.shop/api/docs/), OpenAPI schema at `/api/schema/`.

| Endpoint | Methods | Auth | Used for |
| :--- | :--- | :--- | :--- |
| `/api/auth/google/` | `POST` | — | Sign in with a Google ID token `{"id_token": "…"}` → `{token, user}` |
| `/api/products/` | `GET` | — | Catalog; filters `search`, `category`, `manufacturer`, `is_featured`, `ordering` |
| `/api/products/{slug}/` | `GET` | — | Product detail |
| `/api/categories/` | `GET` | — | Categories |
| `/api/manufacturers/` · `/{slug}/` | `GET` | — | Manufacturers and detail |
| `/api/profile/` | `GET` `PATCH` | Token | Profile (name, phone, client type, business info) |
| `/api/addresses/` · `/{id}/` | `GET` `POST` `PUT` `PATCH` `DELETE` | Token | Delivery addresses |
| `/api/orders/` · `/{id}/` | `GET` `POST` | Token | Order history, detail and cash-on-delivery orders |

Authenticated calls send `Authorization: Token <token>`.

**Address fields** — required: `recipient_name`, `phone_number`, `province`, `commune` (the app also requires `zone` and `colline`). Optional: `label`, `details`, `is_default`.

**Order body** — `{"address_id": 1, "items": [{"product_id": 7, "quantity": 2}], "customer_notes": "…"}`.

**Order statuses** — `PENDING`, `CONFIRMED`, `PROCESSING`, `READY`, `OUT_FOR_DELIVERY`, `DELIVERED`, `CANCELLED`.

---

## 🗺️ Location Data

The province / commune / zone / colline lists come from a file bundled in the app,
`shared/src/commonMain/composeResources/files/burundi_locations.json`
(5 provinces, 42 communes, 451 zones, 3,044 collines and quartiers), so they work offline.

- **Source:** [Blixy4/burundi-map](https://github.com/Blixy4/burundi-map), licensed
  [CC BY 3.0 IGO](https://creativecommons.org/licenses/by/3.0/igo/). Reduced to a name tree (coordinates and statistics removed).
- The licence requires credit; the address form shows a credit line. Keep it if you change the form.
- To refresh the data, download `burundi-geo.csv` from that repository and rebuild the JSON with the same shape:
  `{"provinces":[{"name","communes":[{"name","zones":[{"name","collines":[…]}]}]}]}`.

---

## 🛠️ Setup & Run

**Requirements:** Android Studio (recent), JDK 21, Android SDK 37; Xcode for iOS.

1. Clone and open the project in Android Studio:
   ```bash
   git clone git@github.com:APDYd-dotcom/Made-in-Burundi.git
   ```
2. Set up Google sign-in once — see **[GOOGLE_SETUP.md](GOOGLE_SETUP.md)** (client IDs, debug SHA-1, iOS URL scheme).
3. Run:
   - **Android:** choose the `androidApp` configuration and press Run, or
     ```bash
     ./gradlew :androidApp:installDebug
     ```
   - **iOS:** open `iosApp/iosApp.xcodeproj` in Xcode and run.

## ✅ Tests, CI & Release

```bash
./gradlew :shared:testAndroidHostTest    # unit tests
./gradlew :androidApp:bundleRelease      # Play bundle (signed when keystore.properties exists)
```

- CI runs the tests and builds an APK on every push to `dev` and `main`, and a signed bundle on tags `v*`.
- Signing, Firebase setup and the Play / App Store checklist: **[RELEASE.md](RELEASE.md)**.

---

## 🧯 Troubleshooting

| Problem | Fix |
| :--- | :--- |
| App crashes at start with `ClassNotFoundException` (e.g. `KoinInitializerKt`) | A broken Gradle build-cache entry left classes out of the APK. Build without the cache: `./gradlew clean :androidApp:assembleDebug --no-build-cache` |
| `Timeout waiting to lock Artifact transforms cache` | Two Gradle builds ran at once (e.g. Android Studio and a terminal). Let one finish, or stop the other, then build again |
| Google sign-in fails | Check the SHA-1 and client IDs in [GOOGLE_SETUP.md](GOOGLE_SETUP.md) |
| Status-bar icons invisible | Fixed: the app forces dark icons on a transparent bar (`MainActivity`, iOS `Info.plist`) |

---

## 🌿 Git Workflow

- Work on **`dev`**; `main` is for releases.
- Commit, then push: `git push origin dev`.
- Get the latest: `git pull origin dev`.
- **Don't amend a commit that is already pushed** (`git commit --amend`, or the *Amend* box in Android Studio). It makes local and GitHub disagree and forces a merge. Make a new commit instead.
