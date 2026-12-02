# Made in Burundi — Mobile App (Android & iOS)

A modern, professional B2B e-commerce mobile application for **Made in Burundi** ([madeinburundi.shop](https://madeinburundi.shop/)), connecting buyers with Burundian manufacturers, product catalogs, cash-on-delivery order placement, and B2B trade.

---

## 🚀 Tech Stack

- **Kotlin Multiplatform (KMP)** & **Compose Multiplatform**: Shared UI and logic across Android & iOS.
- **Koin**: Dependency injection (`koin-compose`, `koin-compose-viewmodel`).
- **Ktor Client** + `kotlinx.serialization`: Type-safe REST API communication.
- **Multiplatform ViewModel** + `StateFlow`: Reactive UI architecture (`UiState`).
- **Navigation**: Multiplatform Compose Navigation.
- **Coil 3**: Shared image loading.
- **multiplatform-settings**: Secure token and cart persistence.
- **Material 3**: Customized with official brand colors.
- **Google Sign-In**: Credential Manager (Android) & official GoogleSignIn SDK (iOS).

---

## 🎨 Official Brand Theme & Colors

- **Primary (Burundi Green)**: `#0E7A25`
- **Secondary / Accent (Burundi Red)**: `#CE1126`
- **Background / Surface**: `#FFFFFF` / `#FAFAFA`
- **Text Primary**: `#202124`
- **Text Secondary**: `#5F6368`
- **Border / Line**: `#DADCE0`
- **Currency**: Prices in **BIF** (e.g., `45 000 BIF`)

---

## 📁 Project Structure

```text
├── androidApp/          # Android entry point Activity & configuration
├── iosApp/              # iOS SwiftUI entry point & Xcode project
└── shared/
    └── src/
        ├── commonMain/  # Shared Compose UI, ViewModels, Repositories, Ktor API, Koin modules
        ├── androidMain/ # Android-specific platform implementations (Google Auth Credential Manager)
        └── iosMain/     # iOS-specific platform implementations (GoogleSignIn SDK bridge)
```

---

## 🔌 API Endpoints Summary

| Endpoint | Method | Auth | Description |
| :--- | :--- | :--- | :--- |
| `/api/manufacturers/` | `GET` | Public | List of manufacturers |
| `/api/manufacturers/{slug}/` | `GET` | Public | Manufacturer details |
| `/api/categories/` | `GET` | Public | Product categories |
| `/api/products/` | `GET` | Public | Product catalog |
| `/api/products/{slug}/` | `GET` | Public | Product details |
| `/api/auth/google/` | `POST` | Public | Google ID Token authentication (`{"id_token": "..."}`) |
| `/api/profile/` | `GET`, `PUT` | `Token` | User profile management |
| `/api/addresses/` | `GET`, `POST` | `Token` | Delivery address management |
| `/api/orders/` | `GET`, `POST` | `Token` | Order history & cash-on-delivery placement |

---

## 🛠️ How to Run

### Android
```bash
./gradlew :androidApp:assembleDebug
```
Or select **androidApp** from the Android Studio run widget and press **Run**.

### iOS
Open the `iosApp/iosApp.xcodeproj` in Xcode or run via Android Studio iOS run configuration.
