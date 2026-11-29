package com.example.cooking.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.example.cooking.R
import com.example.cooking.data.CookingViewModel
import com.example.cooking.data.Macros
import com.example.cooking.data.RecipeDetails
import com.example.cooking.data.roundNumber
import kotlin.math.sqrt

private enum class RecipeViewMode(val label: String) {
	LIST("List"),
	COMPACT("Compact"),
	DETAILS("Details")
}

private enum class SearchOptionType(val label: String) {
	INGREDIENT("Ingredient"),
	CUISINE("Cuisine"),
	METHOD("Cooking method")
}

private data class SearchOption(
	val name: String,
	val type: SearchOptionType
) {
	val displayName: String
		get() = "${type.label}: $name"
}

@Composable
fun ViewScreen(
	viewModel: CookingViewModel,
	onEdit: () -> Unit,
	modifier: Modifier = Modifier
) {
	val recipes by viewModel.recipes.collectAsState()
	var openId by rememberSaveable { mutableStateOf<Int?>(null) }
	var viewMode by rememberSaveable { mutableStateOf(RecipeViewMode.COMPACT) }

	// keep the list position while a recipe is open
	val listState = rememberLazyListState()
	val openRecipe = recipes.firstOrNull { it.recipe.recipeId == openId }

	if (openRecipe != null) {
		BackHandler { openId = null }
		RecipePage(
			recipe = openRecipe,
			onBack = { openId = null },
			onEdit = {
				viewModel.startEditing(openRecipe.recipe.recipeId)
				onEdit()
			},
			onFavourite = { viewModel.toggleFavourite(openRecipe.recipe) },
			onDelete = { viewModel.deleteRecipe(openRecipe.recipe.recipeId) },
			modifier = modifier
		)
	} else {
		RecipesList(
			viewModel = viewModel,
			recipes = recipes,
			listState = listState,
			viewMode = viewMode,
			onViewModeChange = { viewMode = it },
			onOpen = { id ->
				viewModel.rememberSearch()
				openId = id
			},
			modifier = modifier
		)
	}
}

@Composable
private fun RecipePage(
	recipe: RecipeDetails,
	onBack: () -> Unit,
	onEdit: () -> Unit,
	onFavourite: () -> Unit,
	onDelete: () -> Unit,
	modifier: Modifier = Modifier
) {
	val info = recipe.recipe
	val macros = recipe.calculated

	var menuOpen by remember { mutableStateOf(false) }
	var showDelete by remember { mutableStateOf(false) }

	Column(modifier = modifier.fillMaxSize()){
		Row(
			modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, top = 8.dp),
			verticalAlignment = Alignment.CenterVertically
		) {
			IconButton(onClick = onBack) {
				Icon(
					painterResource(R.drawable.down_arrow),
					contentDescription = "Back to recipes",
					modifier = Modifier.size(30.dp).rotate(90f)
				)
			}
			Text(
				info.recipeName,
				style = MaterialTheme.typography.headlineSmall,
				modifier = Modifier.weight(1f)
			)

			Box{
				IconButton(onClick = {menuOpen = true}) {
					Icon(
						painterResource(R.drawable.edit),
						contentDescription = "Edit recipe"
					)
				}

				DropdownMenu(
					expanded = menuOpen,
					onDismissRequest = {menuOpen = false}
				) {
					DropdownMenuItem(
						text = {Text(if (info.isFavourite) "Remove from favourites" else "Add to favourites")},
						onClick = {
							menuOpen = false
							onFavourite()
						}
					)

					DropdownMenuItem(
						text = {Text("Edit")},
						onClick = {
							menuOpen = false
							onEdit()
						}
					)

					DropdownMenuItem(
						text = {Text("Delete")},
						onClick = {
							menuOpen = false
							showDelete = true
						}
					)
				}
			}
		}

		Column(
			modifier = Modifier.fillMaxSize()
				.verticalScroll(rememberScrollState())
				.padding(horizontal = 20.dp, vertical = 16.dp),
			verticalArrangement = Arrangement.spacedBy(20.dp)
		) {
			SectionCard("Info") {
				recipe.cuisine?.let { // only execute if cuisine is non-null
					InfoRow("Cuisine", it)
				}
				recipe.method?.let {
					InfoRow("Method", it)
				}

				if (info.cookTimeMinutes > 0){
					InfoRow("Cook time", "${info.cookTimeMinutes} min")
				}

				InfoRow("Serves", "${info.servings}")
				InfoRow("Price", roundNumber(recipe.price))
			}

			SectionCard("Ingredients"){
				if (recipe.lines.isEmpty()){
					Text("No ingredients added", color = MaterialTheme.colorScheme.onSurfaceVariant)
				} else{
					recipe.lines.forEach { line ->
						Row(
							modifier = Modifier.fillMaxWidth(),
							verticalAlignment = Alignment.CenterVertically
						) {
							Text(
								line.name,
								modifier = Modifier.weight(1f)
							)
							Text(
								"${roundNumber(line.quantity)} ${line.unit}",
								color = MaterialTheme.colorScheme.onSurfaceVariant
							)
						}
					}
				}
			}

			SectionCard("Macros") {
				Row(
					modifier = Modifier.fillMaxWidth(),
					horizontalArrangement = Arrangement.spacedBy(8.dp)
				) {
					MacroTile(
						"kcal",
						roundNumber(info.overrideCalories ?: macros.calories),
						Modifier.weight(1f)
					)
					MacroTile(
						"Protein",
						roundNumber(info.overrideProtein ?: macros.protein),
						Modifier.weight(1f)
					)
					MacroTile(
						"Carbs",
						roundNumber(info.overrideCarbs ?: macros.carbs),
						Modifier.weight(1f)
					)
					MacroTile(
						"Fat",
						roundNumber(info.overrideFat ?: macros.fat),
						Modifier.weight(1f)
					)
					MacroTile(
						"Fibre",
						roundNumber(info.overrideFibre ?: macros.fibre),
						Modifier.weight(1f)
					)
				}
			}

			if (recipe.steps.isNotEmpty()){
				SectionCard("Steps") {
					recipe.steps.forEachIndexed { index, text ->
						Row(
							modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
							horizontalArrangement = Arrangement.spacedBy(10.dp)
						) {
							Surface(
								shape = RoundedCornerShape(20.dp),
								color = MaterialTheme.colorScheme.primaryContainer
							) {
								Text("${index + 1}", modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
							}
							Text(text, modifier = Modifier.weight(1f))
						}
					}
				}
			}

			if (!info.notes.isNullOrBlank()){
				SectionCard("Notes") {
					Text(info.notes)
				}
			}
		}

	}

	if (showDelete){
		AlertDialog(
			title = {Text("Delete recipe")},
			text = {Text("Delete ${info.recipeName}?")},
			confirmButton = {
				TextButton(
					onClick = {
						showDelete = false
						onDelete()
					}
				) {
					Text("Delete")
				}
			},
			dismissButton = {
				TextButton(
					onClick = {
						showDelete = false
					}
				) {
					Text("Cancel")
				}
			},
			onDismissRequest = { showDelete = false}
		)
	}
}

// ---------- the list ----------

@Composable
private fun RecipesList(
	viewModel: CookingViewModel,
	recipes: List<RecipeDetails>,
	listState: LazyListState,
	viewMode: RecipeViewMode,
	onViewModeChange: (RecipeViewMode) -> Unit,
	onOpen: (Int) -> Unit,
	modifier: Modifier = Modifier
) {
	val ingredients by viewModel.ingredients.collectAsState()
	val cuisines by viewModel.cuisines.collectAsState()
	val methods by viewModel.methods.collectAsState()
	var showAdvanced by remember { mutableStateOf(false) }

	// options for advanced search
	val searchOptions = remember(ingredients, cuisines, methods) {
		buildList {
			ingredients.forEach { add(SearchOption(it.name, SearchOptionType.INGREDIENT)) }
			cuisines.forEach { add(SearchOption(it.cuisineName, SearchOptionType.CUISINE)) }
			methods.forEach { add(SearchOption(it.methodName, SearchOptionType.METHOD)) }
		}
	}

	val shownRecipes = filterRecipes(recipes, viewModel)

	// shake to open a random filtered recipe
	val context = LocalContext.current
	val latestRecipes by rememberUpdatedState(shownRecipes)
	val latestOnOpen by rememberUpdatedState(onOpen)

	LifecycleResumeEffect(viewModel.shakeToCook) {
		val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
		val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
		var lastShake = 0L

		val listener = object : SensorEventListener {
			override fun onSensorChanged(event: SensorEvent) {
				val x = event.values[0]
				val y = event.values[1]
				val z = event.values[2]
				val force = sqrt(x * x + y * y + z * z) / SensorManager.GRAVITY_EARTH
				val now = System.currentTimeMillis()

				if (force > 2.5f && now - lastShake > 1000 && latestRecipes.isNotEmpty()) {
					lastShake = now
					latestOnOpen(latestRecipes.random().recipe.recipeId)
				}
			}

			override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
		}

		if (viewModel.shakeToCook && accelerometer != null) {
			sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
		}

		onPauseOrDispose {
			sensorManager.unregisterListener(listener)
		}
	}

	Column(modifier = modifier.fillMaxSize()) {
		// fixed search controls
		Column(
			modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp),
			verticalArrangement = Arrangement.spacedBy(8.dp)
		) {
			Row(
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.spacedBy(4.dp)
			) {
				RecipeSearchField(
					value = viewModel.searchText,
					onValueChange = { viewModel.searchText = it },
					onSearch = { viewModel.rememberSearch() },
					onClear = {
						viewModel.rememberSearch()
						viewModel.searchText = ""
					},
					modifier = Modifier.weight(1f)
				)

				val advancedOn = viewModel.requiredIngredients.isNotEmpty() ||
						viewModel.selectedCuisine != null || viewModel.selectedMethod != null

				IconButton(onClick = { showAdvanced = true }) {
					Text(
						text = "☰",
						fontSize = 24.sp,
						color = if (advancedOn) MaterialTheme.colorScheme.primary
						else MaterialTheme.colorScheme.onSurfaceVariant
					)
				}
			}

			LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
				item {
					FilterChip(
						selected = viewModel.onlyFavourites,
						onClick = { viewModel.onlyFavourites = !viewModel.onlyFavourites },
						label = { Text("Favourites") }
					)
				}

				items(viewModel.lastSearches.take(4), key = { it }) { query ->
					FilterChip(
						selected = viewModel.searchText.equals(query, ignoreCase = true),
						onClick = {
							viewModel.searchText = if (viewModel.searchText.equals(query, true)) "" else query
						},
						label = {
							Text("Last: $query", maxLines = 1, overflow = TextOverflow.Ellipsis)
						}
					)
				}
			}

			ViewModeButtons(
				selected = viewMode,
				onSelect = onViewModeChange
			)
		}

		LazyColumn(
			state = listState,
			modifier = Modifier.fillMaxSize(),
			contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 20.dp),
			verticalArrangement = Arrangement.spacedBy(12.dp)
		) {
			if (shownRecipes.isEmpty()) {
				item {
					Text(
						text = if (recipes.isEmpty()) "No recipes yet, add one on the Create tab"
						else "No recipes match your search",
						color = MaterialTheme.colorScheme.onSurfaceVariant,
						modifier = Modifier.padding(top = 8.dp)
					)
				}
			}

			items(shownRecipes, key = { it.recipe.recipeId }) { recipe ->
				RecipeRow(
					recipe = recipe,
					mode = viewMode,
					onClick = { onOpen(recipe.recipe.recipeId) }
				)
			}
		}
	}

	if (showAdvanced) {
		AdvancedSearchDialog(
			options = searchOptions,
			selectedIngredients = viewModel.requiredIngredients,
			selectedCuisine = viewModel.selectedCuisine,
			selectedMethod = viewModel.selectedMethod,
			onAdd = { option ->
				when (option.type) {
					SearchOptionType.INGREDIENT -> {
						viewModel.requiredIngredients = viewModel.requiredIngredients + option.name
					}
					SearchOptionType.CUISINE -> viewModel.selectedCuisine = option.name
					SearchOptionType.METHOD -> viewModel.selectedMethod = option.name
				}
			},
			onRemove = { option ->
				when (option.type) {
					SearchOptionType.INGREDIENT -> {
						viewModel.requiredIngredients = viewModel.requiredIngredients - option.name
					}
					SearchOptionType.CUISINE -> viewModel.selectedCuisine = null
					SearchOptionType.METHOD -> viewModel.selectedMethod = null
				}
			},
			onClear = {
				viewModel.requiredIngredients = emptySet()
				viewModel.selectedCuisine = null
				viewModel.selectedMethod = null
			},
			onClose = { showAdvanced = false }
		)
	}
}

// filter recipes
private fun filterRecipes(
	recipes: List<RecipeDetails>,
	viewModel: CookingViewModel
): List<RecipeDetails> {
	val text = viewModel.searchText.trim()

	return recipes.filter { recipe ->
		val matchesText = text.isEmpty() ||
				recipe.recipe.recipeName.contains(text, ignoreCase = true) ||
				(recipe.cuisine ?: "").contains(text, ignoreCase = true) ||
				(recipe.method ?: "").contains(text, ignoreCase = true) ||
				recipe.lines.any { it.name.contains(text, ignoreCase = true) }

		val matchesFavourite = !viewModel.onlyFavourites || recipe.recipe.isFavourite
		val matchesIngredients = viewModel.requiredIngredients.all { required ->
			recipe.lines.any { it.name.equals(required, ignoreCase = true) }
		}
		val matchesCuisine = viewModel.selectedCuisine?.let { selected ->
			recipe.cuisine?.equals(selected, ignoreCase = true) == true
		} ?: true
		val matchesMethod = viewModel.selectedMethod?.let { selected ->
			recipe.method?.equals(selected, ignoreCase = true) == true
		} ?: true

		matchesText && matchesFavourite && matchesIngredients && matchesCuisine && matchesMethod
	}
}

@Composable
private fun RecipeSearchField(
	value: String,
	onValueChange: (String) -> Unit,
	onSearch: () -> Unit,
	onClear: () -> Unit,
	modifier: Modifier = Modifier
) {
	val focusManager = LocalFocusManager.current

	OutlinedTextField(
		value = value,
		onValueChange = onValueChange,
		placeholder = { Text("Search recipes, ingredients...") },
		trailingIcon = {
			if (value.isNotEmpty()) {
				IconButton(onClick = onClear) {
					Icon(
						painterResource(R.drawable.close_image),
						contentDescription = "Clear search",
						modifier = Modifier.size(18.dp)
					)
				}
			}
		},
		singleLine = true,
		keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
		keyboardActions = KeyboardActions(onSearch = {
			onSearch()
			focusManager.clearFocus()
		}),
		shape = RoundedCornerShape(28.dp),
		modifier = modifier
	)
}

@Composable
private fun ViewModeButtons(
	selected: RecipeViewMode,
	onSelect: (RecipeViewMode) -> Unit,
	modifier: Modifier = Modifier
) {
	SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
		RecipeViewMode.entries.forEachIndexed { index, mode ->
			SegmentedButton(
				selected = mode == selected,
				onClick = { onSelect(mode) },
				shape = SegmentedButtonDefaults.itemShape(index, RecipeViewMode.entries.size),
				label = { Text(mode.label) }
			)
		}
	}
}

@Composable
private fun AdvancedSearchDialog(
	options: List<SearchOption>,
	selectedIngredients: Set<String>,
	selectedCuisine: String?,
	selectedMethod: String?,
	onAdd: (SearchOption) -> Unit,
	onRemove: (SearchOption) -> Unit,
	onClear: () -> Unit,
	onClose: () -> Unit
) {
	var value by remember { mutableStateOf("") }
	var selectedOption by remember { mutableStateOf<SearchOption?>(null) }

	val exactMatch = options.singleOrNull { it.name.equals(value.trim(), ignoreCase = true) }
	val optionToAdd = selectedOption ?: exactMatch

	val selectedOptions = buildList {
		selectedIngredients.sorted().forEach { add(SearchOption(it, SearchOptionType.INGREDIENT)) }
		selectedCuisine?.let { add(SearchOption(it, SearchOptionType.CUISINE)) }
		selectedMethod?.let { add(SearchOption(it, SearchOptionType.METHOD)) }
	}

	AlertDialog(
		onDismissRequest = onClose,
		title = { Text("Advanced search") },
		text = {
			Column(
				modifier = Modifier
					.fillMaxWidth()
					.heightIn(max = 420.dp)
					.verticalScroll(rememberScrollState()),
				verticalArrangement = Arrangement.spacedBy(12.dp)
			) {
				Text(
					"Choose ingredients, cuisine or cooking method",
					style = MaterialTheme.typography.bodyMedium,
					color = MaterialTheme.colorScheme.onSurfaceVariant
				)

				Row(
					verticalAlignment = Alignment.CenterVertically,
					horizontalArrangement = Arrangement.spacedBy(8.dp)
				) {
					DropdownTextField(
						value = value,
						onValueChange = {
							value = it
							selectedOption = null
						},
						options = options,
						onOptionSelected = { option ->
							value = option.name
							selectedOption = option
						},
						modifier = Modifier.weight(1f)
					)

					FilledTonalButton(
						onClick = {
							optionToAdd?.let(onAdd)
							value = ""
							selectedOption = null
						},
						enabled = optionToAdd != null,
						modifier = Modifier.height(56.dp),
						shape = RoundedCornerShape(16.dp)
					) {
						Text("Add")
					}
				}

				Text(
					"Filters added",
					style = MaterialTheme.typography.labelLarge,
					color = MaterialTheme.colorScheme.onSurfaceVariant
				)

				if (selectedOptions.isEmpty()) {
					Text(
						"No filters added",
						color = MaterialTheme.colorScheme.onSurfaceVariant
					)
				} else {
					Column {
						selectedOptions.forEachIndexed { index, option ->
							if (index > 0) HorizontalDivider()
							Row(
								modifier = Modifier
									.fillMaxWidth()
									.heightIn(min = 48.dp),
								verticalAlignment = Alignment.CenterVertically
							) {
								Column(modifier = Modifier.weight(1f)) {
									Text(
										option.type.label,
										style = MaterialTheme.typography.labelSmall,
										color = MaterialTheme.colorScheme.onSurfaceVariant
									)
									Text(option.name, style = MaterialTheme.typography.bodyLarge)
								}
								IconButton(onClick = { onRemove(option) }) {
									Icon(
										painterResource(R.drawable.close_image),
										contentDescription = "Remove ${option.name}",
										modifier = Modifier.size(18.dp)
									)
								}
							}
						}
					}
				}
			}
		},
		confirmButton = {
			TextButton(onClick = onClose) { Text("Done") }
		},
		dismissButton = {
			TextButton(onClick = onClear) { Text("Clear") }
		}
	)
}

// dropdown suggestions
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DropdownTextField(
	value: String,
	onValueChange: (String) -> Unit,
	options: List<SearchOption>,
	onOptionSelected: (SearchOption) -> Unit,
	modifier: Modifier = Modifier
) {
	var expanded by remember { mutableStateOf(false) }
	val typed = value.trim()
	val exactMatches = options.filter { it.name.equals(typed, ignoreCase = true) }
	val suggestions = if (typed.isEmpty()) {
		emptyList()
	} else {
		options.filter {
			it.name.contains(typed, ignoreCase = true) &&
					(!it.name.equals(typed, ignoreCase = true) || exactMatches.size > 1)
		}.take(5)
	}

	ExposedDropdownMenuBox(
		expanded = expanded && suggestions.isNotEmpty(),
		onExpandedChange = { expanded = it },
		modifier = modifier
	) {
		OutlinedTextField(
			value = value,
			onValueChange = {
				onValueChange(it)
				expanded = true
			},
			placeholder = { Text("Type an ingredient, cuisine or method") },
			singleLine = true,
			modifier = Modifier
				.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable)
				.fillMaxWidth()
		)

		ExposedDropdownMenu(
			expanded = expanded && suggestions.isNotEmpty(),
			onDismissRequest = { expanded = false }
		) {
			suggestions.forEach { option ->
				DropdownMenuItem(
					text = { Text(option.displayName) },
					onClick = {
						onValueChange(option.name)
						onOptionSelected(option)
						expanded = false
					}
				)
			}
		}
	}
}

// ---------- the three recipe layouts ----------

@Composable
private fun RecipeRow(
	recipe: RecipeDetails,
	mode: RecipeViewMode,
	onClick: () -> Unit,
	modifier: Modifier = Modifier
) {
	Surface(
		onClick = onClick,
		modifier = modifier.fillMaxWidth(),
		color = MaterialTheme.colorScheme.surfaceContainer,
		shape = RoundedCornerShape(20.dp),
		shadowElevation = 1.dp
	) {
		when (mode) {
			RecipeViewMode.LIST -> ListRow(recipe)
			RecipeViewMode.COMPACT -> CompactRow(recipe)
			RecipeViewMode.DETAILS -> DetailsRow(recipe)
		}
	}
}

@Composable
private fun ListRow(recipe: RecipeDetails) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.height(56.dp)
			.padding(horizontal = 16.dp),
		verticalAlignment = Alignment.CenterVertically
	) {
		Text(
			recipe.recipe.recipeName,
			style = MaterialTheme.typography.titleMedium,
			maxLines = 1,
			overflow = TextOverflow.Ellipsis,
			modifier = Modifier.weight(1f)
		)
		if (recipe.recipe.isFavourite) FavouriteMark()
		Icon(
			painterResource(R.drawable.down_arrow),
			contentDescription = null,
			modifier = Modifier.padding(start = 8.dp).size(20.dp)
		)
	}
}

@Composable
private fun CompactRow(recipe: RecipeDetails) {
	Row(
		modifier = Modifier.fillMaxWidth().padding(12.dp),
		horizontalArrangement = Arrangement.spacedBy(12.dp),
		verticalAlignment = Alignment.CenterVertically
	) {
		RecipeImage(recipe.recipe.recipeName, 56.dp)
		Column(modifier = Modifier.weight(1f)) {
			Text(
				recipe.recipe.recipeName,
				style = MaterialTheme.typography.titleMedium,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis
			)
			val info = infoLine(recipe)
			if (info.isNotEmpty()) {
				Text(
					info,
					style = MaterialTheme.typography.bodySmall,
					color = MaterialTheme.colorScheme.onSurfaceVariant,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis
				)
			}
		}
		if (recipe.recipe.isFavourite) FavouriteMark()
	}
}

@Composable
private fun DetailsRow(recipe: RecipeDetails) {
	Row(
		modifier = Modifier.fillMaxWidth().padding(12.dp),
		horizontalArrangement = Arrangement.spacedBy(12.dp)
	) {
		RecipeImage(recipe.recipe.recipeName, 88.dp)
		Column(
			modifier = Modifier.weight(1f),
			verticalArrangement = Arrangement.spacedBy(4.dp)
		) {
			Row(verticalAlignment = Alignment.CenterVertically) {
				Text(
					recipe.recipe.recipeName,
					style = MaterialTheme.typography.titleMedium,
					maxLines = 2,
					overflow = TextOverflow.Ellipsis,
					modifier = Modifier.weight(1f)
				)
				if (recipe.recipe.isFavourite) FavouriteMark()
			}

			val info = infoLine(recipe)
			if (info.isNotEmpty()) {
				Text(
					info,
					style = MaterialTheme.typography.bodySmall,
					color = MaterialTheme.colorScheme.onSurfaceVariant
				)
			}

			if (recipe.lines.isNotEmpty()) {
				Text(
					recipe.lines.joinToString(", ") { it.name },
					style = MaterialTheme.typography.bodySmall,
					maxLines = 2,
					overflow = TextOverflow.Ellipsis
				)
			}

			if (recipe.price > 0f) {
				Text(
					"Serves ${recipe.recipe.servings} · ${roundNumber(recipe.price)}",
					style = MaterialTheme.typography.labelMedium,
					color = MaterialTheme.colorScheme.onSurfaceVariant
				)
			}
		}
	}
}

private fun infoLine(recipe: RecipeDetails): String {
	val parts = mutableListOf<String>()
	recipe.cuisine?.let { parts.add(it) }
	recipe.method?.let { parts.add(it) }
	if (recipe.recipe.cookTimeMinutes > 0) parts.add("${recipe.recipe.cookTimeMinutes} min")
	return parts.joinToString(" · ")
}

@Composable
private fun RecipeImage(name: String, size: Dp) {
	Box(
		modifier = Modifier
			.size(size)
			.clip(RoundedCornerShape(14.dp))
			.background(MaterialTheme.colorScheme.primaryContainer),
		contentAlignment = Alignment.Center
	) {
		Text(
			name.take(1).uppercase(),
			style = MaterialTheme.typography.titleLarge,
			color = MaterialTheme.colorScheme.onPrimaryContainer
		)
	}
}

@Composable
private fun FavouriteMark() {
	Icon(
		painterResource(R.drawable.ic_favorite),
		contentDescription = "Favourite",
		tint = MaterialTheme.colorScheme.primary,
		modifier = Modifier.size(18.dp)
	)
}
