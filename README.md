# Fridge2Fork

Fridge2Fork is an Android application that allows users to discover recipes based on ingredients they already have. The app focuses on reducing food waste while providing convenient and dietary-compliant meal options.

## Features

* User authentication (Register/Login) using Room Database
* Ingredient-based recipe search
* Halal filter to exclude pork, alcohol, and related ingredients
* Detailed recipe view including steps and nutritional information
* Save recipes locally for offline access
* Clean and simple user interface

## Tech Stack

* Kotlin (Android Development)
* Room Database (Local storage)
* RecyclerView
* JSON dataset for recipes
* Material Design components

## Project Structure

* Activities: MainActivity, RegisterActivity, RecipeSearchActivity, RecipeDetailActivity
* Adapter: RecipeAdapter
* Database: AppDatabase, UserDao, SavedRecipeDao
* Models: User, Recipe, SavedRecipe
* Assets: recipes.json

## How It Works

1. User registers or logs in
2. Inputs available ingredients
3. App filters recipes from local dataset
4. Applies halal restrictions
5. Displays matching recipes with details
6. Users can save recipes for later use

## Purpose

* Help users cook with available ingredients
* Reduce food waste
* Provide halal-compliant recipe suggestions

## Future Improvements

* Integration with live recipe APIs
* Image recognition for ingredient detection
* Cloud sync for saved recipes
* AI-based personalized recommendations
