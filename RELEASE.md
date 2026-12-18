# Releasing the Made in Burundi app

Everything needed to go from code to Google Play and the App Store: tests, CI, signing, Firebase and the store listing.

---

## 1. Tests

Unit tests live in `shared/src/commonTest/` and run on the computer (no phone needed):

```bash
./gradlew :shared:testAndroidHostTest
```

Report: `shared/build/reports/tests/testAndroidHostTest/index.html`.

| Test file | What it checks |
| :--- | :--- |
| `core/config/PriceFormatTest` | BIF prices: `45 000 BIF`, decimals, empty and invalid values |
| `core/network/ApiHelpersTest` | Reading plain and paginated lists, server errors keep their status, offline errors |
| `features/cart/CartRepositoryTest` | Minimum order quantity, adding twice, totals, remove/clear, cart saved and restored |
| `features/orders/AddressRepositoryTest` | Default address choice, exact JSON fields sent to `/api/addresses/`, PUT for updates, required fields |

Add a test for every bug you fix, so it can't come back.

---

## 2. CI (GitHub Actions)

`.github/workflows/ci.yml` runs on every push and pull request to `dev` and `main`:

1. Runs the unit tests.
2. Builds the debug APK, downloadable from the run page (*Artifacts → mib-debug-apk*) for 14 days.

When you push a version tag, it also builds the **signed release** (see section 3):

```bash
git tag v1.0.0
git push origin v1.0.0
```

Results: GitHub → repository → **Actions** tab.

---

## 3. Signing release builds

Google Play needs every release signed with **your upload key**. Create it **once** and keep it safe: if you lose it, you must ask Google to reset it.

### Create the key (on your computer)

```bash
keytool -genkeypair -v -keystore ~/mib-release.jks -alias mib -keyalg RSA -keysize 2048 -validity 10000
```

It asks for passwords and your name / organisation. Store the `.jks` file and passwords in a password manager and a backup. **Never commit them** (`.gitignore` already blocks `*.jks` and `keystore.properties`).

### Build signed on your computer

Create `keystore.properties` in the project root:

```properties
storeFile=/home/you/mib-release.jks
storePassword=…
keyAlias=mib
keyPassword=…
```

Then:

```bash
./gradlew :androidApp:bundleRelease
```

The bundle for Play is `androidApp/build/outputs/bundle/release/androidApp-release.aab`.
Without `keystore.properties`, release builds still work but are **unsigned** (Play refuses them).

### Signing in GitHub Actions

GitHub → repository → **Settings → Secrets and variables → Actions → New repository secret**:

| Secret | Value |
| :--- | :--- |
| `MIB_KEYSTORE_BASE64` | output of `base64 -w0 ~/mib-release.jks` |
| `MIB_KEYSTORE_PASSWORD` | keystore password |
| `MIB_KEY_ALIAS` | `mib` |
| `MIB_KEY_PASSWORD` | key password |

### Before each release

- Increase `versionCode` (by 1) and `versionName` in `androidApp/build.gradle.kts`. Play refuses a `versionCode` it has seen.
- Run the tests, install the release build on a phone and try: sign in, add to cart, order, address, language switch.

---

## 4. Firebase: Crashlytics & Analytics

The code is ready. It switches on automatically once the config file is present; until then, Firebase is off and the app works normally.

### Set up (once)

1. [console.firebase.google.com](https://console.firebase.google.com) → **Add project**. Use the **same Google Cloud project** as Google sign-in if possible.
2. **Add app → Android**, package name `bi.vovota.mib`, add the debug and release SHA-1 (`./gradlew signingReport`).
3. Download **`google-services.json`** and put it in **`androidApp/`**.
4. In the console, open **Crashlytics** and **Analytics** and enable them.
5. Build and run a **release** build once: Crashlytics shows the app after the first launch.

`google-services.json` is not a secret (it identifies the app, it doesn't give access), so committing it is normal and lets CI use it. If you prefer not to, put its content in a GitHub secret named `GOOGLE_SERVICES_JSON`; CI writes the file from it.

### What is sent

- **Crashes**, from release builds only (debug builds send nothing, so testing doesn't pollute reports).
- A short log line when an API call fails, attached to crash reports to help debugging.
- **Events** (release builds only): `login` (method), `add_to_cart` (product id), `purchase` (order id, total in BIF, number of items).
- No names, emails, phone numbers or addresses. Keep it that way: the rule is written in `core/telemetry/Telemetry.kt`.

Add an event anywhere in shared code:

```kotlin
Telemetry.logEvent("view_manufacturer", mapOf("manufacturer_id" to id.toString()))
```

Because the app collects analytics, the Play **Data safety** form and the privacy policy must say so (section 5).

### iOS

Shared code already calls `Telemetry`; on iOS it does nothing for now. To enable it: add `GoogleService-Info.plist` to `iosApp/`, add the Firebase iOS SDK (Crashlytics, Analytics) with Swift Package Manager in Xcode, call `FirebaseApp.configure()` in `iOSApp.swift`, and install a Swift `TelemetryReporter` through `Telemetry.install(…)`.

---

## 5. Store listing

### Google Play (Play Console, one-time fee of 25 USD)

| Item | Ready? | Notes |
| :--- | :--- | :--- |
| App name | ✅ | Made in Burundi |
| Short description (≤ 80 chars) | ✅ draft below | |
| Full description (≤ 4000 chars) | ✅ draft below | |
| App icon 512×512 PNG | ✅ | `androidApp/src/main/ic_launcher-playstore.png` |
| Feature graphic 1024×500 | ✅ | `store/feature-graphic-en.png` and `store/feature-graphic-fr.png` (upload the French one under the French listing). Regenerate with `store/FeatureGraphic.java` |
| Phone screenshots (2–8) | ❌ | Home, product, cart, orders, profile |
| Privacy policy URL | ⚠️ | `https://madeinburundi.shop/privacy/` exists, but still shows the website template's placeholder text. Draft ready in `legal/privacy-policy.md` (EN/FR): fill in the brackets, have it reviewed, publish it there. Play reviews the page content |
| Terms & conditions | ⚠️ | `https://madeinburundi.shop/terms/` exists, but also still shows placeholder text. Draft ready in `legal/terms.md` (EN/FR). Not required by Play, but needed for cash-on-delivery orders |
| Data safety form | ❌ | Collected: email, name, phone, address (account and orders); crash logs and app interactions (Firebase). Encrypted in transit; users can ask for deletion |
| Content rating questionnaire | ❌ | Shopping app, no user content |
| Category | ✅ | Shopping |
| Target countries | ✅ | Burundi (add others later) |
| Account deletion link | ⚠️ | Play requires one. The API has no delete endpoint, so the privacy draft offers deletion by email; use `https://madeinburundi.shop/privacy/` as the link, or add a delete button later |

First upload goes to **Internal testing** (testers by email), then **Closed testing**, then **Production**. New personal developer accounts must run a closed test with at least 12 testers for 14 days before production.

#### Short description

> EN: Buy products made in Burundi, straight from local manufacturers. Pay on delivery.
>
> FR : Achetez des produits fabriqués au Burundi, auprès des fabricants locaux. Payez à la livraison.

#### Full description (English)

> **Made in Burundi** brings you products made by Burundian manufacturers, in one app.
>
> • Browse the catalogue by category or manufacturer, with photos, prices in BIF and minimum order quantities.
> • Discover the manufacturers behind the products.
> • Fill your cart and order in a few taps.
> • Pay cash on delivery — no card needed.
> • Pick your delivery address easily: province, commune, zone and colline from lists.
> • Follow your orders from confirmation to delivery.
> • For individuals and businesses (company name, RC and NIF).
> • In English and French.
>
> Support local industry: buy Made in Burundi.

#### Description complète (français)

> **Made in Burundi** réunit les produits des fabricants burundais dans une seule application.
>
> • Parcourez le catalogue par catégorie ou par fabricant, avec photos, prix en BIF et quantités minimales.
> • Découvrez les fabricants derrière les produits.
> • Remplissez votre panier et commandez en quelques gestes.
> • Payez à la livraison, sans carte.
> • Choisissez facilement votre adresse : province, commune, zone et colline dans des listes.
> • Suivez vos commandes, de la confirmation à la livraison.
> • Pour les particuliers et les entreprises (raison sociale, RC et NIF).
> • En français et en anglais.
>
> Soutenez l'industrie locale : achetez Made in Burundi.

### Apple App Store (Apple Developer Program, 99 USD per year)

Needs a Mac with Xcode. Same texts and screenshots (iPhone 6.7" and 6.5" sizes), privacy policy, **App Privacy** answers matching the Play data safety form, and an archive uploaded from Xcode (*Product → Archive*) to App Store Connect, then TestFlight, then review.

---

## 6. Later improvements

- Turn on code shrinking (`isMinifyEnabled = true`) with R8 rules for Ktor and kotlinx.serialization, then test the release build fully.
- UI tests for the main flow (sign in → cart → order).
- iOS build in CI (needs a macOS runner).
- Automatic upload to Play internal testing from CI.
