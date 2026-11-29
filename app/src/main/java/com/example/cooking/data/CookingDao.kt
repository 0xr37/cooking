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

	@Query("SELECT * FROM cooking_method ORDER BY method_id")
	fun getMethods(): Flow<List<CookingMethod>>
}