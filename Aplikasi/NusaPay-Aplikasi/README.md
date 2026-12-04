<div align="center">
  <img src="docs/logo.png" alt="NusaPay Logo" width="200" height="200">
  
  # NusaPay
  **Modern Digital Wallet Application**
</div>

## 📖 Overview
NusaPay is a comprehensive digital wallet Android application built with modern Android development practices. It provides a secure and seamless experience for users to manage their wallets, perform transactions, and access dashboards with ease.

## ✨ Features
- **Authentication**: Secure login and registration.
- **Dashboard**: Quick overview of balances and recent activities.
- **Wallet**: Manage multiple payment methods and balances.
- **Transactions**: Seamless money transfers and payments.
- **Profile Management**: Customizable user profiles.
- **Admin**: Dedicated administrative controls.
- **QR & Barcode Scanner**: Quick payments using QR codes.

## 🛠️ Tech Stack
- **Language**: Kotlin 1.9+
- **UI Framework**: Jetpack Compose (Material 3)
- **Architecture**: Multi-module (Core, Domain, Features)
- **Dependency Injection**: Hilt
- **Navigation**: Jetpack Navigation Compose
- **Build System**: Gradle Version Catalogs (KTS)

## 🚀 Getting Started

### Prerequisites
- Android Studio (latest recommended)
- Android SDK 34
- JDK 17 (or 1.8 based on project settings)

### Installation
1. Clone this repository.
2. Open the project in Android Studio.
3. Sync the Gradle files.
4. Build and Run the app on an emulator or physical device.

## 📁 Project Structure
The app uses a modularized architecture to ensure scalability and maintainability:
- `:app` - Main application module
- `:core` - Core utilities, theme, and common components
- `:domain` - Business logic and use cases
- `:feature:*` - Independent feature modules (`auth`, `dashboard`, `wallet`, `transaction`, `profile`, `admin`)
