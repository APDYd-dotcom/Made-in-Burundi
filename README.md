# Made in Burundi — Mobile App (Android & iOS)

A modern, professional B2B e-commerce mobile application for **Made in Burundi** ([madeinburundi.shop](https://madeinburundi.shop/)), connecting buyers with Burundian manufacturers, product catalogs, cash-on-delivery order placement, and B2B trade.

---

## 🚀 Tech Stack

- **Kotlin Multiplatform (KMP)** & **Compose Multiplatform**: Shared UI and logic across Android & iOS.
- **Koin 4.0**: Dependency injection (`koin-core`, `koin-compose`, `koin-compose-viewmodel`).
- **Ktor 3** + `kotlinx.serialization`: REST API HTTP client with timeouts, logging, and token authorization.
- **Navigation Compose Multiplatform**: Tab navigation and screen routing.
- **multiplatform-settings**: Platform settings persistence for auth token, user info, language preference, and cart data.
- **Coil 3**: Image loading.
- **Material 3**: Brand-aligned color palette and typography.

---

## 🎨 Official Brand Theme & Colors

- **Primary (Burundi Green)**: `#0E7A25`
- **Secondary / Accent (Burundi Red)**: `#CE1126`
- **Background / Surface**: `#FFFFFF` / `#FAFAFA`
- **Text Primary**: `#202124`
- **Text Secondary**: `#5F6368`
- **Border / Line**: `#DADCE0`
- **Currency**: Prices formatted in **BIF** (e.g., `45 000 BIF`)

---

## 📁 Project Structure & Current Setup

```text
├── androidApp/          # Android entry point (MibApplication, MainActivity)
├── iosApp/              # iOS SwiftUI entry point & Xcode project
└── shared/
    └── src/
        ├── commonMain/  # Core DI, network client, i18n (EN/FR), storage, navigation & screen components
        ├── androidMain/ # Android platform integrations (device language, settings)
        └── iosMain/     # iOS platform integrations (MainViewController, device language, settings)
```

---

## 🔌 API Specification Overview

The app connects to the official OpenAPI 3.0.3 backend at `https://madeinburundi.shop`:

| Endpoint | Method | Auth | Description |
| :--- | :--- | :--- | :--- |
| `/api/manufacturers/` | `GET` | Public | List of manufacturers |
| `/api/manufacturers/{slug}/` | `GET` | Public | Manufacturer details |
| `/api/categories/` | `GET` | Public | Product categories |
| `/api/products/` | `GET` | Public | Product catalog |
| `/api/products/{slug}/` | `GET` | Public | Product details |
| `/api/auth/google/` | `POST` | Public | Google ID Token authentication (`{"id_token": "..."}`) |
| `/api/profile/` | `GET`, `PATCH` | `Token` | User profile management |
| `/api/addresses/` | `GET`, `POST`, `PUT`, `DELETE` | `Token` | Delivery address management |
| `/api/orders/` | `GET`, `POST` | `Token` | Order history & cash-on-delivery placement |

---

## 🛠️ How to Run

### Android
```bash
./gradlew :androidApp:assembleDebug
```

### iOS
Open `iosApp/iosApp.xcodeproj` in Xcode or run via Android Studio iOS run configuration.
