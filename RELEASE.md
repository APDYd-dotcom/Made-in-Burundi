# Releasing the Made in Burundi app

Everything needed to go from code to Google Play and the App Store: launch checklist, tests, CI, signing, Firebase, legal pages and the store listing.

*Last updated: 18 December 2026.*

---

## 0. Launch checklist

Work through it top to bottom. ✅ done · ⚠️ started, needs you · ❌ not started.

### In the code (done)

| Item | Status | Where |
| :--- | :--- | :--- |
| Unit tests (24) | ✅ | `shared/src/commonTest/` — section 1 |
| CI on every push, signed bundle on tags | ✅ | `.github/workflows/ci.yml` — section 2. First run passed on 18 Dec 2026 (tests + debug APK in about 4 minutes) |
| Release signing setup | ✅ | `androidApp/build.gradle.kts` — section 3 |
| Crashlytics & Analytics code | ✅ | `core/telemetry/`, `FirebaseTelemetry.kt` — section 4 |
| Feature graphic (EN/FR) | ✅ | `store/` — section 6 |
| Store texts (EN/FR) | ✅ | Section 6 |

### Needs you, in this order

| # | Item | Status | How |
| :--- | :--- | :--- | :--- |
| 1 | Create the upload key | ❌ | Section 3 — one `keytool` command, keep the file and passwords safe |
| 2 | Create the Firebase project, add `google-services.json` | ❌ | Section 4 |
| 3 | Fill in and publish the Privacy Policy | ⚠️ | Draft in `legal/privacy-policy.md` — section 5. **Play rejects the app without it** |
| 4 | Fill in and publish the Terms | ⚠️ | Draft in `legal/terms.md` — section 5 |
| 5 | Fill in the website Contact page | ❌ | `https://madeinburundi.shop/contact/` still shows placeholder text; both legal pages point to it |
| 6 | Create the Play Console account (25 USD, once) | ❌ | [play.google.com/console](https://play.google.com/console) |
| 7 | Take phone screenshots | ❌ | Section 6 |
| 8 | Data safety form, content rating, account deletion URL | ❌ | Section 6 — answers prepared |
| 9 | Build the signed bundle, upload to **Internal testing** | ❌ | Section 3, then section 7 |
| 10 | Closed test, then Production | ❌ | Section 7 |

---

## 1. Tests

Unit tests live in `shared/src/commonTest/` and run on the computer (no phone needed):

```bash
./gradlew :shared:testAndroidHostTest
```

Report: `shared/build/reports/tests/testAndroidHostTest/index.html`.

| Test file | Tests | What it checks |
| :--- | :---: | :--- |
| `core/config/PriceFormatTest` | 3 | BIF prices: `45 000 BIF`, decimals, empty and invalid values |
| `core/network/ApiHelpersTest` | 7 | Plain and paginated lists, server errors keep their status, offline errors, request bodies include default values and leave out nulls |
| `features/cart/CartRepositoryTest` | 7 | Minimum order quantity, adding twice, totals, remove/clear, cart saved and restored, corrupt saved cart |
| `features/orders/AddressRepositoryTest` | 7 | Default address choice, exact JSON sent to `/api/addresses/`, PUT for updates, server errors, required fields, address summary |

**The tests have already found a real bug:** fields still at their default value (`is_default = true`, a business name cleared to `""`) were never sent to the API. Fixed in `AppJson` (`encodeDefaults = true`, `explicitNulls = false`). Don't change those two settings.

Add a test for every bug you fix, so it can't come back. Mock HTTP with Ktor `MockEngine`, and storage with `StorageManager(MapSettings())`.

---

## 2. CI (GitHub Actions)

`.github/workflows/ci.yml` runs on every push and pull request to `dev` and `main`:

1. Runs the unit tests (reports uploaded if they fail).
2. Builds the debug APK, downloadable from the run page (*Artifacts → mib-debug-apk*) for 14 days.

When you push a version tag, it also builds the **signed release** bundle and APK (needs the secrets in section 3):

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

It asks for passwords and your name / organisation. Store the `.jks` file and passwords in a password manager and a backup. **Never commit them** (`.gitignore` already blocks `*.jks`, `*.keystore` and `keystore.properties`).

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
Without `keystore.properties`, release builds still work but are **unsigned** (`androidApp-release-unsigned.apk`), and Play refuses them.

On first upload, accept **Play App Signing**: Google keeps the final app-signing key, and yours is only the upload key.

### Signing in GitHub Actions

GitHub → repository → **Settings → Secrets and variables → Actions → New repository secret**:

| Secret | Value |
| :--- | :--- |
| `MIB_KEYSTORE_BASE64` | output of `base64 -w0 ~/mib-release.jks` |
| `MIB_KEYSTORE_PASSWORD` | keystore password |
| `MIB_KEY_ALIAS` | `mib` |
| `MIB_KEY_PASSWORD` | key password |

### Before each release

- Increase `versionCode` (by 1) and `versionName` in `androidApp/build.gradle.kts` (now `1` / `"1.0"`). Play refuses a `versionCode` it has already seen.
- Run the tests, then install the **release** build on a phone and try: sign in, browse, add to cart, add an address, order, orders list, edit profile, switch language.
- Merge `dev` into `main`, tag the version (`v1.0.0`), push the tag.

---

## 4. Firebase: Crashlytics & Analytics

The code is ready. It switches on automatically once the config file is present; until then, Firebase is off and the app works normally.

### Set up (once)

1. [console.firebase.google.com](https://console.firebase.google.com) → **Add project**. Use the **same Google Cloud project** as Google sign-in if possible.
2. **Add app → Android**, package name `bi.vovota.mib`, add the debug and release SHA-1 (`./gradlew signingReport`). After the first Play upload, also add the **App signing key SHA-1** from Play Console (*Setup → App integrity*). Google sign-in needs it too.
3. Download **`google-services.json`** and put it in **`androidApp/`**.
4. In the console, open **Crashlytics** and **Analytics** and enable them.
5. Build and run a **release** build once: Crashlytics shows the app after the first launch.

`google-services.json` is not a secret (it identifies the app, it doesn't give access), so committing it is normal and lets CI use it. If you prefer not to, put its content in a GitHub secret named `GOOGLE_SERVICES_JSON`; CI writes the file from it.

### Version note

The Firebase BoM is pinned to **34.4.0**. Version 35.x ships libraries built with a newer Kotlin (metadata 2.4) than this project's compiler accepts (2.2), and the app stops compiling. Upgrade Kotlin / AGP first, then Firebase.

### What is sent

- **Crashes**, from release builds only (debug builds send nothing, so testing doesn't pollute reports).
- A short log line when an API call fails, attached to crash reports to help debugging.
- **Events** (release builds only): `login` (method), `add_to_cart` (product id), `purchase` (order id, total in BIF, number of items).
- No names, emails, phone numbers or addresses. Keep it that way: the rule is written in `core/telemetry/Telemetry.kt`.

Add an event anywhere in shared code:

```kotlin
Telemetry.logEvent("view_manufacturer", mapOf("manufacturer_id" to id.toString()))
```

If you add events that send new kinds of data, update the privacy policy and the data safety form.

### iOS

Shared code already calls `Telemetry`; on iOS it does nothing for now. To enable it: add `GoogleService-Info.plist` to `iosApp/`, add the Firebase iOS SDK (Crashlytics, Analytics) with Swift Package Manager in Xcode, call `FirebaseApp.configure()` in `iOSApp.swift`, and install a Swift `TelemetryReporter` through `Telemetry.install(…)`.

---

## 5. Legal pages

The website pages exist, but they all still show the website template's placeholder text:

| Page | URL | Draft |
| :--- | :--- | :--- |
| Privacy Policy | `https://madeinburundi.shop/privacy/` | [`legal/privacy-policy.md`](legal/privacy-policy.md) (EN/FR) |
| Terms and Conditions | `https://madeinburundi.shop/terms/` | [`legal/terms.md`](legal/terms.md) (EN/FR) |
| Contact | `https://madeinburundi.shop/contact/` | Add phone, WhatsApp and email |

The drafts are written from how the app and API really work. They are **not legal advice**. Before publishing:

1. Fill in everything in `[brackets]`: company name, RC/NIF, contact details, delivery areas, times and fees, return period, retention periods, website cookies. Each file starts with the list.
2. In the terms, keep one option in section 2: Made in Burundi **sells** the products, or acts as an **intermediary** for the manufacturers.
3. Confirm whether manufacturers see the customer's name, phone and address (marked in the privacy draft).
4. Have both reviewed by the person responsible for Made in Burundi, ideally with a lawyer.
5. Publish them on the website, in English and French.

**Two things the app can't do yet, so the drafts handle them by contact:**
- **Deleting an account:** the API has no delete endpoint, so deletion is requested by email. A delete button would need a new API endpoint first.
- **Cancelling an order:** the API has no cancel endpoint, so customers contact you with their order number.

---

## 6. Store listing

### Google Play (Play Console, one-time fee of 25 USD)

| Item | Ready? | Notes |
| :--- | :--- | :--- |
| App name | ✅ | Made in Burundi |
| Short description (≤ 80 chars) | ✅ | Below |
| Full description (≤ 4000 chars) | ✅ | Below |
| App icon 512×512 PNG | ✅ | `androidApp/src/main/ic_launcher-playstore.png` |
| Feature graphic 1024×500 | ✅ | `store/feature-graphic-en.png` and `store/feature-graphic-fr.png` (upload the French one under the French listing). Regenerate with `store/FeatureGraphic.java` |
| Category | ✅ | Shopping |
| Target countries | ✅ | Burundi (add others later) |
| Phone screenshots (2–8) | ❌ | See *Screenshots* below |
| Privacy policy URL | ⚠️ | `https://madeinburundi.shop/privacy/`, once the real policy is published (section 5). Play reviews the page content |
| Account deletion URL | ⚠️ | Required. Use a page explaining how to request deletion. The *Your rights* section of the privacy policy covers it; a dedicated page (e.g. `/delete-account/`) is clearer |
| Data safety form | ❌ | Answers below |
| Content rating questionnaire | ❌ | Answers below |
| App access | ❌ | Reviewers must sign in with Google; any Google account works. Say so in *App content → App access* |

#### Screenshots

At least 2, ideally 5–8, portrait, from a real phone with real products:

1. Home 2. Product detail 3. Cart with delivery address 4. Orders 5. Profile, plus the address form with location lists.

```bash
adb exec-out screencap -p > store/screenshot-1-home.png
```

Take them on a clean screen (full battery, no notifications). Make a French set too, with the app switched to French.

#### Data safety answers (match the privacy policy)

- **Data collected:**
  - *Personal info:* name, email address, phone number, address (delivery). Business details (RC, NIF) count as *Other info*.
  - *Financial info:* purchase history.
  - *Photos:* none uploaded by the user (the Google profile photo is shown from Google).
  - *App activity:* app interactions (Firebase Analytics events).
  - *App info and performance:* crash logs, diagnostics (Crashlytics).
  - *Device or other IDs:* yes (Firebase installation ID).
- **Shared with third parties:** no, under Play's definition (Google Firebase acts as a service provider). Delivery to manufacturers or couriers is part of providing the service.
- **Purposes:** account management, app functionality (orders, delivery), analytics, and for crash logs app functionality.
- **Encrypted in transit:** yes (HTTPS).
- **Users can request deletion:** yes (by email, see the privacy policy).
- **Required or optional:** account data is required to order; analytics is collected automatically.

#### Content rating

Category: **Shopping / reference** app. No violence, sexual content, drugs, gambling or user-to-user chat; no user-generated content shared publicly; product purchases happen outside the app's payment system (cash on delivery). Expected rating: **Everyone / PEGI 3**.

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

Needs a Mac with Xcode. Same texts and screenshots (iPhone 6.9" or 6.7" size), privacy policy, **App Privacy** answers matching the Play data safety form, and an archive uploaded from Xcode (*Product → Archive*) to App Store Connect, then TestFlight, then review. Firebase on iOS (section 4) must be set up first, or the App Privacy answers must leave analytics out.

---

## 7. Publishing on Google Play

1. **Internal testing:** upload the signed `.aab`, add testers by email, install from the link they receive. Check sign-in works (it needs the Play app-signing SHA-1 in Firebase / Google Cloud, section 4).
2. **Closed testing:** new *personal* developer accounts must run a closed test with **at least 12 testers for 14 days** before production. Organisation accounts don't.
3. **Production:** submit for review (usually a few days the first time). Start with a staged rollout (e.g. 20%) and watch Crashlytics.

---

## 8. Later improvements

- Account deletion and order cancellation in the app (need API endpoints first).
- Turn on code shrinking (`isMinifyEnabled = true`) with R8 rules for Ktor and kotlinx.serialization, then test the release build fully.
- UI tests for the main flow (sign in → cart → order).
- iOS build in CI (needs a macOS runner) and Firebase on iOS.
- Automatic upload to Play internal testing from CI.
- Upgrade Kotlin / AGP, then Firebase BoM 35.x.
