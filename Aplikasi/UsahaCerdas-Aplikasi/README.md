<div align="center">
  <img src="app_mockup.png" alt="UsahaCerdas Mockup" width="300"/>
  
  # UsahaCerdas (Smart Business)
  
  **A Modern Point of Sale & Business Management Application**
</div>

## 📌 Overview
**UsahaCerdas** is a premium, AI-powered Point of Sale (POS) and business management Android application. Designed with modern architecture and a beautiful UI, it empowers business owners to manage sales, track inventory, and leverage artificial intelligence for business insights.

## ✨ Features
- **Modern UI/UX**: Built with Jetpack Compose featuring a sleek, responsive design.
- **AI Integration**: Powered by Google Gemini AI for intelligent business assistance and insights.
- **Smart Barcode Scanning**: Quick and reliable product scanning using ML Kit and CameraX.
- **Robust Backend**: Real-time database and secure authentication powered by Supabase.
- **Local Persistence**: Offline-first capabilities using Room Database.
- **Clean Architecture**: Designed with scalability and maintainability in mind using Dagger Hilt.

## 🛠 Tech Stack
### Frontend
- **Language**: [Kotlin](https://kotlinlang.org/)
- **UI Framework**: [Jetpack Compose](https://developer.android.com/jetpack/compose)
- **Architecture**: MVVM with Clean Architecture principles
- **Dependency Injection**: [Dagger Hilt](https://dagger.dev/hilt/)
- **Navigation**: Compose Navigation

### Backend & AI
- **Backend as a Service (BaaS)**: [Supabase](https://supabase.com/) (GoTrue, Postgrest, Realtime, Storage)
- **Local Database**: [Room](https://developer.android.com/training/data-storage/room)
- **Artificial Intelligence**: Google Gemini AI
- **Camera & Vision**: CameraX, Google ML Kit (Barcode Scanning)

## 🚀 Getting Started

### Prerequisites
- Android Studio Iguana or newer
- Minimum SDK: Android 8.0 (API Level 26)
- Target SDK: Android 35

### Installation
1. Clone the repository:
   ```bash
   git clone https://github.com/yourusername/UsahaCerdas.git
   ```
2. Open the project in **Android Studio**.
3. Create a `local.properties` file in the root directory and add your Gemini API Key:
   ```properties
   GEMINI_API_KEY=your_api_key_here
   ```
4. Sync the project with Gradle files.
5. Run the app on your emulator or physical device.

## 🏗 Architecture
This project follows **Clean Architecture** combined with the **MVVM (Model-View-ViewModel)** pattern:
- `data/`: Contains repositories, network requests, and database setups.
- `domain/`: Contains use cases and domain models.
- `presentation/`: Contains Jetpack Compose UI components, ViewModels, and navigation.
- `core/`: Common utilities and constants.
- `di/`: Dependency injection modules.

## 🤝 Contributing
Contributions are welcome! Please feel free to submit a Pull Request.

## 📄 License
This project is licensed under the MIT License.
