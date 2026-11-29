package com.example.cooking.data

import android.app.Application
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.withTransaction
import com.example.cooking.screens.IngredientUnit
import com.example.cooking.screens.Ingredients
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.collections.map

class CookingViewModel(application: Application) : AndroidViewModel(application) {
	private val db = AppDatabase.getDatabase(application)

	private val dao = db.cookingDao()

	var message by mutableStateOf<String?>(null)
	var searchText by mutableStateOf("")
	var onlyFavourites by mutableStateOf(false)

	// recipe search filters
	var requiredIngredients by mutableStateOf<Set<String>>(emptySet())
	var selectedCuisine by mutableStateOf<String?>(null)
	var selectedMethod by mutableStateOf<String?>(null)

	// recent search queries
	var lastSearches by mutableStateOf<List<String>>(emptyList())
		private set

	fun rememberSearch() {
		val query = searchText.trim()
		if (query.isBlank()) return

		lastSearches = (listOf(query) + lastSearches.filterNot {
			it.equals(query, ignoreCase = true)
		}).take(4)
	}

	// shake to cook setting, saved in the same prefs file as dark mode
	private val prefs = application.getSharedPreferences("cooking_settings", 0)
	var shakeToCook by mutableStateOf(prefs.getBoolean("shake_to_cook", true))
		private set

	fun changeShakeToCook(on: Boolean) {
		shakeToCook = on
		prefs.edit { putBoolean("shake_to_cook", on) }
	}

	val ingredients: StateFlow<List<Ingredients>> = dao.getIngredients().map { ingredients ->
		ingredients.map {ingredient -> toIngredients(ingredient)}
	}.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

	val cuisines: StateFlow<List<Cuisine>> = dao.getCuisines()
		.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

	val methods: StateFlow<List<CookingMethod>> = dao.getMethods()
		.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

	var editingRecipeId by mutableStateOf<Int?>(null)

	val topIngredients: StateFlow<List<TopIngredient>> = dao.getTopIngredients()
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

	fun saveCuisine(
		onSave: (Boolean) -> Unit,
		cuisine: Cuisine
	){
		viewModelScope.launch {
			val saved = db.withTransaction {
				val sameId = dao.findCuisineByName(cuisine.cuisineName.trim())
				if (sameId != null && sameId != cuisine.cuisineId){
					false
				} else{
					if (cuisine.cuisineId == 0){
						dao.insertCuisine(cuisine.copy(cuisineName = cuisine.cuisineName.trim()))
					} else {
						dao.updateCuisine(cuisine.copy(cuisineName = cuisine.cuisineName.trim()))
					}
					true
				}
			}
			onSave(saved)
		}
	}

	fun deleteCuisine(cuisine: Cuisine){
		viewModelScope.launch{
			db.withTransaction {
				dao.deleteCuisine(cuisine.cuisineId)
				message = "Cuisine deleted"
			}
		}
	}

	// ============== methods ==============

	fun saveMethod(
		onSave: (Boolean) -> Unit,
		method: CookingMethod
	) {
		viewModelScope.launch {
			val saved = db.withTransaction {
				val sameId = dao.findMethodByName(method.methodName.trim())
				if (sameId != null && sameId != method.methodId) {
					false
				} else {
					if (method.methodId == 0) {
						dao.insertMethod(method.copy(methodName = method.methodName.trim()))
					} else {
						dao.updateMethod(method.copy(methodName = method.methodName.trim()))
					}
					true
				}
			}
			onSave(saved)
		}
	}

	fun deleteMethod(method: CookingMethod) {
		viewModelScope.launch {
			dao.deleteMethod(method.methodId)
			message = "Cooking method deleted"
		}
	}

	// ============== recipes ==============

	fun deleteRecipe(recipeId: Int) {
		viewModelScope.launch {
			dao.deleteRecipe(recipeId)
			message = "Recipe deleted"
		}
	}

	fun saveRecipe(
		recipe: Recipe,
		cuisine: String,
		method: String,
		lines: List<IngredientItem>,
		steps: List<String>
	) {
		viewModelScope.launch {
			db.withTransaction {
				val cuisineName = cuisine.trim()
				val methodName = method.trim()

				val cuisineId = if (cuisineName.isEmpty()) {
					null
				} else {
					dao.findCuisineByName(cuisineName)
						?: dao.insertCuisine(Cuisine(cuisineName = cuisineName)).toInt()
				}

				val methodId = if (methodName.isEmpty()) {
					null
				} else {
					dao.findMethodByName(methodName)
						?: dao.insertMethod(CookingMethod(methodName = methodName, fatAdded = 0f)).toInt()
				}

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
			}

			message = "Recipe saved"
		}
	}

	val recipes: StateFlow<List<RecipeDetails>> =
		combine(dao.getRecipeRows(), dao.getLineRows(), dao.getSteps()) { rows, lines, steps ->
			rows.map { row ->
				val id = row.recipe.recipeId
				val recipeLines = lines.filter { it.recipeId == id }
				val numbers = recipeLines.map { it.toNumbers() }

				RecipeDetails(
					recipe = row.recipe,
					cuisine = row.cuisineName,
					method = row.methodName,
					lines = recipeLines,
					steps = steps.filter { it.recipeId == id }.map { it.instruction },
					calculated = calculateMacros(numbers, row.fatAddedPer100g ?: 0f),
					price = calculatePrice(numbers)
				)
			}
		}.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())



	fun showMessage(text: String){
		message = text
	}

	fun messageShown(){
		message = null
	}

	fun startEditing(recipeId: Int) {
		editingRecipeId = recipeId
	}

	fun toggleFavourite(recipe: Recipe) {
		viewModelScope.launch {
			dao.setFavourite(recipe.recipeId, !recipe.isFavourite)
		}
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
				rows[sameIndex] = RecipeIngredient(recipeId, ingredientId, total, unit.symbol, total)
			}
		}
		return rows
	}
}

class RecipeDetails(
	val recipe: Recipe,
	val cuisine: String?,
	val method: String?,
	val lines: List<LineRow>,
	val steps: List<String>,
	val calculated: Macros,
	val price: Float
)

data class RecipeRow(
	@Embedded val recipe: Recipe,
	@ColumnInfo(name = "cuisine_name") val cuisineName: String?,
	@ColumnInfo(name = "method_name") val methodName: String?,
	@ColumnInfo(name = "fat_added_per_100g") val fatAddedPer100g: Float?
)

// one ingredient line of a recipe with the ingredient's macros and its cheapest cost per gram
data class LineRow(
	@ColumnInfo(name = "recipe_id") val recipeId: Int,
	@ColumnInfo(name = "ingredient_id") val ingredientId: Int,
	@ColumnInfo(name = "ingredient_name") val name: String,
	val quantity: Float,
	val unit: String,
	val grams: Float,
	@ColumnInfo(name = "calories_per_100g") val caloriesPer100g: Float,
	@ColumnInfo(name = "protein_per_100g") val proteinPer100g: Float,
	@ColumnInfo(name = "carbs_per_100g") val carbsPer100g: Float,
	@ColumnInfo(name = "fat_per_100g") val fatPer100g: Float,
	@ColumnInfo(name = "fibre_per_100g") val fibrePer100g: Float,
	@ColumnInfo(name = "cost_per_gram") val costPerGram: Float?
)

data class TopIngredient(
	@ColumnInfo(name = "name") val name: String,
	@ColumnInfo(name = "count") val count: Int
)