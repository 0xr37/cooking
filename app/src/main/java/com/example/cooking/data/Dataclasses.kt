package com.example.cooking.data

import com.example.cooking.screens.IngredientUnit

data class IngredientItem(
	val name: String,
	val amount: String,
	val unit: IngredientUnit
)

data class StepItem(
	val id: Int,
	var text: String
)

//data class Recipe(
//	val recipeId: Int = 0,
//	val recipeName: String,
//	val cuisineId: Int? = null,
//	val methodId: Int? = null,
//	val cookTimeMinutes: Int = 0,
//	val servings: Int = 1,
//	val notes: String? = null,
//	val isFavourite: Boolean = false,
//	val overrideCalories: Float? = null,
//	val overrideProtein: Float? = null,
//	val overrideCarbs: Float? = null,
//	val overrideFat: Float? = null,
//	val overrideFibre: Float? = null
//)

// info about recipe
data class LineNumbers(
	val grams: Float,
	val per100g: Macros,
	val costPerGram: Float
)

data class Macros(
	val calories: Float = 0f,
	val protein: Float = 0f,
	val carbs: Float = 0f,
	val fat: Float = 0f,
	val fibre: Float = 0f
)