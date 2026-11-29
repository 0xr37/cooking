package com.example.cooking.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CookingDao {
	// ingredients
	@Query("SELECT * FROM ingredient ORDER BY ingredient_name")
	fun getIngredients(): Flow<List<Ingredient>>

	@Query("SELECT ingredient_id FROM ingredient WHERE ingredient_name = :name")
	suspend fun findIngredientByName(name: String): Int?

	@Insert
	suspend fun insertIngredient(ingredient: Ingredient): Long

	@Update
	suspend fun updateIngredient(ingredient: Ingredient)

	@Query("DELETE FROM ingredient WHERE ingredient_id = :ingredientId")
	suspend fun deleteIngredient(ingredientId: Int)

	// cuisines

	@Query("SELECT * FROM cuisine ORDER BY cuisine_name")
	fun getCuisines(): Flow<List<Cuisine>>

	@Query("SELECT cuisine_id FROM cuisine WHERE cuisine_name = :name")
	suspend fun findCuisineByName(name: String): Int?

	@Insert
	suspend fun insertCuisine(cuisine: Cuisine): Long

	// methods

	@Query("SELECT method_id FROM cooking_method WHERE method_name = :name")
	suspend fun findMethodByName(name: String): Int?

	// recipe

	@Insert
	suspend fun insertRecipe(recipe: Recipe): Long

	@Query("SELECT * FROM recipe WHERE recipe_id = :recipeId")
	suspend fun getRecipe(recipeId: Int): Recipe?

	@Update
	suspend fun updateRecipe(recipe: Recipe)

	// steps

	@Query("SELECT * FROM recipe_step ORDER BY recipe_id, step_number")
	fun getSteps(): Flow<List<RecipeStep>>

	@Insert
	suspend fun insertSteps(steps: List<RecipeStep>)

	@Insert
	suspend fun insertLines(lines: List<RecipeIngredient>)

	@Query("DELETE FROM recipe_step WHERE recipe_id = :recipeId")
	suspend fun deleteSteps(recipeId: Int)

	@Query("DELETE FROM recipe_ingredient WHERE recipe_id = :recipeId")
	suspend fun deleteLines(recipeId: Int)

	@Query("SELECT * FROM cooking_method ORDER BY method_id")
	fun getMethods(): Flow<List<CookingMethod>>
}