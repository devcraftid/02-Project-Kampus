   <div align="center">
  <img src="logo.png" alt="MusicVerse Logo" width="200"/>
  <h1>MusicVerse</h1>
  <p>A modern, sleek Android music streaming application built with Jetpack Compose.</p>
</div>

## 📱 About MusicVerse

MusicVerse is a cutting-edge Android application designed to provide a seamless and immersive music streaming experience. Leveraging the latest Android development technologies, MusicVerse offers a beautiful user interface, smooth performance, and robust architecture.

## ✨ Features

- **Modern UI/UX**: Built entirely with Jetpack Compose for a reactive and dynamic user interface.
- **Audio Playback**: Reliable and feature-rich audio streaming using AndroidX Media3 (ExoPlayer).
- **Backend Integration**: Powered by Supabase for real-time data, authentication, and storage.
- **Dependency Injection**: Utilizes Dagger Hilt for clean and scalable dependency management.
- **Image Loading**: Efficient image rendering and caching with Coil.
- **Clean Architecture**: Structured with modern Android architectural components (MVVM + Clean Architecture principles).

## 🛠️ Technology Stack

- **Language**: [Kotlin](https://kotlinlang.org/)
- **UI Toolkit**: [Jetpack Compose](https://developer.android.com/jetpack/compose)
- **Dependency Injection**: [Dagger Hilt](https://dagger.dev/hilt/)
- **Media Playback**: [Media3 (ExoPlayer)](https://developer.android.com/guide/topics/media/media3)
- **Backend & Database**: [Supabase](https://supabase.com/) (Ktor Client)
- **Image Loading**: [Coil](https://coil-kt.github.io/coil/)
- **Navigation**: Compose Navigation

## 🚀 Getting Started

### Prerequisites

- Android Studio (Koala or newer recommended)
- JDK 17
- Android SDK (Min API 26, Target API 35)

### Installation

1. **Clone the repository:**
   ```bash
   git clone https://github.com/devcraftid/MusicVerse-Aplikasi.git
   ```
2. **Open the project in Android Studio.**
3. **Configure Supabase (if required):**
   - Ensure your Supabase URL and API Key are properly configured in your environment or project settings.
4. **Sync Gradle files** to download all dependencies.
5. **Run the app** on an emulator or a physical device.

## 🏗️ Architecture

MusicVerse follows the recommended Android Architecture Guidelines, utilizing:
- **Presentation Layer**: Compose UI and ViewModels.
- **Domain Layer**: Use cases and domain models.
- **Data Layer**: Repositories, Supabase API calls, and local caching.

## 🤝 Contributing

Contributions are welcome! If you'd like to improve MusicVerse, please fork the repository and create a pull request with your changes.

## 📄 License

This project is licensed under the MIT License.
