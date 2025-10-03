# 🍳 RecipeBox - Modern Recipe Management App

RecipeBox is a sophisticated Android application built with cutting-edge technologies for browsing, creating, and managing recipes. It features a beautiful Material 3 UI powered by Jetpack Compose, comprehensive recipe management, and an intuitive user experience.

## ✨ Features

### 🏠 Core Features

- **Recipe Browsing**: Discover recipes with rich visual cards, difficulty levels, and cooking times
- **Advanced Search**: Search by recipe name, ingredients, difficulty, dish type, and maximum cooking time
- **Recipe Details**: View comprehensive recipe information with ingredients and step-by-step instructions
- **Recipe Creation**: Add new recipes with custom ingredients, steps, servings, and dietary information
- **Collection Management**: Organize recipes into custom collections for better organization
- **Dietary Filtering**: Filter recipes by dietary preferences (Vegetarian, Gluten-Free, etc.)

### 🎨 UI/UX Features

- **Modern Splash Screen**: Beautiful branded splash screen with smooth transitions
- **Onboarding Flow**: Guided introduction for new users
- **Tab Navigation**: Intuitive bottom navigation between Home, Search, Add, Collections, and Profile
- **Responsive Design**: Optimized for various screen sizes and orientations
- **Material 3 Design**: Latest Material Design components with dynamic theming

### 🏗️ Technical Features

- **Offline-First**: Full offline functionality with Room database
- **Clean Architecture**: MVVM pattern with Clean Architecture principles
- **Dependency Injection**: Dagger/Hilt for modular and testable code
- **Reactive Programming**: StateFlow and Compose integration for reactive UI

## 🛠️ Tech Stack

### Core Technologies

- **Language**: Kotlin 2.0.21
- **UI Framework**: Jetpack Compose with Material 3
- **Architecture**: MVVM + Clean Architecture
- **Database**: Room (SQLite) for local data persistence
- **Dependency Injection**: Dagger/Hilt
- **Async Programming**: Kotlin Coroutines & Flow

### Key Dependencies

- **Compose BOM**: 2024.09.00 (manages all Compose library versions)
- **Navigation**: AndroidX Navigation Compose 2.7.7
- **Room Database**: 2.6.1 with KTX extensions
- **Lifecycle**: ViewModel & Lifecycle-aware components 2.7.0
- **Image Loading**: Coil 2.7.0 with GIF support
- **Serialization**: Kotlinx Serialization JSON 1.6.3
- **UI Components**: Material Icons Extended, Accompanist FlowLayout
- **Splash Screen**: AndroidX Core SplashScreen 1.0.0

### Build Configuration

- **Min SDK**: 31 (Android 12)
- **Target SDK**: 36 (Android 14)
- **Compile SDK**: 36
- **Java Version**: 11
- **AGP**: 8.11.1
- **KSP**: 2.0.21-1.0.26 for annotation processing

## 📱 App Permissions

The app requires the following permissions:

- `INTERNET`: For future online recipe features
- `READ_EXTERNAL_STORAGE` & `READ_MEDIA_IMAGES`: For accessing recipe images from device storage

## 🏗️ Architecture Overview

The app follows Clean Architecture principles with clear separation of concerns:

```
📁 app/src/main/java/com/example/recipebox/
├── 🎨 presentation/          # UI Layer (Activities, Composables, ViewModels)
│   ├── collection/           # Recipe collections management
│   ├── home/                 # Home screen
│   ├── navigation/           # Navigation destinations and routing
│   ├── onboarding/           # User onboarding flow
│   ├── profile/              # User profile
│   ├── recipe/               # Recipe-related screens (add, detail)
│   ├── search/               # Recipe search and filtering
│   └── splash/               # Splash screen activity
├── 🏛️ domain/               # Business Logic Layer
│   ├── model/                # Domain models (Recipe, Ingredient, Step, etc.)
│   ├── repository/           # Repository interfaces
│   └── usecase/              # Business use cases
├── 💾 data/                 # Data Layer
│   ├── local/                # Room database implementation
│   │   ├── dao/              # Data Access Objects
│   │   ├── entity/           # Database entities
│   │   └── AppDatabase.kt    # Database configuration
│   ├── mapper/               # Data mappers between layers
│   └── repository/           # Repository implementations
├── 🔌 di/                   # Dependency Injection
│   ├── DatabaseModule.kt     # Database dependencies
│   ├── RepositoryModule.kt   # Repository bindings
│   └── UseCaseModule.kt      # Use case providers
└── 🎨 ui/theme/             # Theme and styling
```

### Database Schema

- **RecipeEntity**: Core recipe information (title, description, cooking time, difficulty, etc.)
- **IngredientEntity**: Recipe ingredients with quantities
- **StepEntity**: Step-by-step cooking instructions
- **CollectionEntity**: Recipe collections/categories
- **RecipeCollectionCrossRef**: Many-to-many relationship between recipes and collections

## 🚀 Getting Started

### Prerequisites

- **Android Studio**: Arctic Fox or newer
- **JDK**: Version 11 or higher
- **Android SDK**: API level 31 or higher
- **Git**: For cloning the repository

### Installation

1. **Clone the repository:**

   ```bash
   git clone https://github.com/KarimmYasser/RecipeBox-App.git
   cd RecipeBox-App
   ```

2. **Open in Android Studio:**

   - Launch Android Studio
   - Select "Open an Existing Project"
   - Navigate to the cloned directory and select it

3. **Sync and Build:**

   - Android Studio will automatically sync Gradle dependencies
   - Wait for the sync to complete
   - Build the project using `Build > Make Project`

4. **Run the App:**
   - Connect an Android device (API 31+) or start an emulator
   - Click the "Run" button or use `Shift+F10`

### Building Release APK

```bash
# Generate release APK
./gradlew assembleRelease

# APK will be generated at:
# app/build/outputs/apk/release/app-release-unsigned.apk
```

## 🎨 Customization

### Theming

- **Colors**: Modify `app/src/main/res/values/colors.xml`
- **Themes**: Update `app/src/main/res/values/themes.xml`
- **Compose Theme**: Edit `app/src/main/java/com/example/recipebox/ui/theme/Theme.kt`

### Assets

- **App Icon**: Replace files in `app/src/main/res/mipmap-*/`
- **Splash Screen**: Update `app/src/main/res/drawable/mini_logo.png`
- **Recipe Images**: Add images to `app/src/main/res/drawable/`

### Adding New Features

1. Create use cases in `domain/usecase/`
2. Update repository interfaces in `domain/repository/`
3. Implement repository in `data/repository/`
4. Add new screens in `presentation/`
5. Update navigation in `presentation/navigation/Destinations.kt`

## 🧪 Testing

The project includes basic testing setup:

### Unit Tests

```bash
./gradlew test
```

- Located in `app/src/test/java/`
- Example: `ExampleUnitTest.kt`

### Instrumented Tests

```bash
./gradlew connectedAndroidTest
```

- Located in `app/src/androidTest/java/`
- Example: `ExampleInstrumentedTest.kt`

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/amazing-feature`
3. Commit your changes: `git commit -m 'Add amazing feature'`
4. Push to the branch: `git push origin feature/amazing-feature`
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👨‍💻 Author

**Karim Yasser**

- GitHub: [@KarimmYasser](https://github.com/KarimmYasser)
- Repository: [RecipeBox-App](https://github.com/KarimmYasser/RecipeBox-App)

---

<div align="center">
  <i>Built with ❤️ using Kotlin and Jetpack Compose</i>
</div>
