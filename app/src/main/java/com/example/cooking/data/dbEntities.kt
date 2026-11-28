package com.example.cooking.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

// names are saved with NOCASE so "chicken" and "Chicken" count as the same name

@Entity(tableName = "cuisine")
data class Cuisine(
	@PrimaryKey(autoGenerate = true)
	@ColumnInfo(name = "cuisine_id") val cuisineId: Int = 0,
	@ColumnInfo(name = "cuisine_name", collate = ColumnInfo.NOCASE) val cuisineName: String
)

@Entity(tableName = "cooking_method")
data class CookingMethod(
	@PrimaryKey(autoGenerate = true)
	@ColumnInfo(name = "method_id") val methodId: Int = 0,
	@ColumnInfo(name = "method_name") val methodName: String,
	@ColumnInfo(name = "fat_added_per_100g") val fatAdded: Float
)

@Entity(tableName = "shop")
data class Shop(
	@PrimaryKey(autoGenerate = true)
	@ColumnInfo(name = "shop_id") val shopId: Int = 0,
	@ColumnInfo(name = "shop_name", collate = ColumnInfo.NOCASE) val shopName: String
)

// all nutrition values are per 100 g, the price lives in IngredientShop
@Entity(tableName = "ingredient")
data class Ingredient(
	@PrimaryKey(autoGenerate = true)
	@ColumnInfo(name = "ingredient_id") val ingredientId: Int = 0,
	@ColumnInfo(name = "ingredient_name", collate = ColumnInfo.NOCASE) val ingredientName: String,
	val notes: String? = null,
	@ColumnInfo(name = "calories_per_100g") val caloriesPer100g: Float = 0f,
	@ColumnInfo(name = "protein_per_100g") val proteinPer100g: Float = 0f,
	@ColumnInfo(name = "carbs_per_100g") val carbsPer100g: Float = 0f,
	@ColumnInfo(name = "fat_per_100g") val fatPer100g: Float = 0f,
	@ColumnInfo(name = "fibre_per_100g") val fibrePer100g: Float = 0f
)

// deleting a cuisine or a method keeps the recipe and instead sets the field to null
// the override columns stays null unless the user types their own macros
@Entity(
	tableName = "recipe",
	foreignKeys = [
		ForeignKey(
			entity = Cuisine::class,
			parentColumns = ["cuisine_id"],
			childColumns = ["cuisine_id"],
			onDelete = ForeignKey.SET_NULL
		),
		ForeignKey(
			entity = CookingMethod::class,
			parentColumns = ["method_id"],
			childColumns = ["method_id"],
			onDelete = ForeignKey.SET_NULL
		)
	]
)
data class Recipes(
	@PrimaryKey(autoGenerate = true)
	@ColumnInfo(name = "recipe_id") val recipeId: Int = 0,
	@ColumnInfo(name = "recipe_name") val recipeName: String,
	@ColumnInfo(name = "cuisine_id") val cuisineId: Int? = null,
	@ColumnInfo(name = "method_id") val methodId: Int? = null,
	@ColumnInfo(name = "cook_time_minutes") val cookTimeMinutes: Int = 0,
	val servings: Int = 1,
	val notes: String? = null,
	@ColumnInfo(name = "is_favourite") val isFavourite: Boolean = false,
	@ColumnInfo(name = "override_calories") val overrideCalories: Float? = null,
	@ColumnInfo(name = "override_protein") val overrideProtein: Float? = null,
	@ColumnInfo(name = "override_carbs") val overrideCarbs: Float? = null,
	@ColumnInfo(name = "override_fat") val overrideFat: Float? = null,
	@ColumnInfo(name = "override_fibre") val overrideFibre: Float? = null
)

// deleting a recipe deletes its steps
@Entity(
	tableName = "recipe_step",
	foreignKeys = [
		ForeignKey(
			entity = Recipe::class,
			parentColumns = ["recipe_id"],
			childColumns = ["recipe_id"],
			onDelete = ForeignKey.CASCADE
		)
	]
)
data class RecipeStep(
	@PrimaryKey(autoGenerate = true)
	@ColumnInfo(name = "step_id") val stepId: Int = 0,
	@ColumnInfo(name = "recipe_id") val recipeId: Int,
	@ColumnInfo(name = "step_number") val stepNumber: Int,
	val instruction: String
)

// sits between recipe and ingredient and holds the amount
// deleting a recipe deletes its lines, an ingredient used in a recipe can't be deleted
@Entity(
	tableName = "recipe_ingredient",
	primaryKeys = ["recipe_id", "ingredient_id"],
	foreignKeys = [
		ForeignKey(
			entity = Recipe::class,
			parentColumns = ["recipe_id"],
			childColumns = ["recipe_id"],
			onDelete = ForeignKey.CASCADE
		),
		ForeignKey(
			entity = Ingredient::class,
			parentColumns = ["ingredient_id"],
			childColumns = ["ingredient_id"],
			onDelete = ForeignKey.RESTRICT
		)
	]
)
data class RecipeIngredient(
	@ColumnInfo(name = "recipe_id") val recipeId: Int,
	@ColumnInfo(name = "ingredient_id") val ingredientId: Int,
	val quantity: Float,
	val unit: String,
	val grams: Float
)

// which shops sell an ingredient and what a pack costs there (prices differ between shops)
@Entity(
	tableName = "ingredient_shop",
	primaryKeys = ["ingredient_id", "shop_id"],
	foreignKeys = [
		ForeignKey(
			entity = Ingredient::class,
			parentColumns = ["ingredient_id"],
			childColumns = ["ingredient_id"],
			onDelete = ForeignKey.CASCADE
		),
		ForeignKey(
			entity = Shop::class,
			parentColumns = ["shop_id"],
			childColumns = ["shop_id"],
			onDelete = ForeignKey.CASCADE
		)
	]
)
data class IngredientShop(
	@ColumnInfo(name = "ingredient_id") val ingredientId: Int,
	@ColumnInfo(name = "shop_id") val shopId: Int,
	@ColumnInfo(name = "pack_price") val packPrice: Float? = null,
	@ColumnInfo(name = "pack_grams") val packGrams: Float? = null
)