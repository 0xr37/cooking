package com.example.cooking.screens

import android.app.AlertDialog
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.graphics.Paint
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.example.cooking.R
import com.example.cooking.data.CookingViewModel
import com.example.cooking.data.Macros
import com.example.cooking.data.RecipeDetails
import com.example.cooking.data.roundNumber
import kotlin.math.sqrt

@Composable
fun ViewScreen(
	viewModel: CookingViewModel,
	onEdit: () -> Unit,
	modifier: Modifier = Modifier
){
	val recipes by viewModel.recipes.collectAsState()
	var openId by rememberSaveable { mutableStateOf<Int?>(null) }

	// lives here and not in the list, so the scroll position is kept while a recipe is open
	val listState = rememberLazyListState()

	val openRecipe = recipes.firstOrNull {it.recipe.recipeId == openId}
	if (openRecipe != null){
		RecipePage(
			openRecipe,
			onBack = {openId = null},
			onEdit = {
				viewModel.startEditing(openRecipe.recipe.recipeId)
				onEdit()
			},
			onFavourite = {
				viewModel.toggleFavourite(openRecipe.recipe)
			},
			onDelete = {
				viewModel.deleteRecipe(openRecipe.recipe.recipeId)
			},
			modifier = modifier
		)
	} else{
		RecipesList(
			viewModel = viewModel,
			recipes = recipes,
			listState = listState,
			onOpen = {openId = it},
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
	onOpen: (Int) -> Unit,
	modifier: Modifier = Modifier
) {
	val shownRecipes = filterRecipes(recipes, viewModel)

	// shake to cook: a shake opens a random recipe from the list on screen
	// this list only exists while the Recipes tab is open, so the sensor is off everywhere else
	val context = LocalContext.current
	val latestRecipes by rememberUpdatedState(shownRecipes) // so the listener always sees the current search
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

				// total pull on the phone in g, about 1 when it is lying still
				val force = sqrt(x * x + y * y + z * z) / SensorManager.GRAVITY_EARTH
				val now = System.currentTimeMillis()

				// wait a second between shakes so one shake opens one recipe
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

		// stop listening when the app is paused or the Recipes tab is left
		onPauseOrDispose {
			sensorManager.unregisterListener(listener)
		}
	}

	Column(modifier = modifier.fillMaxSize()) {

		// search bar, pills and view buttons stay in place, only the list under them scrolls
		Column(
			modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp),
			verticalArrangement = Arrangement.spacedBy(8.dp)
		) {
			RecipeSearchField(
				value = viewModel.searchText,
				onValueChange = { viewModel.searchText = it },
				onClear = {
					viewModel.searchText = ""
				},
				modifier = Modifier.fillMaxWidth()
			)


			// pills for fast searching
			LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
				item {
					FilterChip(
						selected = viewModel.onlyFavourites,
						onClick = { viewModel.onlyFavourites = !viewModel.onlyFavourites },
						label = { Text("Favourites") }
					)
				}
			}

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
						text = if (recipes.isEmpty()) {
							"No recipes yet, add one on the Create tab"
						} else {
							"No recipes match your search"
						},
						color = MaterialTheme.colorScheme.onSurfaceVariant,
						modifier = Modifier.padding(top = 8.dp)
					)
				}
			}

			items(shownRecipes, key = { it.recipe.recipeId }) { recipe ->
				RecipeRow(
					recipe = recipe,
					onClick = { onOpen(recipe.recipe.recipeId) }
				)
			}
		}
	}
}

@Composable
private fun RecipeRow(
	recipe: RecipeDetails,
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
		ListRow(recipe)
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
			text = recipe.recipe.recipeName,
			style = MaterialTheme.typography.titleMedium,
			maxLines = 1,
			modifier = Modifier.weight(1f)
		)

		if (recipe.recipe.isFavourite) {
			Icon(
				painterResource(R.drawable.ic_favorite),
				contentDescription = "Favourite",
				tint = MaterialTheme.colorScheme.primary,
				modifier = Modifier.padding(end = 8.dp).size(20.dp)
			)
		}
		Icon(painterResource(R.drawable.down_arrow), contentDescription = null, modifier = Modifier.size(24.dp))
	}
}

@Composable
private fun RecipeSearchField(
	value: String,
	onValueChange: (String) -> Unit,
	onClear: () -> Unit,
	modifier: Modifier = Modifier
) {

	OutlinedTextField(
		value = value,
		onValueChange = onValueChange,
		placeholder = { Text("Search recipes") },
		leadingIcon = {
			painterResource(R.drawable.close_image)
		},
		trailingIcon = {
			// clear button only shows when there is text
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
		shape = RoundedCornerShape(28.dp),
		modifier = modifier
	)
}

private fun filterRecipes(recipes: List<RecipeDetails>, viewModel: CookingViewModel): List<RecipeDetails> {
	val text = viewModel.searchText.trim()

	return recipes.filter { recipe ->
		val matchesText = text.isEmpty() ||
				recipe.recipe.recipeName.contains(text, ignoreCase = true)
		val matchesFavourite = !viewModel.onlyFavourites || recipe.recipe.isFavourite

		matchesText && matchesFavourite
	}
}