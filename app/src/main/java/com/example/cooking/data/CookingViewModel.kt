package com.example.cooking.data

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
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

	val methods: StateFlow<List<CookingMethod>> = dao.getMethods()
		.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

	fun addIngredientByName(name: String){
		viewModelScope.launch {
			db.withTransaction {
				if (dao.findIngredientByName(name) == null){
					dao.insertIngredient(Ingredient(ingredientName = name))
				}
			}
		}
	}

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

	fun showMessage(text: String){
		message = text
	}

	fun messageShown(){
		message = null
	}
}