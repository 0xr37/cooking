package com.example.cooking.data

import androidx.room.ColumnInfo
import com.example.cooking.screens.IngredientUnit

// each ingredient item added
data class IngredientItem(
	val name: String,
	val amount: String,
	val unit: IngredientUnit
)

// each step / instruction
data class StepItem(
	val id: Int,
	var text: String
)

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