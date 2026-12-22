# RecipeBox

An offline Android app for keeping your own recipes: browse them, search by ingredient or cooking time, add new ones step by step, and save them into collections like "Weeknight dinners" or "Desserts". Everything is stored on the device with Room, so it works without an internet connection.

Built with Kotlin and Jetpack Compose by a team of three.

## Features

| Area | What it does |
| --- | --- |
| Home | Recipe cards with cooking time and difficulty |
| Search | Filter by name, ingredient, difficulty, dish type and maximum cooking time |
| Recipe details | Ingredients and numbered steps for one recipe |
| Add recipe | A guided flow: information, image, ingredients, then steps |
| Saved (collections) | Create, rename and delete collections, save recipes into them, see how many recipes each holds |
| Onboarding | A short introduction the first time the app opens |

## How collections work

A recipe can sit in many collections, and a collection holds many recipes, so the two are joined by a cross-reference table:

```
recipes ──< recipe_collection_cross_ref >── collections
```

- Both foreign keys use `ON DELETE CASCADE`. Deleting a collection removes its saved links but never the recipes themselves.
- The Saved screen reads every collection with its recipe count in one `LEFT JOIN ... GROUP BY` query. Room re-runs it whenever either table changes, so the counts update as soon as a recipe is saved or removed.
- The detail screen shows one collection at a time. The view model switches queries with `flatMapLatest`, so opening another collection cancels the previous query instead of leaving it running.
- Names are trimmed, limited to 40 characters and must be unique, ignoring case ("Desserts" and "desserts" can't both exist). Problems are shown to the user as a message instead of failing silently.

The rules live in the use cases (`CreateCollectionUseCase`, `EditCollectionUseCase` and the others in `domain/usecase/`) and are covered by unit tests in `app/src/test/.../collection/CollectionUseCasesTest.kt`.

## Tech stack

| | |
| --- | --- |
| Language | Kotlin 2.0.21 |
| UI | Jetpack Compose, Material 3 (Compose BOM 2024.09.00) |
| Architecture | MVVM with presentation, domain and data layers |
| Storage | Room 2.6.1 |
| Dependency injection | Hilt 2.57 |
| Async | Coroutines and Flow |
| Navigation | Navigation Compose 2.7.7 |
| Images | Coil 2.7.0 |
| Build | AGP 8.11.1, Gradle 8.13, KSP |
| Android | minSdk 31 (Android 12), targetSdk and compileSdk 36 (Android 16) |

## Project structure

```
app/src/main/java/com/example/recipebox/
├── presentation/      Compose screens and view models
│   ├── collection/    Saved collections (list, detail, view model)
│   ├── home/  search/  recipe/  onboarding/  profile/  splash/
│   └── navigation/    Destinations and the nav graph
├── domain/            Models, repository interfaces, use cases
├── data/              Room database, DAOs, entities, mappers, repositories
├── di/                Hilt modules
└── ui/theme/          Colours, type and theme
```

## Run it

You need a recent Android Studio (one that supports AGP 8.11, such as Narwhal or newer), JDK 11 or later, and Android SDK 36.

```bash
git clone https://github.com/KarimmYasser/RecipeBox-App.git
cd RecipeBox-App
./gradlew assembleDebug        # build the app
./gradlew testDebugUnitTest    # run the unit tests
```

Or open the folder in Android Studio, let Gradle sync, and run the `app` configuration on a device or emulator with Android 12 or newer.

## Permissions

- `INTERNET`: declared for future online features. The app doesn't use the network yet.
- `READ_MEDIA_IMAGES` and `READ_EXTERNAL_STORAGE`: to pick a photo for a recipe.

## Team

| Name | Main areas |
| --- | --- |
| [Karim Yasser](https://github.com/KarimmYasser) | Project setup and architecture, splash, onboarding, navigation |
| Aya Ayman | Add recipe and recipe details screens |
| [Malak Maher](https://github.com/malakmahersoliman) | Saved collections: data layer, use cases, screens and tests |

## Contributing

Create a branch, make your change, run `./gradlew testDebugUnitTest`, and open a pull request against `main`.
