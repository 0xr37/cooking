package com.example.cooking.data

import android.app.Application
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.example.cooking.screens.IngredientUnit
import com.example.cooking.screens.Ingredients
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CookingViewModel(application: Application) : AndroidViewModel(application) {
	private val db = AppDatabase.getDatabase(application)

	private val dao = db.cookingDao()

	var message by mutableStateOf<String?>(null)

	val ingredients: StateFlow<List<Ingredients>> = dao.getIngredients().map { ingredients ->
		ingredients.map {ingredient -> toIngredients(ingredient)}
	}.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

	val cuisines: StateFlow<List<Cuisine>> = dao.getCuisines()
		.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

	val methods: StateFlow<List<CookingMethod>> = dao.getMethods()
		.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

	// ============== ingredients ==============

	fun addIngredientByName(name: String){
		viewModelScope.launch {
			db.withTransaction {
				if (dao.findIngredientByName(name) == null){
					dao.insertIngredient(Ingredient(ingredientName = name))
				}
			}
		}
	}

	// addIngredient()

	fun saveIngredient(item: Ingredients){
		viewModelScope.launch {
			val saved = db.withTransaction {
				val sameName = dao.findIngredientByName(item.name)

				if (sameName != null && sameName != item.id){
					false
				} else {
					val entity = Ingredient(
						ingredientId = item.id,
						ingredientName = item.name,
						packPrice = item.packPrice,
						packGrams =  item.packGrams,
						notes = item.notes,
						caloriesPer100g = item.caloriesPer100g,
						proteinPer100g = item.proteinPer100g,
						carbsPer100g = item.carbsPer100g,
						fatPer100g = item.fatPer100g,
						fibrePer100g = item.fibrePer100g
					)

					val id = if (item.id == 0){
						dao.insertIngredient(entity).toInt()
					} else{
						dao.updateIngredient(entity)
					}

					true
				}
			}

			if (!saved) message = "${item.name} is already in the ingredients"
		}
	}

	fun deleteIngredient(item: Ingredients){
		viewModelScope.launch {
			dao.deleteIngredient(item.id)
		}

	}

	private fun toIngredients(ingredient: Ingredient) : Ingredients {
		return Ingredients(
			id = ingredient.ingredientId,
			name = ingredient.ingredientName,
			packPrice = ingredient.packPrice,
			packGrams = ingredient.packGrams,
			notes = ingredient.notes,
			caloriesPer100g = ingredient.caloriesPer100g,
			proteinPer100g = ingredient.proteinPer100g,
			carbsPer100g = ingredient.carbsPer100g,
			fatPer100g = ingredient.fatPer100g,
			fibrePer100g = ingredient.fibrePer100g
		)
	}

	// ============== cuisines ==============

	fun addCuisine (cuisine: Cuisine){
		viewModelScope.launch {
			db.withTransaction {
				if (dao.findCuisineByName(cuisine.cuisineName) == null){
					dao.insertCuisine(cuisine)
				}
			}
		}
	}

	// ============== recipes ==============

	fun saveRecipe(
		recipe: Recipe,
		cuisine: String,
		method: String,
		lines: List<IngredientItem>,
		steps: List<String>
	) {
		viewModelScope.launch {
			db.withTransaction {
				val cuisineId = if (cuisine.isEmpty()){
					null
				} else {
					dao.findCuisineByName(cuisine)
				}
				val methodId = dao.findMethodByName(cuisine)

				val savedRecipe = if (recipe.recipeId == 0) null else dao.getRecipe(recipe.recipeId)
				val newRecipe = recipe.copy(
					cuisineId = cuisineId,
					methodId = methodId,
					isFavourite = false
				)

				val recipeId = if (savedRecipe == null) {
					dao.insertRecipe(newRecipe).toInt()
				} else{
					dao.updateRecipe(newRecipe)
					newRecipe.recipeId
				}

				dao.deleteSteps(recipeId)
				val stepRows = steps
					.filter { it.isNotBlank() }
					.mapIndexed { index, text ->
						RecipeStep(recipeId = recipeId, stepNumber = index + 1, instruction = text)
					}
				dao.insertSteps(stepRows)

				dao.deleteLines(recipeId)
				dao.insertLines(buildLines(recipeId, lines))


				dao.insertRecipe(recipe).toInt()
			}

			message = "Recipe saved"
		}
	}

	fun showMessage(text: String){
		message = text
	}

	fun messageShown(){
		message = null
	}

	// one row for each ingredient, an ingredient listed twice is added together in grams
	private suspend fun buildLines(recipeId: Int, items: List<IngredientItem>): List<RecipeIngredient> {
		val rows = mutableListOf<RecipeIngredient>()

		for ((ingrName, amount, unit) in items) {
			val name = ingrName.trim()
			val ingredientId = dao.findIngredientByName(name)
				?: dao.insertIngredient(Ingredient(ingredientName = name)).toInt()
			val quantity = amount.toNumber() ?: 0f
			val grams = gramsFor(quantity, unit)

			val sameIndex = rows.indexOfFirst { it.ingredientId == ingredientId }
			if (sameIndex == -1) {
				rows.add(RecipeIngredient(recipeId, ingredientId, quantity, unit.symbol, grams))
			} else {
				val total = rows[sameIndex].grams + grams
				rows[sameIndex] = RecipeIngredient(recipeId, ingredientId, total, IngredientUnit.G.symbol, total)
			}
		}
		return rows
	}
}