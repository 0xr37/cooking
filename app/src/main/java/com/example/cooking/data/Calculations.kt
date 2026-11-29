package com.example.cooking.data

import com.example.cooking.screens.IngredientUnit
import com.example.cooking.screens.Ingredients
import kotlin.math.roundToInt


// convert any unit to grams
fun gramsFor(amount: Float, unit: IngredientUnit): Float {
	return when (unit) {
		IngredientUnit.G -> amount
		IngredientUnit.KG -> amount * 1000f
		IngredientUnit.ML -> amount
		IngredientUnit.LTR -> amount * 1000f
		IngredientUnit.LB -> amount * 453.6f
		IngredientUnit.OZ -> amount * 28.35f
		IngredientUnit.TSP -> amount * 5f
		IngredientUnit.TBSP -> amount * 15f
		IngredientUnit.PINCH -> amount * 0.5f
		IngredientUnit.UNITS -> amount * 50f // change later to represent arbitrary number
	}
}

fun String.toNumber(): Float? = replace(',', '.').trim().toFloatOrNull()


fun lineNumbers(ingredients: List<IngredientItem>, allIngredients: List<Ingredients>): List<LineNumbers> {
	val numbers = mutableListOf<LineNumbers>()

	for ((name, amount, unit) in ingredients) {
		val ingredient = allIngredients.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: continue

		val price = ingredient.packPrice
		val packGrams = ingredient.packGrams
		val costPerGram = if (price != null && packGrams != null && packGrams > 0f){
			price / packGrams
		} else{
			0f
		}

		numbers.add(
			LineNumbers(
				grams = gramsFor(amount.toNumber() ?: 0f, unit),
				per100g = Macros(
					ingredient.caloriesPer100g,
					ingredient.proteinPer100g,
					ingredient.carbsPer100g,
					ingredient.fatPer100g,
					ingredient.fibrePer100g
				),
				costPerGram = costPerGram
			)
		)
	}
	return numbers
}

fun roundNumber(value: Float): String {
	val rounded = (value * 10).roundToInt() / 10f

	return if (rounded == rounded.toInt().toFloat()){
		rounded.toInt().toString()
	} else{
		rounded.toString()
	}

}

fun calculateMacros(lines: List<LineNumbers>, fatAdded: Float): Macros {
	var calories = 0f
	var protein = 0f
	var carbs = 0f
	var fat = 0f
	var fibre = 0f
	var totalGrams = 0f

	for ((grams, per100g) in lines) {
		val hundreds = grams / 100f // how many of 100 g this line has
		calories += per100g.calories * hundreds
		protein += per100g.protein * hundreds
		carbs += per100g.carbs * hundreds
		fat += per100g.fat * hundreds
		fibre += per100g.fibre * hundreds
		totalGrams += grams
	}

	val fatAdded = totalGrams / 100f * fatAdded // based on cooking method
	return Macros(
		calories = calories + fatAdded * 9f, // 1 g of fat is 9 kcal
		protein = protein,
		carbs = carbs,
		fat = fat + fatAdded,
		fibre = fibre
	)
}

fun LineRow.toNumbers() = LineNumbers(
	grams = grams,
	per100g = Macros(caloriesPer100g, proteinPer100g, carbsPer100g, fatPer100g, fibrePer100g),
	costPerGram = costPerGram ?: 0f
)

fun calculatePrice(lines: List<LineNumbers>): Float {
	var price = 0f
	for (line in lines) {
		price += line.grams * line.costPerGram
	}
	return price
}