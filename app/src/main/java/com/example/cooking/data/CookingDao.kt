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

	@Update
	suspend fun updateCuisine(cuisine: Cuisine)

	@Query("DELETE FROM cuisine WHERe cuisine_id = :cuisineId")
	suspend fun deleteCuisine(cuisineId: Int)

	// methods

	@Query("SELECT method_id FROM cooking_method WHERE method_name = :name")
	suspend fun findMethodByName(name: String): Int?

	@Insert
	suspend fun insertMethod(method: CookingMethod): Long

	@Update
	suspend fun updateMethod(method: CookingMethod)

	@Query("DELETE FROM cooking_method WHERE method_id = :methodId")
	suspend fun deleteMethod(methodId: Int)

	// recipe

	@Insert
	suspend fun insertRecipe(recipe: Recipe): Long

	@Query("SELECT * FROM recipe WHERE recipe_id = :recipeId")
	suspend fun getRecipe(recipeId: Int): Recipe?

	@Update
	suspend fun updateRecipe(recipe: Recipe)

	@Query("DELETE FROM recipe WHERE recipe_id = :recipeId")
	suspend fun deleteRecipe(recipeId: Int)

	@Query(
		"""
		SELECT recipe.*, cuisine.cuisine_name, cooking_method.method_name, cooking_method.fat_added_per_100g
		FROM recipe
		LEFT JOIN cuisine ON cuisine.cuisine_id = recipe.cuisine_id
		LEFT JOIN cooking_method ON cooking_method.method_id = recipe.method_id
		ORDER BY recipe.recipe_name COLLATE NOCASE
		"""
	)
	fun getRecipeRows(): Flow<List<RecipeRow>>

	@Query(
		"""
        SELECT ri.recipe_id, ri.ingredient_id, i.ingredient_name, ri.quantity, ri.unit, ri.grams,
				i.calories_per_100g, i.protein_per_100g, i.carbs_per_100g, i.fat_per_100g, i.fibre_per_100g,
				CASE WHEN i.pack_price IS NOT NULL AND i.pack_grams > 0
					THEN i.pack_price / i.pack_grams END AS cost_per_gram
		FROM recipe_ingredient ri
		JOIN ingredient i ON i.ingredient_id = ri.ingredient_id
		ORDER BY ri.rowid
		"""
	)
	fun getLineRows(): Flow<List<LineRow>>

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

	// misc

	@Query(
		"""
		SELECT i.ingredient_name AS name, COUNT(DISTINCT ri.recipe_id) AS count
		FROM recipe_ingredient ri
		JOIN ingredient i ON i.ingredient_id = ri.ingredient_id
		GROUP BY i.ingredient_id
		ORDER BY count DESC
		LIMIT 5
		"""
	)
	fun getTopIngredients(): Flow<List<TopIngredient>>

	@Query("UPDATE recipe SET is_favourite = :favourite WHERE recipe_id = :recipeId")
	suspend fun setFavourite(recipeId: Int, favourite: Boolean)
}