# CookingApp

CookingApp is an Android recipe manager built with Kotlin and Jetpack Compose. It keeps ingredients, cuisines, cooking methods, and recipes locally on the device, and helps estimate recipe cost and nutrition from the ingredients used.

## Features

- Create, edit, and delete recipes.
- Store recipes with ingredients, quantities, units, cooking steps, cook time, servings, cuisine, method, and notes.
- Estimate calories, protein, carbohydrates, fat, and fibre from ingredient nutrition values.
- Override calculated nutrition values with values supplied for the finished recipe.
- Estimate recipe cost from ingredient pack price and pack weight.
- Maintain an ingredient library with pack details and nutrition-per-100-g values.
- Search recipes by name, cuisine, method, or ingredient.
- Filter recipes with required ingredients, a favourite filter, cuisine, and cooking method.
- Display recipes in List, Compact, or Details modes.
- Mark recipes as favourites and open them directly from the recipe list.
- Shake the phone while the Recipes screen is open to select a random matching recipe.
- Follow the system theme or choose light/dark mode, and customize the shake-to-cook setting.
- Store data locally with Room and keep settings with SharedPreferences.

## Screens

### Home

The Home screen is the app dashboard.

- Personalizes the welcome message with a user-entered name.
- Shows the total number of recipes.
- Shows the average recipe cook time.
- Shows the average cost of recipes with price information.
- Lists the five most frequently used ingredients in a bar chart.
- Provides switches for dark mode and shake-to-cook.

### Create & Edit

The Create & Edit screen has two sections:

**Recipes**

- Enter a recipe name, cuisine, cooking method, cook time, and serving count.
- Add existing ingredients or type a new ingredient name.
- Choose quantities using grams, kilograms, millilitres, litres, pounds, ounces, teaspoons, tablespoons, pinches, or units.
- Add, edit, reorder, and remove numbered cooking steps.
- Preview calculated nutrition and estimated price.
- Enter manual macro overrides when the final recipe nutrition differs from the calculated value.
- Add notes and save the recipe.
- Reopens an existing recipe in edit mode from the Recipes screen.

**Misc**

- Create and manage the ingredient library.
- Store ingredient notes, pack price, pack weight, and nutrition per 100 g.
- Fetch a first available macro set from Open Food Facts as a starting point.
- Search, edit, and delete ingredients, cuisines, and cooking methods.
- Configure the fat added per 100 g for a cooking method, which is included in estimated calories and fat.

> An ingredient that is used by a recipe cannot be deleted, protecting recipe data from accidental removal.

### Recipes

The Recipes screen is the browsing and detail view.

- Search across recipe names, cuisines, cooking methods, and ingredient names.
- Use recent searches as quick filter chips.
- Filter by favourites.
- Open advanced filters for required ingredients, cuisine, and cooking method.
- Switch between List, Compact, and Details layouts.
- Open a recipe to see:
  - Cuisine, cooking method, cook time, and servings
  - Ingredient quantities
  - Estimated or overridden nutrition
  - Estimated price
  - Numbered steps
  - Notes
- Favourite, edit, or delete a recipe from its detail menu.
- Optionally shake the device to open a random recipe from the current filtered results.

## Calculations

- Recipe macros are calculated from each ingredient's nutrition per 100 g and the converted ingredient weight.
- Supported quantities are converted to grams before macro and cost calculations.
- Estimated price is calculated from the ingredient's cost per gram.
- A cooking method can add extra fat per 100 g of recipe ingredients. This also adds 9 kcal per gram of added fat.
- Manual macro overrides replace calculated values in recipe details.

## Technology

- Kotlin
- Jetpack Compose and Material 3
- AndroidX Lifecycle and ViewModel
- Room with SQLite
- Kotlin coroutines and Flow
- SharedPreferences
- Open Food Facts API for optional ingredient nutrition lookup

## Requirements

- Android Studio with an SDK for `compileSdk 37`
- Android device or emulator running API 33 or higher
- Internet access for fetching ingredient macros from Open Food Facts

## Run the project

1. Open the project in Android Studio.
2. Sync the Gradle project.
3. Start an Android emulator or connect a device with API 33+
4. Run the `app` configuration.

To build from the command line:

```bash
./gradlew assembleDebug
```

The debug APK is written to:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Project structure

```text
app/src/main/java/com/example/cooking/
├── MainActivity.kt                 # App entry point and navigation
├── data/
│   ├── AppDatabase.kt              # Room database setup
│   ├── CookingDao.kt              # Database queries
│   ├── CookingViewModel.kt        # App state and operations
│   ├── dbEntities.kt              # Room entities
│   ├── Calculations.kt            # Unit, macro, and price calculations
│   └── FetchMacros.kt             # Open Food Facts nutrition lookup
├── screens/
│   ├── HomeScreen.kt              # Dashboard and settings
│   ├── CreateScreen.kt            # Recipe and data management
│   ├── IngredientsPage.kt         # Ingredient, cuisine, and method editor
│   └── ViewScreen.kt              # Recipe search and details
└── ui/theme/                       # Compose theme
```

## Data storage

Recipes and reference data are stored in a local Room database named `cooking_database`. Personal preferences, including the display name, dark mode setting, and shake-to-cook setting, are stored in SharedPreferences.
