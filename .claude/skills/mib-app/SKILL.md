---
name: mib-app
description: How to work on the Made in Burundi Kotlin Multiplatform app (Android + iOS) in this repo — build, install and check it on a device, add or change screens, call the madeinburundi.shop API, add EN/FR strings, use the shared UI components, and commit/push on the dev branch. Use for any code change, build, debugging or git task in this project.
---

# Made in Burundi app — working guide

Kotlin Multiplatform + Compose Multiplatform app for **madeinburundi.shop** (B2B marketplace, cash on delivery).
All UI and logic live in `shared/src/commonMain/kotlin/bi/vovota/mib/`. Read `README.md` for the feature list and API table.

## Golden rules

1. **Git: every change ends with a commit on `dev` and `git push origin dev`.** No need to ask.
   - Check the branch **before** committing: `git branch --show-current`. The user often switches to `main` themselves. If not on `dev`, switch first (`git switch dev`; carry uncommitted changes over). Never commit to `main`.
   - Run `git fetch origin && git status -sb` first. The user sometimes **amends commits that are already pushed**, so local `dev` and `origin/dev` diverge. Don't add a merge commit or force-push. Put their change on top of `origin/dev` (e.g. `git reset --soft origin/dev` then commit, after checking `git diff origin/dev` shows only their change). If a merge is in progress, check what each side holds before resolving.
   - End commit messages with the `Co-Authored-By` line from the session's attribution reminder, if there is one.
2. **Never run a Gradle build while Android Studio is building.** Two builds lock the same cache (`Timeout waiting to lock Artifact transforms cache`). If the user says they'll run it in Studio, don't build. Stop only Gradle processes you started.
3. **Every user-facing text goes in `core/i18n/Strings.kt` with English and French:** `val x get() = get("English", "Français")`. No hard-coded labels in screens.
4. **The app is light mode only.** Don't add dark-theme handling. Status bar: transparent with dark icons (`MainActivity` `SystemBarStyle.light`, iOS `Info.plist`).
5. Match the API schema exactly (field names, required fields). Check `https://madeinburundi.shop/api/schema/?format=json` instead of guessing.

## Build, install, verify

```bash
# compile shared code only (fast check)
./gradlew :shared:compileAndroidMain --console=plain
# common + iOS metadata
./gradlew :shared:compileCommonMainKotlinMetadata --console=plain
# APK (use --no-build-cache: a corrupt cache entry once dropped classes from the APK)
./gradlew :androidApp:assembleDebug --no-build-cache --console=plain
```

- Builds take 2–10 minutes on this machine: run them in the background and wait for the notification.
- `installDebug` often fails here ("Failed to install on any devices"). Use adb directly:
  `adb install -r androidApp/build/outputs/apk/debug/androidApp-debug.apk`
- Launch: `adb shell am start -n bi.vovota.mib/.MainActivity`
- Crash: `adb logcat -d -b crash | tail -40`. App logs: `adb logcat -d --pid=$(adb shell pidof bi.vovota.mib)`. HTTP calls appear as `HttpClient: REQUEST` / `RESPONSE` lines under tag `System.out`.
- Screenshot: `adb exec-out screencap -p > <scratchpad>/s.png`, then read the image.
- **`ClassNotFoundException` at startup** (e.g. `KoinInitializerKt`) means a corrupt build cache. Run `./gradlew clean :androidApp:assembleDebug --no-build-cache`.
- If the user is using the phone (typing in a field, etc.), stop sending taps.
- The shell is **zsh**: a variable holding a command with spaces doesn't word-split. Use a function instead.

## Tests, CI, release

- Unit tests: `shared/src/commonTest`, run with `./gradlew :shared:testAndroidHostTest`. Add a test with every bug fix. Mock HTTP with Ktor `MockEngine`; mock storage with `StorageManager(MapSettings())`.
- `AppJson` (used by the HTTP client too) sends default values and leaves out nulls. Keep it that way, or fields like `is_default` stop reaching the API.
- CI: `.github/workflows/ci.yml`. Signing: `keystore.properties` (git-ignored) or `MIB_*` env vars. Never commit keys.
- Telemetry: call `Telemetry.logEvent(...)` from shared code; Firebase is on only when `androidApp/google-services.json` exists. Never send names, emails, phones or addresses.
- Firebase BoM is pinned to 34.4.0: 35.x libraries need a newer Kotlin than this project (metadata 2.4 vs 2.2). Upgrade Kotlin/AGP first.
- Full guide: `RELEASE.md`.

## Code layout

```
core/config     AppConfig.BASE_URL, formatPriceBif(), toImageUrl()
core/di         AppModule.kt — Koin modules (register every new repository and ViewModel here)
core/i18n       Strings (EN/FR, Compose state), LanguageManager (saves language; created at start)
core/network    HttpClientFactory (base URL, Token header), ApiHelpers (getJson, sendJson, apiCall, toItem, toItemList), NetworkResult
core/storage    StorageManager (token, user, cart JSON, language)
core/telemetry  Telemetry (crash/analytics interface; Firebase on Android)
core/theme      Colors (BurundiGreenPrimary #0E7A25, BurundiRedAccent #CE1126…), MibTheme
core/ui         MibTopBar, FormField, RemoteImage, shimmer/empty/error views
features/<x>/data   @Serializable models + Repository
features/<x>/ui     Screen composable + ViewModel (StateFlow<UiState>)
navigation      Screen routes, BottomNavItem, MibBottomBar
App.kt          NavHost, bottom bar, tab navigation
```

## Patterns to follow

**Repository call** (wrap in `apiCall`, which returns `NetworkResult`):
```kotlin
suspend fun getThing(id: Int): NetworkResult<Thing> = apiCall("/api/things/$id/") {
    client.getJson("/api/things/$id/").toItem<Thing>()
}
suspend fun update(id: Int, body: ThingInput) = apiCall("/api/things/$id/") {
    client.sendJson(HttpMethod.Patch, "/api/things/$id/", body).toItem<Thing>()
}
```
Lists: `.toItemList<T>()` (handles plain arrays and paginated `results`).

**Models**: `@Serializable data class` with `@SerialName("snake_case")`, defaults on every field. JSON is tolerant (`ignoreUnknownKeys`, `coerceInputValues`).

**ViewModel**: `MutableStateFlow(UiState())` exposed as `StateFlow`; one-shot messages via `Channel<…>(BUFFERED).receiveAsFlow()`; errors shown with `result.toFriendlyMessage()`. Load in `init` by collecting `authRepository.isLoggedIn` when the data needs sign-in.

**Screen**:
```kotlin
Scaffold(topBar = { MibTopBar(title = Strings.myTitle) }) { padding -> … }              // main tab
Scaffold(topBar = { MibTopBar(title = name, onBack = onBack) }) { padding -> … }        // detail page
```
- Top bar height is 48 dp. Don't change sizes inside it unless asked.
- Show loading (shimmer or spinner), empty and error-with-retry states.
- Forms use `FormField(label, value, onChange, capitalization, keyboardType, error = …)`. Show errors only after the first Save attempt.

**New screen checklist**: model + repository in `data/` → ViewModel + Screen in `ui/` → register in `AppModule.kt` → route in `navigation/Screen.kt` → `composable(...)` in `App.kt` → strings EN/FR → compile → commit & push on `dev`.

## API quick facts

Base `https://madeinburundi.shop`, auth header `Authorization: Token <token>` (added automatically when logged in).
- `POST /api/auth/google/` `{id_token}` → `{token, user}`
- `GET /api/products/` filters: `search`, `category`, `manufacturer`, `is_featured`, `ordering`; detail by `slug`
- `GET/PATCH /api/profile/` — the response nests `user{first_name,last_name,email,phone_number,profile_picture}`; the PATCH body is flat
- `/api/addresses/` — required `recipient_name`, `phone_number`, `province`, `commune`; the app also requires `zone`, `colline`
- `POST /api/orders/` `{address_id, items:[{product_id, quantity}], customer_notes}`
- Order statuses: `PENDING CONFIRMED PROCESSING READY OUT_FOR_DELIVERY DELIVERED CANCELLED`

## Addresses & location data

- Province → commune → zone → colline come from `composeResources/files/burundi_locations.json` through `LocationRepository` and `LocationPicker`. Don't replace them with free text inputs.
- Data: Blixy4/burundi-map, **CC BY 3.0 IGO**. Keep the credit line (`Strings.locationsCredit`) in the address form.

## Assets

- Logo: `composeResources/drawable/logo_made_in_burundi.png` (trimmed). Android splash: `androidApp/src/main/res/drawable-xxhdpi/splash_logo.png` (864 px canvas, logo 450 px wide, inside the 192 dp safe circle). iOS: `Assets.xcassets/LaunchLogo.imageset` (180/360/540 px).
- No ImageMagick or Pillow here. Resize images with a small Java program (`javax.imageio`), run with `java Tool.java`.
