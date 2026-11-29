package com.example.cooking.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.cooking.R
import com.example.cooking.data.CookingMethod
import com.example.cooking.data.Cuisine
import com.example.cooking.data.fetchMacros
import kotlinx.coroutines.launch

// one ingredient, all nutrition values are per 100 g
data class Ingredients(
	val id: Int = 0,
	val name: String,
	val packPrice: Float? = null,
	val packGrams: Float? = null,
	val notes: String? = null,
	val caloriesPer100g: Float = 0f,
	val proteinPer100g: Float = 0f,
	val carbsPer100g: Float = 0f,
	val fatPer100g: Float = 0f,
	val fibrePer100g: Float = 0f,
	val shops: List<String> = emptyList()
)

// next free id for a new ingredient
fun List<Ingredients>.nextId(): Int = (maxOfOrNull { it.id } ?: 0) + 1

// 3.0 becomes "3", 3.4 stays "3.4"
private fun formatNumber(value: Float): String = value.toString().removeSuffix(".0")

class IngredientFormState {
	var editingId by mutableStateOf<Int?>(null) // null means a new ingredient
	var name by mutableStateOf("")
	var notes by mutableStateOf("")
	var packPrice by mutableStateOf("")
	var packGrams by mutableStateOf("")
	var calories by mutableStateOf("")
	var protein by mutableStateOf("")
	var carbs by mutableStateOf("")
	var fat by mutableStateOf("")
	var fibre by mutableStateOf("")
	var shopInput by mutableStateOf("")
	val shops = mutableStateListOf<String>()

	fun clear() {
		editingId = null
		name = ""
		notes = ""
		packPrice = ""
		packGrams = ""
		calories = ""
		protein = ""
		carbs = ""
		fat = ""
		fibre = ""
		shopInput = ""
		shops.clear()
	}

	// fill the form with an existing ingredient so it can be edited
	fun load(ingredient: Ingredients) {
		editingId = ingredient.id
		name = ingredient.name
		notes = ingredient.notes ?: ""
		packPrice = ingredient.packPrice?.let { formatNumber(it) } ?: ""
		packGrams = ingredient.packGrams?.let { formatNumber(it) } ?: ""
		calories = formatNumber(ingredient.caloriesPer100g)
		protein = formatNumber(ingredient.proteinPer100g)
		carbs = formatNumber(ingredient.carbsPer100g)
		fat = formatNumber(ingredient.fatPer100g)
		fibre = formatNumber(ingredient.fibrePer100g)
		shopInput = ""
		shops.clear()
		shops.addAll(ingredient.shops)
	}

	fun toIngredient() = Ingredients(
		id = editingId ?: 0,
		name = name.trim(),
		packPrice = packPrice.toFloatOrNull(),
		packGrams = packGrams.toFloatOrNull(),
		notes = notes.ifBlank { null },
		caloriesPer100g = calories.toFloatOrNull() ?: 0f,
		proteinPer100g = protein.toFloatOrNull() ?: 0f,
		carbsPer100g = carbs.toFloatOrNull() ?: 0f,
		fatPer100g = fat.toFloatOrNull() ?: 0f,
		fibrePer100g = fibre.toFloatOrNull() ?: 0f,
		shops = shops.toList()
	)
}

@Composable
fun IngredientsPage(
	ingredients: List<Ingredients>, // shared with the recipes tab
	cuisines: List<Cuisine>,
	methods: List<CookingMethod>,
	onSaveIngredients: (Ingredients) -> Unit,
	onDeleteIngredient: (Ingredients) -> Unit,
	onSaveCuisine: (Cuisine) -> Unit,
	onDeleteCuisine: (Cuisine) -> Unit,
	onSaveMethod: (CookingMethod) -> Unit,
	onDeleteMethod: (CookingMethod) -> Unit,
	onMessage: (String) -> Unit,
	modifier: Modifier = Modifier
) {
	var showForm by remember { mutableStateOf(false) }
	var searchText by remember { mutableStateOf("") }
	val form = remember { IngredientFormState() }

	var cuisineEdit by remember { mutableStateOf<Cuisine?>(null) }
	var cuisineName by remember { mutableStateOf("") }
	var methodEdit by remember { mutableStateOf<CookingMethod?>(null) }
	var methodName by remember { mutableStateOf("") }
	var methodFat by remember { mutableStateOf("") }

	val context = LocalContext.current
	var fetching by remember { mutableStateOf(false) } // true while the macros are being fetched

	val listState = rememberLazyListState()
	val scope = rememberCoroutineScope()


	val query = searchText.trim()
	val shownIngredients = ingredients.filter {
		it.name.contains(query, ignoreCase = true)
	}
	val shownCuisines = cuisines.filter{
		it.cuisineName.contains(query, ignoreCase = true)
	}
	val shownMethods = methods.filter{
		it.methodName.contains(query, ignoreCase = true)
	}

	Box(modifier = modifier.fillMaxSize()) {
		LazyColumn(
			state = listState,
			modifier = Modifier.fillMaxSize(),
			// same side padding and top gap as the recipes tab
			// extra bottom padding so the button does not cover the last row
			contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 88.dp),
			verticalArrangement = Arrangement.spacedBy(12.dp)
		) {
			if (showForm) {
				item(key = "form") {
					EditingSection(
						form = form,
						fetching = fetching,
						onFetchMacros = {
							scope.launch {
								fetching = true
								val macros = fetchMacros(form.name.trim())
								fetching = false

								if (macros == null) {
									onMessage(context.getString(R.string.cant_fetch_macros))
								} else {
									// fill the macro fields, the user can still change them before saving
									form.calories = formatNumber(macros.calories)
									form.protein = formatNumber(macros.protein)
									form.carbs = formatNumber(macros.carbs)
									form.fat = formatNumber(macros.fat)
									form.fibre = formatNumber(macros.fibre)
								}
							}
						},
						onSave = {
							val saved = form.toIngredient()
							onSaveIngredients(saved)
							if (form.editingId == null) {
								showForm = false
							}
							form.clear()
						},
						onCancel = {
							form.clear()
							showForm = false
						}
					)
				}

				item(key = "divider") {
					HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
				}
			}

			if (cuisineEdit != null) {
				item(key = "cuisine_edit") {
					SimpleTextEdit(
						label = "Cuisine",
						value = cuisineName,
						onValueChange = { cuisineName = it },
						onSave = {
							onSaveCuisine(cuisineEdit!!.copy( // treat cuisine as non-null
								cuisineName = cuisineName.trim())
							)
							cuisineEdit = null
							cuisineName = ""
							onMessage("Cuisine saved")
						},
						onCancel = {
							cuisineEdit = null
							cuisineName = ""
						}
					)
				}
			}

			if (methodEdit != null) {
				item(key = "method_edit") {
					MethodEdit(
						name = methodName,
						onNameChange = { methodName = it },
						fat = methodFat,
						onFatChange = { methodFat = it },
						onSave = {
							onSaveMethod(methodEdit!!.copy(
								methodName = methodName.trim(),
								fatAdded = methodFat.replace(',', '.').toFloatOrNull() ?: 0f
							))
							methodEdit = null
							methodName = ""
							methodFat = ""
							onMessage("Method saved")
						},
						onCancel = {
							methodEdit = null
							methodName = ""
							methodFat = ""
						}
					)
				}
			}



			item(key = "search") {
				SearchField(
					value = searchText,
					onValueChange = { searchText = it }
				)
			}

			if (shownIngredients.isEmpty()) {
				item(key = "empty") {
					Text(
						text = "No ingredients found",
						color = MaterialTheme.colorScheme.onSurfaceVariant,
						modifier = Modifier.padding(8.dp)
					)
				}
			}

			items(shownIngredients, key = { it.id }) { ingredient ->
				IngredientsRow(
					ingredient = ingredient,
					onEdit = {
						form.load(ingredient)
						showForm = true
						scope.launch { listState.animateScrollToItem(0) } // go up to the form
					},
					onDelete = {
						onDeleteIngredient(ingredient)
						if (form.editingId == ingredient.id) {
							form.clear()
						}
					},
					modifier = Modifier.animateItem()
				)
			}


			item(key = "cuisine_divider") {
				HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
			}
			item(key = "cuisine_title") {
				Text("Cuisines", style = MaterialTheme.typography.titleMedium)
			}

			items(shownCuisines, key = { "cuisine_${it.cuisineId}" }) { cuisine ->
				CuisineRow(
					name = cuisine.cuisineName,
					onEdit = {
						methodEdit = null
						cuisineEdit = cuisine
						cuisineName = cuisine.cuisineName
						scope.launch { listState.animateScrollToItem(0) }
					},
					onDelete = { onDeleteCuisine(cuisine) }
				)
			}

			item(key = "method_divider") {
				HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
			}
			item(key = "method_title") {
				Text("Cooking methods", style = MaterialTheme.typography.titleMedium)
			}

			items(shownMethods, key = { "method_${it.methodId}" }) { method ->
				MethodRow(
					method = method,
					onEdit = {
						cuisineEdit = null
						methodEdit = method
						methodName = method.methodName
						methodFat = formatNumber(method.fatAdded)
						scope.launch { listState.animateScrollToItem(0) }
					},
					onDelete = { onDeleteMethod(method) }
				)
			}

		}

		FloatingActionButton(
			onClick = { showForm = !showForm },
			modifier = Modifier
				.align(Alignment.BottomEnd)
				.padding(16.dp)
		) {
			Icon(
				painterResource(R.drawable.edit),
				modifier = Modifier.size(40.dp),
				contentDescription = "Toggle add/edit"
			)
		}
	}
}



@Composable
private fun CuisineRow(
	name: String,
	onEdit: () -> Unit,
	onDelete: () -> Unit
) {
	var expanded by remember { mutableStateOf(false) }
	Surface(
		modifier = Modifier.fillMaxWidth().animateContentSize(),
		color = MaterialTheme.colorScheme.surfaceContainer,
		shape = RoundedCornerShape(20.dp),
		shadowElevation = 1.dp
	) {
		Column {
			Row(
				modifier = Modifier.fillMaxWidth().height(56.dp)
					.clickable { expanded = !expanded }
					.padding(horizontal = 16.dp),
				verticalAlignment = Alignment.CenterVertically)
			{
				Text(name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
				Icon(painterResource(R.drawable.down_arrow), contentDescription = if (expanded) "Collapse" else "Expand", modifier = Modifier.size(20.dp))
			}
			if (expanded) SimpleRowButtons(onEdit, onDelete)
		}
	}
}

@Composable
private fun MethodRow(
	method: CookingMethod,
	onEdit: () -> Unit,
	onDelete: () -> Unit
) {
	var expanded by remember { mutableStateOf(false) }
	Surface(modifier = Modifier.fillMaxWidth().animateContentSize(), color = MaterialTheme.colorScheme.surfaceContainer, shape = RoundedCornerShape(20.dp), shadowElevation = 1.dp) {
		Column {
			Row(modifier = Modifier.fillMaxWidth().height(56.dp).clickable { expanded = !expanded }.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
				Text(method.methodName, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
				Icon(painterResource(R.drawable.down_arrow), contentDescription = if (expanded) "Collapse" else "Expand", modifier = Modifier.size(20.dp))
			}
			if (expanded) {
				Column(modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
					HorizontalDivider()
					InfoRow("Fat added per 100 g", formatNumber(method.fatAdded))
					SimpleRowButtons(onEdit, onDelete)
				}
			}
		}
	}
}

@Composable
private fun MethodEdit(
	name: String,
	onNameChange: (String) -> Unit,
	fat: String,
	onFatChange: (String) -> Unit,
	onSave: () -> Unit,
	onCancel: () -> Unit
) {
	SectionCard(title = "Edit cooking method") {
		OutlinedTextField(
			value = name,
			onValueChange = onNameChange,
			label = { Text("Method") },
			modifier = Modifier.fillMaxWidth(),
			singleLine = true
		)

		NumberField(
			label = "Fat added per 100 g",
			value = fat,
			onValueChange = onFatChange,
			modifier = Modifier.fillMaxWidth()
		)
		Row(
			modifier = Modifier.fillMaxWidth(),
			horizontalArrangement = Arrangement.spacedBy(8.dp)
		) {
			FilledTonalButton(onClick = onCancel, modifier = Modifier.weight(1f).height(48.dp)) { Text("Cancel") }
			FilledTonalButton(onClick = onSave, enabled = name.isNotBlank(), modifier = Modifier.weight(1f).height(48.dp)) { Text("Save") }
		}
	}
}

@Composable
private fun SimpleTextEdit(
	label: String,
	value: String,
	onValueChange: (String) -> Unit,
	onSave: () -> Unit,
	onCancel: () -> Unit
) {
	SectionCard(title = "Edit $label") {
		OutlinedTextField(
			value = value,
			onValueChange = onValueChange,
			label = { Text(label) },
			modifier = Modifier.fillMaxWidth(),
			singleLine = true
		)
		Row(
			modifier = Modifier.fillMaxWidth(),
			horizontalArrangement = Arrangement.spacedBy(8.dp)
		) {
			FilledTonalButton(
				onClick = onCancel,
				modifier = Modifier.weight(1f).height(48.dp)
			) {
				Text("Cancel")
			}
			FilledTonalButton(
				onClick = onSave,
				enabled = value.isNotBlank(),
				modifier = Modifier.weight(1f).height(48.dp)
			) {
				Text("Save")
			}
		}
	}
}


@Composable
private fun SimpleRowButtons(
	onEdit: () -> Unit,
	onDelete: () -> Unit
) {
	Row(
		modifier = Modifier.fillMaxWidth()
			.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
		horizontalArrangement = Arrangement.spacedBy(8.dp))
	{
		FilledTonalButton(
			onClick = onEdit,
			modifier = Modifier.weight(1f).height(48.dp),
			shape = RoundedCornerShape(16.dp)
		) {
			Icon(
				painterResource(R.drawable.edit),
				contentDescription = "Edit row",
				modifier = Modifier.size(18.dp)
			)
			Spacer(Modifier.width(8.dp))
			Text("Edit")
		}
		FilledTonalButton(
			onClick = onDelete,
			modifier = Modifier.weight(1f).height(48.dp),
			shape = RoundedCornerShape(16.dp),
			colors = ButtonDefaults.filledTonalButtonColors(
				containerColor = MaterialTheme.colorScheme.errorContainer,
				contentColor = MaterialTheme.colorScheme.onErrorContainer
			)
		) {
			Icon(
				painterResource(R.drawable.move_image),
				contentDescription = "Delete row",
				modifier = Modifier.size(18.dp)
			)
			Spacer(Modifier.width(8.dp))
			Text("Delete")
		}
	}
}


@Composable
private fun SearchField(
	value: String,
	onValueChange: (String) -> Unit,
	modifier: Modifier = Modifier,
	placeholder: String = "Search ingredients"
) {
	OutlinedTextField(
		value = value,
		onValueChange = onValueChange,
		placeholder = { Text(placeholder) },
		leadingIcon = {
			Icon(
				painterResource(R.drawable.move_image),
				contentDescription = "Search",
				modifier = Modifier.size(20.dp)
			)
		},
		trailingIcon = {
			// clear button only shows when there is text
			if (value.isNotEmpty()) {
				IconButton(onClick = { onValueChange("") }) {
					Icon(
						painterResource(R.drawable.close_image),
						contentDescription = "Clear search",
						modifier = Modifier.size(18.dp)
					)
				}
			}
		},
		singleLine = true,
		shape = RoundedCornerShape(28.dp),
		modifier = modifier.fillMaxWidth()
	)
}

@Composable
fun EditingSection(
	form: IngredientFormState,
	fetching: Boolean,
	onFetchMacros: () -> Unit,
	onSave: () -> Unit,
	onCancel: () -> Unit,
	modifier: Modifier = Modifier
) {
	// same 20 dp gap between the cards as the recipes tab
	Column(
		modifier = modifier,
		verticalArrangement = Arrangement.spacedBy(20.dp)
	) {
		SectionCard(title = "Basic") {
			OutlinedTextField(
				value = form.name,
				onValueChange = { form.name = it },
				label = { Text("Name") },
				modifier = Modifier.fillMaxWidth(),
				singleLine = true,
				shape = RoundedCornerShape(16.dp)
			)
			OutlinedTextField(
				value = form.notes,
				onValueChange = { form.notes = it },
				label = { Text("Notes") },
				placeholder = { Text("Look for marbling") },
				modifier = Modifier.fillMaxWidth(),
				minLines = 2,
				shape = RoundedCornerShape(16.dp)
			)
		}

		SectionCard(title = "Price") {
			Row(
				modifier = Modifier.fillMaxWidth(),
				horizontalArrangement = Arrangement.spacedBy(8.dp)
			) {
				NumberField(
					label = "Pack price",
					value = form.packPrice,
					onValueChange = { form.packPrice = it },
					modifier = Modifier.weight(1f)
				)
				NumberField(
					label = "Pack weight (g)",
					value = form.packGrams,
					onValueChange = { form.packGrams = it },
					modifier = Modifier.weight(1f)
				)
			}

			val price = form.packPrice.toFloatOrNull()
			val grams = form.packGrams.toFloatOrNull()
			if (price != null && grams != null && grams > 0f) {
				Text("Cost per gram: ${"%.3f".format(price / grams)}")
			}
		}

		SectionCard(title = "Shops") {
			Row(
				modifier = Modifier.fillMaxWidth(),
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.spacedBy(8.dp)
			) {
				OutlinedTextField(
					value = form.shopInput,
					onValueChange = { form.shopInput = it },
					label = { Text("Shop") },
					modifier = Modifier.weight(1f),
					singleLine = true,
					shape = RoundedCornerShape(16.dp)
				)
				FilledTonalButton(
					onClick = {
						val shop = form.shopInput.trim()
						if (shop !in form.shops) form.shops.add(shop)
						form.shopInput = ""
					},
					enabled = form.shopInput.isNotBlank(),
					modifier = Modifier.height(56.dp),
					shape = RoundedCornerShape(16.dp)
				) {
					Text("Add")
				}
			}

			form.shops.forEach { shop ->
				Row(
					modifier = Modifier
						.fillMaxWidth()
						.height(44.dp),
					verticalAlignment = Alignment.CenterVertically
				) {
					Text(
						text = shop,
						modifier = Modifier.weight(1f),
						style = MaterialTheme.typography.bodyLarge
					)
					IconButton(
						onClick = { form.shops.remove(shop) },
						modifier = Modifier.size(40.dp)
					) {
						Icon(
							painterResource(R.drawable.close_image),
							contentDescription = "Remove $shop",
							modifier = Modifier.size(18.dp)
						)
					}
				}
			}
		}

		SectionCard(title = "Macros per 100 g") {
			Row(
				modifier = Modifier.fillMaxWidth(),
				horizontalArrangement = Arrangement.spacedBy(8.dp)
			) {
				NumberField(
					label = "Calories",
					value = form.calories,
					onValueChange = { form.calories = it },
					modifier = Modifier.weight(1f)
				)
				NumberField(
					label = "Protein (g)",
					value = form.protein,
					onValueChange = { form.protein = it },
					modifier = Modifier.weight(1f)
				)
			}
			Row(
				modifier = Modifier.fillMaxWidth(),
				horizontalArrangement = Arrangement.spacedBy(8.dp)
			) {
				NumberField(
					label = "Carbs (g)",
					value = form.carbs,
					onValueChange = { form.carbs = it },
					modifier = Modifier.weight(1f)
				)
				NumberField(
					label = "Fat (g)",
					value = form.fat,
					onValueChange = { form.fat = it },
					modifier = Modifier.weight(1f)
				)
			}
			NumberField(
				label = "Fibre (g)",
				value = form.fibre,
				onValueChange = { form.fibre = it },
				modifier = Modifier.fillMaxWidth(0.5f)
			)

			// needs a name to look up
			FilledTonalButton(
				onClick = onFetchMacros,
				enabled = form.name.isNotBlank() && !fetching,
				modifier = Modifier.fillMaxWidth().height(48.dp),
				shape = RoundedCornerShape(16.dp)
			) {
				Text(stringResource(if (fetching) R.string.fetching_macros else R.string.fetch_macros))
			}
		}

		Row(
			modifier = Modifier.fillMaxWidth(),
			horizontalArrangement = Arrangement.spacedBy(8.dp)
		) {
			// cancel only available while editing an existing ingredient
			if (form.editingId != null) {
				FilledTonalButton(
					onClick = onCancel,
					modifier = Modifier.weight(1f).height(48.dp),
					shape = RoundedCornerShape(16.dp)
				) {
					Text("Cancel")
				}
			}

			FilledTonalButton(
				onClick = onSave,
				enabled = form.name.isNotBlank(),
				modifier = Modifier.weight(1f).height(48.dp),
				shape = RoundedCornerShape(16.dp)
			) {
				Text(if (form.editingId == null) "Save ingredient" else "Save changes")
			}
		}
	}
}

@Composable
fun IngredientsRow(
	ingredient: Ingredients,
	onEdit: () -> Unit,
	onDelete: () -> Unit,
	modifier: Modifier = Modifier
) {
	var expanded by remember { mutableStateOf(false) }


	// the arrow turns upside down when the row is open
	val arrowAngle by animateFloatAsState(
		targetValue = if (expanded) 180f else 0f,
		label = "arrow"
	)

	Surface(
		modifier = modifier
			.fillMaxWidth()
			.animateContentSize(), // smooth grow and shrink
		color = MaterialTheme.colorScheme.surfaceContainer,
		shape = RoundedCornerShape(20.dp),
		shadowElevation = 1.dp
	) {
		Column {
			// the row that is always visible, tap anywhere on it to open
			Row(
				modifier = Modifier
					.fillMaxWidth()
					.height(56.dp)
					.clickable { expanded = !expanded } // whole row clickable instead of just an iconbutton
					.padding(horizontal = 16.dp),
				verticalAlignment = Alignment.CenterVertically
			) {
				Text(
					text = ingredient.name,
					style = MaterialTheme.typography.titleMedium,
					modifier = Modifier.weight(1f)
				)
				Icon(
					painterResource(R.drawable.down_arrow),
					contentDescription = if (expanded) "Collapse" else "Expand",
					modifier = Modifier.size(20.dp).rotate(arrowAngle)
				)
			}

			// only drawn when expanded is true
			if (expanded) {
				Column(
					modifier = Modifier
						.fillMaxWidth()
						.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
					verticalArrangement = Arrangement.spacedBy(12.dp)
				) {
					HorizontalDivider()

					// macros as 5 tiles in one row
					Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
						Text(
							text = "Per 100 g",
							style = MaterialTheme.typography.labelMedium,
							color = MaterialTheme.colorScheme.onSurfaceVariant
						)
						Row(
							modifier = Modifier.fillMaxWidth(),
							horizontalArrangement = Arrangement.spacedBy(8.dp)
						) {
							MacroTile("kcal", formatNumber(ingredient.caloriesPer100g), Modifier.weight(1f))
							MacroTile("Protein", "${formatNumber(ingredient.proteinPer100g)} g", Modifier.weight(1f))
							MacroTile("Carbs", "${formatNumber(ingredient.carbsPer100g)} g", Modifier.weight(1f))
							MacroTile("Fat", "${formatNumber(ingredient.fatPer100g)} g", Modifier.weight(1f))
							MacroTile("Fibre", "${formatNumber(ingredient.fibrePer100g)} g", Modifier.weight(1f))
						}
					}

					// price and shops, only the parts that have a value
					val price = ingredient.packPrice
					val grams = ingredient.packGrams
					val hasPrice = price != null && grams != null && grams > 0f
					val hasShops = ingredient.shops.isNotEmpty()

					if (hasPrice || hasShops) {
						Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
							if (price != null && grams != null && hasPrice) {
								InfoRow("Pack", "${formatNumber(price)} for ${formatNumber(grams)} g")
								InfoRow("Cost per 100 g", "%.2f".format(price / grams * 100f))
							}
							if (hasShops) {
								InfoRow("Shops", ingredient.shops.joinToString(", "))
							}
						}
					}

					val notes = ingredient.notes
					if (!notes.isNullOrBlank()) {
						Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
							Text(
								text = "Notes",
								style = MaterialTheme.typography.labelMedium,
								color = MaterialTheme.colorScheme.onSurfaceVariant
							)
							Text(notes)
						}
					}

					// edit and delete buttons
					SimpleRowButtons(onEdit, onDelete)
				}
			}
		}
	}
}

// small box with a value and a label under it
@Composable
fun MacroTile(label: String, value: String, modifier: Modifier = Modifier) {
	Surface(
		modifier = modifier,
		color = MaterialTheme.colorScheme.surface,
		shape = RoundedCornerShape(14.dp)
	) {
		Column(
			modifier = Modifier.padding(vertical = 10.dp),
			horizontalAlignment = Alignment.CenterHorizontally
		) {
			Text(value, style = MaterialTheme.typography.titleSmall)
			Text(
				text = label,
				style = MaterialTheme.typography.labelSmall,
				color = MaterialTheme.colorScheme.onSurfaceVariant
			)
		}
	}
}

// label on the left, value on the right
@Composable
fun InfoRow(label: String, value: String) {
	Row(
		modifier = Modifier.fillMaxWidth(),
		horizontalArrangement = Arrangement.SpaceBetween
	) {
		Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
		Text(value)
	}
}