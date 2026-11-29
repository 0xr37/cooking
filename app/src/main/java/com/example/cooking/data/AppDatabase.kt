package com.example.cooking.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
	entities = [
		Cuisine::class,
		CookingMethod::class,
		Shop::class,
		Ingredient::class,
		Recipe::class,
		RecipeStep::class,
		RecipeIngredient::class,
		IngredientShop::class
	],
	version = 3,
	exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

	abstract fun cookingDao(): CookingDao

	companion object {
		@Volatile
		private var instance: AppDatabase? = null

		// one database for the whole app
		fun getDatabase(context: Context): AppDatabase {
			return instance ?: synchronized(this) {
				instance ?: run{
					context.applicationContext.deleteDatabase("cooking_database")
				}

				Room.databaseBuilder(
					context.applicationContext,
					AppDatabase::class.java,
					"cooking_database"
				).fallbackToDestructiveMigration(dropAllTables = true).build().also { instance = it }
			}
		}
	}
}