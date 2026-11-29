package com.example.cooking.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.cooking.R
import com.example.cooking.data.CookingViewModel
import com.example.cooking.data.RecipeDetails

@Composable
fun ViewScreen(
	viewModel: CookingViewModel,
	modifier: Modifier = Modifier
){
	val recipes by viewModel.recipes.collectAsState()

	// lives here and not in the list, so the scroll position is kept while a recipe is open
	val listState = rememberLazyListState()

	RecipesList(
		viewModel = viewModel,
		recipes = recipes,
		listState = listState,
		onOpen = {},
		modifier = modifier
	)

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

	Column(modifier = modifier.fillMaxSize()) {

		// search bar, pills and view buttons stay in place, only the list under them scrolls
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
					onClear = {
						viewModel.searchText = ""
					},
					modifier = Modifier.weight(1f)
				)
			}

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
		Icon(painterResource(R.drawable.down_arrow), contentDescription = null, modifier = Modifier.size(40.dp))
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