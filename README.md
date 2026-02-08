# JessJamApp Android App

An Android application for saving, organizing, and sorting jam and jelly recipes, built with Java and Firebase Firestore (NoSQL database).

## Features

- **Add & Edit Jams/Jellies**: Create and modify recipes with detailed information:
  - Title
  - Category (e.g., Jam, Jelly, Marmalade, Conserve, Fruit Butter)
  - Ingredients list (fruits, pectin, sugar, etc.)
  - Step-by-step canning and preparation instructions
  - Prep time and cook time
  - Yield (number of jars)

- **View Collection**: Browse all your preserves in a beautiful Material Design card layout

- **Search**: Quickly find specific preserves by searching titles or categories

- **Sort**: Organize your collection by:
  - Date added (newest first)
  - Name (A-Z)
  - Category (Jam vs Jelly)
  - Total cooking time

- **Delete**: Remove entries you no longer need with confirmation dialog

- **Offline Support**: Access your preserve recipes even without internet connection (powered by Firestore offline persistence)

## Technology Stack

- **Language**: Java
- **Database**: Firebase Firestore (NoSQL)
- **UI**: Material Design 3 components
- **Architecture**: Repository pattern
- **Minimum SDK**: API 24 (Android 7.0)
- **Target SDK**: API 36 (Android 15)

## Project Structure

```
JessJamApp/
├── app/
│   ├── src/main/
│   │   ├── java/com/jessjamapp/app/
│   │   │   ├── MainActivity.java              # Main list screen
│   │   │   ├── AddEditRecipeActivity.java     # Add/Edit form
│   │   │   ├── RecipeDetailActivity.java      # Detail view
│   │   │   ├── Recipe.java                    # Data model
│   │   │   ├── RecipeRepository.java          # Firestore data operations
│   │   │   └── RecipeAdapter.java             # RecyclerView adapter
│   │   ├── res/
│   │   │   ├── layout/                        # XML layouts
│   │   │   ├── values/                        # Strings, colors, themes
│   │   │   └── mipmap-*/                      # App icons
│   │   └── AndroidManifest.xml
│   └── build.gradle
├── build.gradle
└── settings.gradle
```

## Setup Instructions

### Prerequisites

1. **Android Studio**: Download and install [Android Studio](https://developer.android.com/studio)
2. **JDK 8 or higher**: Ensure Java Development Kit is installed
3. **Firebase Account**: Create a free account at [Firebase Console](https://console.firebase.google.com)

### Firebase Configuration

1. **Create a Firebase Project**:
   - Go to [Firebase Console](https://console.firebase.goole.com)
   - Click "Add project"
   - Enter project name (e.g., "JessJamApp")
   - Follow the setup wizard

2. **Add Android App to Firebase**:
   - In your Firebase project, click "Add app" and select Android
   - Enter package name: `com.jessjamapp.app`
   - Enter app nickname (optional): "JessJamApp"
   - Click "Register app"

3. **Download Configuration File**:
   - Download the `google-services.json` file
   - Place it in the `JessJamApp/app/` directory

4. **Enable Firestore Database**:
   - In Firebase Console, go to "Firestore Database"
   - Click "Create database"
   - Choose "Start in test mode" (for development)
   - Click "Enable"

## Usage

### Adding a Jam/Jelly

1. Tap the floating action button (+ icon) on the main screen
2. Fill in the details:
   - Jam/Jelly title
   - Category (Jam, Jelly, etc.)
   - Ingredients (e.g., 4 cups crushed strawberries, 1 box pectin)
   - Instructions (including sterilization and processing steps)
   - Prep time
   - Cook time
   - Yield (e.g., 6 half-pint jars)
3. Tap "SAVE JAM/JELLY"

---

**Enjoy preserving with JessJamApp!** 🍓🍯
