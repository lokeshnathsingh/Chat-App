# Chat-App

A real-time one-to-one messaging Android app built in Java, backed by Firebase (Auth, Realtime Database, Firestore, and Storage) for login, live messaging, and profile management.

## ✨ Features

- 🔐 Email/password signup & login (Firebase Auth)
- 💬 Real-time messaging with a live message list
- 👤 User list & profile editing (with image crop support)
- 🖼️ Profile photo upload (Firebase Storage) with image cropping via uCrop
- 🚀 Splash screen on app launch
- 📸 Image loading handled with Picasso

## 🛠️ Tech Stack

| Category | Tech |
|---|---|
| Language | Java |
| UI | XML layouts + ViewBinding |
| Auth | Firebase Authentication |
| Realtime data | Firebase Realtime Database |
| Structured data | Firebase Firestore |
| Media storage | Firebase Storage |
| Image loading | Picasso |
| Image cropping | uCrop |
| Build system | Gradle (Kotlin DSL) |
| Min SDK / Target SDK | 24 / 36 |

## 📂 Project Structure

```
Chat-App/
├── app/
│   ├── google-services.json              # Firebase config (per-project, keep private)
│   ├── build.gradle.kts                  # App-level dependencies & config
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/company/chatapp/
│       │   │   ├── SplashActivity.java           # App entry / splash screen
│       │   │   ├── adapters/
│       │   │   │   ├── MessagesAdapter.java       # RecyclerView adapter for chat messages
│       │   │   │   └── UserAdapter.java           # RecyclerView adapter for the user list
│       │   │   ├── logins/
│       │   │   │   ├── LoginActivity.java         # Sign-in screen
│       │   │   │   └── SignupActivity.java        # Registration screen
│       │   │   ├── models/
│       │   │   │   ├── MessagesModel.java         # Message data model
│       │   │   │   └── User.java                  # User data model
│       │   │   └── views/
│       │   │       ├── MainActivity.java          # User list / home screen
│       │   │       ├── MessagingActivity.java      # 1-to-1 chat screen
│       │   │       └── EditProfileActivity.java    # Profile edit screen
│       │   └── res/
│       │       ├── layout/          # Activity & list-item XML layouts
│       │       ├── drawable/        # Icons & shape drawables
│       │       ├── values/          # Strings, colors, themes
│       │       └── mipmap-*/        # App launcher icons
│       ├── androidTest/             # Instrumented tests
│       └── test/                    # Unit tests
├── gradle/
│   └── libs.versions.toml           # Version catalog
├── build.gradle.kts                 # Top-level build config
└── settings.gradle.kts
```

## 🚀 Getting Started

### Prerequisites

- Android Studio (latest stable)
- JDK 11+
- A Firebase project with **Authentication**, **Realtime Database**, **Firestore**, and **Storage** enabled

### Setup

```bash
git clone https://github.com/lokeshnathsingh/Chat-App.git
cd Chat-App
```

1. Open the project in Android Studio.
2. Create a Firebase project at the [Firebase Console](https://console.firebase.google.com/) and register the app with package name `com.company.chatapp`.
3. Download your own `google-services.json` and place it in `app/` (replace the sample one — never commit real Firebase keys to a public repo).
4. Sync Gradle.
5. Run on an emulator or physical device.

### CLI Build

```bash
./gradlew assembleDebug
```

> ⚠️ **Security note:** this repo currently has a `google-services.json` committed. Regenerate/restrict those Firebase API keys and add `app/google-services.json` to `.gitignore` before making the repo public long-term.

## 🗺️ Roadmap

- [ ] Group chats
- [ ] Typing indicators & read receipts
- [ ] Migrate UI to Jetpack Compose

## 🤝 Contributing

Contributions, issues, and feature requests are welcome. Feel free to check the [issues page](https://github.com/lokeshnathsingh/Chat-App/issues).

## 📄 License

This project is open for educational use. Add a license file if you plan to distribute it publicly.

## 👤 Author

**Lokesh Nath Singh**
- GitHub: [@lokeshnathsingh](https://github.com/lokeshnathsingh)
- LinkedIn: [lokesh-nath-singh](https://linkedin.com/in/lokesh-nath-singh/)
