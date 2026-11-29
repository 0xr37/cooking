package com.example.cooking.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.Modifier
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.res.painterResource
import com.example.cooking.R
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndSelectAll
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.zIndex
import kotlin.collections.getValue
import kotlin.math.abs
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cooking.data.CookingMethod
import com.example.cooking.data.CookingViewModel
import com.example.cooking.data.Cuisine
import com.example.cooking.data.IngredientItem
import com.example.cooking.data.LineNumbers
import com.example.cooking.data.Macros
import com.example.cooking.data.Recipe
import com.example.cooking.data.StepItem
import com.example.cooking.data.lineNumbers
import com.example.cooking.data.roundNumber
import com.example.cooking.data.toNumber
import kotlin.math.roundToInt
import com.example.cooking.data.calculateMacros
import com.example.cooking.data.calculatePrice

enum class IngredientUnit(val symbol: String){
    G("g"),
    KG("kg"),
    ML("ml"),
    LTR("ltr"),
    LB("lb"),
    OZ("oz"),
    TSP("tsp"),
    TBSP("tbsp"),
    PINCH("pinch"),
    UNITS("units") // e.g. eggs
}

@Composable
fun CreateScreen(viewModel: CookingViewModel, modifier: Modifier = Modifier){

    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }
    val options = listOf("Recipes", "Misc")

    var name by rememberSaveable{ mutableStateOf("") }

    var cuisineOption by rememberSaveable {mutableStateOf("")}



    var cookTime by rememberSaveable {mutableStateOf("") }
    var servesAmnt by rememberSaveable {mutableStateOf("") }

    val ingredients = remember { mutableStateListOf<IngredientItem>() }

    val steps = remember { mutableStateListOf<StepItem>() }
    var notes by rememberSaveable { mutableStateOf("") }
    var ownCalories by rememberSaveable { mutableStateOf("") }
    var ownProtein by rememberSaveable { mutableStateOf("") }
    var ownCarbs by rememberSaveable { mutableStateOf("") }
    var ownFat by rememberSaveable { mutableStateOf("") }
    var ownFibre by rememberSaveable { mutableStateOf("") }
    val recipes by viewModel.recipes.collectAsState()


    val allIngredients by viewModel.ingredients.collectAsState()
    val cuisines by viewModel.cuisines.collectAsState()
    val cuisineOptions = cuisines.map {it.cuisineName}
    val methods by viewModel.methods.collectAsState()
    val methodOptions = methods.map {it.methodName}
    var methodOption by rememberSaveable {mutableStateOf("") }

    // id of the recipe being edited
    var editingId by rememberSaveable { mutableStateOf<Int?>(null) }

    val numbers = lineNumbers(ingredients, allIngredients) // macros of each ingredient added
    val calculated = calculateMacros(numbers, 0.0f) // calculated macros for recipe proportional to weight of each ingredient

    LaunchedEffect(viewModel.editingRecipeId){
        val id = viewModel.editingRecipeId ?: return@LaunchedEffect
        val recipe = recipes.firstOrNull {it.recipe.recipeId == id} ?: return@LaunchedEffect

        editingId = id
        selectedIndex = 0
        name = recipe.recipe.recipeName
        cuisineOption = recipe.cuisine ?: ""
        methodOption = recipe.method ?: methodOptions.firstOrNull() ?: ""
        cookTime = recipe.recipe.cookTimeMinutes.takeIf { it > 0 }?.toString() ?: ""
        servesAmnt = recipe.recipe.servings.toString()
        notes = recipe.recipe.notes ?: ""
        ownCalories = recipe.recipe.overrideCalories?.let { roundNumber(it) } ?: ""
        ownProtein = recipe.recipe.overrideProtein?.let { roundNumber(it) } ?: ""
        ownCarbs = recipe.recipe.overrideCarbs?.let { roundNumber(it) } ?: ""
        ownFat = recipe.recipe.overrideFat?.let { roundNumber(it) } ?: ""
        ownFibre = recipe.recipe.overrideFibre?.let { roundNumber(it) } ?: ""

        ingredients.clear()
        ingredients.addAll(recipe.lines.map { line ->
            // the unit is saved as its symbol, so find the matching unit again
            val unit = IngredientUnit.entries.firstOrNull { it.symbol == line.unit } ?: IngredientUnit.G
            IngredientItem(line.name, roundNumber(line.quantity), unit)
        })

        steps.clear()
        recipe.steps.forEachIndexed { index, text ->
            steps.add(StepItem(index + 1, text))
        }

        viewModel.editingRecipeId = null // loaded, so coming back to this screen later does not fill it again
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (selectedIndex == 0) {
                    Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp)
                } else {
                    Modifier
                }
            ),
        //.background(color = Color.Green),
        verticalArrangement = if (selectedIndex == 0) {
            Arrangement.spacedBy(20.dp)
        } else{
            Arrangement.Top
        }
    ) {
        var titleMenuExpanded by remember { mutableStateOf(false) }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    // the ingredients tab does not scroll the header, so give it the same side and top padding
                    // the recipes column has. keeps the header in the same place on both tabs
                    if (selectedIndex == 1){
                        Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp)
                    } else{
                        Modifier
                    }
                ),
            //.background(color = Color.Green),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Create & Edit:",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Box {
                TextButton(onClick = { titleMenuExpanded = true }) {
                    Text(
                        text = options[selectedIndex],
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(
                        painterResource(R.drawable.down_arrow),
                        contentDescription = "Select section",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp).padding(start = 8.dp)
                    )
                }

                DropdownMenu(
                    expanded = titleMenuExpanded,
                    onDismissRequest = { titleMenuExpanded = false }
                ) {
                    options.forEachIndexed { index, option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                selectedIndex = index
                                titleMenuExpanded = false
                            }
                        )
                    }
                }
            }
        }

        if (selectedIndex == 1){
            IngredientsPage(
                ingredients = allIngredients,
                cuisines = cuisines,
                methods = methods,
                onSaveIngredients = {viewModel.saveIngredient(it)},
                onDeleteIngredient = {viewModel.deleteIngredient(it)},
                onSaveCuisine = { cuisine ->
                    viewModel.saveCuisine(
                        onSave = {
                            viewModel.showMessage(
                                if (it) {
                                    "Cuisine saved"
                                } else {
                                    "Cuisine is already in cuisines"
                                }
                            )
                        },
                        cuisine = cuisine
                    )
                },
                onDeleteCuisine = {viewModel.deleteCuisine(it)},
                onSaveMethod = { method ->
                    viewModel.saveMethod(
                        onSave = {
                            viewModel.showMessage(
                                if (it) {
                                    "Cooking method saved"
                                } else {
                                    "Method is already in cooking methods"
                                }
                            )
                        },
                        method = method
                    )
                },
                onDeleteMethod = {viewModel.deleteMethod(it)},
                onMessage = {viewModel.showMessage(it)}
            )

            return@Column
        }

        SectionCard(
            title = "Basic"
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = {name = it},
                label = {Text("Name")},
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                DropdownTextField(
                    modifier = Modifier.weight(1f),
                    label = "Cuisine",
                    value = cuisineOption,
                    onValueChange = {cuisineOption = it},
                    options = cuisineOptions
                )

                FilledTonalButton(
                    onClick = {
                        val name = cuisineOption.trim()
                        if (name.isNotEmpty()){
                            viewModel.saveCuisine(
                                onSave = {
                                    viewModel.showMessage(
                                        if (it) {
                                            "Cuisine added"
                                        } else {
                                            "Cuisine is already in cuisines"
                                        }
                                    )
                                },
                                cuisine = Cuisine(cuisineName = name))
                        }
                    },
                    enabled = cuisineOption.isNotBlank(),
                    modifier = Modifier.height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("New")
                }
            }

            // method to cook
            // have to add option to modify them and modify the fat it adds per 100g
            // do later cba atm
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ){
                DropdownTextField(
                    modifier = Modifier.weight(1f),
                    label = "Method",
                    value = methodOption,
                    options = methodOptions,
                    onValueChange = { methodOption = it }
                )

                FilledTonalButton(
                    onClick = {
                        val name = methodOption.trim()
                        if (name.isNotEmpty()){
                            viewModel.saveMethod(
                                onSave = {
                                    viewModel.showMessage(
                                        if (it) {
                                            "Cooking method saved"
                                        } else {
                                            "Method is already in cooking methods"
                                        }
                                    )
                                },
                                method = CookingMethod(methodName = name, fatAdded = 0f)
                            )
                        }
                    },
                    enabled = methodOption.isNotBlank(),
                    modifier = Modifier.height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Add")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                NumberField(
                    label = "Cook time (min)",
                    value = cookTime,
                    onValueChange = { cookTime = it },
                    modifier = Modifier.weight(1f),
                )
                NumberField(
                    label = "Serves",
                    value = servesAmnt,
                    onValueChange = { servesAmnt = it },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        SectionCard(title = "Ingredients") {
            IngredientsEditor(
                ingredients = ingredients,
                allIngredients = allIngredients,
                onNewIngredient = { viewModel.addIngredientByName(it)}
            )
        }

        SectionCard(title = "Steps"){
            StepsEditor(steps)
        }

        SectionCard(title = "Misc") {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MacroTile("kcal", roundNumber(calculated.calories), Modifier.weight(1f))
                MacroTile("Protein", "${roundNumber(calculated.protein)} g", Modifier.weight(1f))
                MacroTile("Carbs", "${roundNumber(calculated.carbs)} g", Modifier.weight(1f))
                MacroTile("Fat", "${roundNumber(calculated.fat)} g", Modifier.weight(1f))
                MacroTile("Fibre", "${roundNumber(calculated.fibre)} g", Modifier.weight(1f))
            }

            InfoRow("Price", roundNumber(calculatePrice(numbers)))

            HorizontalDivider()

            // numbers typed here override the worked out ones, in case macros are provided with the recipe you're trying to enter
            Text(
                text = "Override macros, leave empty to use the ones above",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NumberField(
                    label = "Calories",
                    value = ownCalories,
                    onValueChange = { ownCalories = it },
                    modifier = Modifier.weight(1f)
                )
                NumberField(
                    label = "Protein (g)",
                    value = ownProtein,
                    onValueChange = { ownProtein = it },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NumberField(
                    label = "Carbs (g)",
                    value = ownCarbs,
                    onValueChange = { ownCarbs = it },
                    modifier = Modifier.weight(1f)
                )
                NumberField(
                    label = "Fat (g)",
                    value = ownFat,
                    onValueChange = { ownFat = it },
                    modifier = Modifier.weight(1f)
                )
            }

            NumberField(
                label = "Fibre (g)",
                value = ownFibre,
                onValueChange = { ownFibre = it },
                modifier = Modifier.fillMaxWidth(0.5f)
            )
        }

        SectionCard(title = "Notes") {
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                shape = RoundedCornerShape(16.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            FilledTonalButton(
                onClick = {
                    val recipe = Recipe(
                        recipeId = editingId ?: 0,
                        recipeName = name.trim(),
                        cookTimeMinutes = cookTime.toNumber()?.toInt() ?: 0,
                        servings = (servesAmnt.toNumber()?.toInt() ?: 1).coerceAtLeast(1),
                        notes = notes.ifBlank { null },
                        overrideCalories = ownCalories.toNumber(),
                        overrideProtein = ownProtein.toNumber(),
                        overrideCarbs = ownCarbs.toNumber(),
                        overrideFat = ownFat.toNumber(),
                        overrideFibre = ownFibre.toNumber()
                    )

                    viewModel.saveRecipe(
                        recipe = recipe,
                        cuisine = cuisineOption.trim(),
                        method = methodOption.trim(),
                        lines = ingredients.toList(),
                        steps = steps.map {it.text},
                    )

                    // clear all fields, the lists above were copied when saving so this is safe
                    name = ""
                    cuisineOption = ""
                    methodOption = ""
                    cookTime = ""
                    servesAmnt = ""
                    notes = ""
                    ownCalories = ""
                    ownProtein = ""
                    ownCarbs = ""
                    ownFat = ""
                    ownFibre = ""
                    ingredients.clear()
                    steps.clear()
                    editingId = null
                },
                enabled = name.isNotBlank(),
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Save recipe")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownField(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    options: List<String>,
    onChange: (String) -> Unit // callback for selected value
){
    var expanded by remember {mutableStateOf(false)}

    // Reference, see reference.md
    ExposedDropdownMenuBox(
        expanded = expanded,
        modifier = modifier,
        onExpandedChange = {expanded = it}
    ) {
        OutlinedTextField(
            label = {Text(label)},
            value = value,
            onValueChange = {},
            readOnly = true,
            modifier = modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable)
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {Text(option)},
                    onClick = {
                        onChange(option)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
fun SectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)){
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Surface(
            modifier = modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(24.dp),
            shadowElevation = 1.dp,
        ) {
            Column(
                modifier = modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content
            )
        }
    }
}

@Composable
fun NumberField(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier,
    )
}

@Composable
fun IngredientsEditor(
    ingredients: MutableList<IngredientItem>,
    allIngredients: List<Ingredients>,
    onNewIngredient: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var ingrName by remember { mutableStateOf("") }
    var ingrAmount by remember { mutableStateOf("") }
    var ingrUnit by remember { mutableStateOf(IngredientUnit.G) }

    val canAdd = ingrName.isNotBlank() && ingrAmount.isNotBlank()

    // type the ingredient, matching ones from the ingredients tab show as suggestions
    DropdownTextField(
        value = ingrName,
        onValueChange = { ingrName = it },
        label = "Ingredients",
        options = allIngredients.map { it.name }
    )

    // separate row under for amount & units to fit all components
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        NumberField(
            label = "Amount",
            value = ingrAmount,
            onValueChange = { ingrAmount = it },
            modifier = modifier.weight(1f)
        )
        DropdownField(
            modifier = modifier.weight(1f),
            label = "Unit",
            value = ingrUnit.symbol,
            options = IngredientUnit.entries.map { it.symbol },
            onChange = { selected ->
                ingrUnit = IngredientUnit.entries.first { it.symbol == selected }
            }
        )
        FilledTonalButton(
            onClick = {
                val typedName = ingrName.trim()
                val existing = allIngredients.firstOrNull { it.name.equals(typedName, ignoreCase = true) }

                // a name that is not in the ingredients tab yet gets added there too
                if (existing == null) {
                    onNewIngredient(typedName)
                }

                // if it already existed, use its spelling
                ingredients.add(IngredientItem(existing?.name ?: typedName, ingrAmount, ingrUnit))
                ingrName = "" // clear ingredient name & amount
                ingrAmount = "" // keep ingredient unit as you will often reuse it
            },
            enabled = canAdd,
            modifier = modifier.height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Add")
        }
    }

    // list of ingredients already added
    if (ingredients.isNotEmpty()) {
        HorizontalDivider()
    }
    ingredients.forEach { item ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.name,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = "${item.amount} ${item.unit.symbol}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            IconButton(
                onClick = { ingredients.remove(item) },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    painterResource(R.drawable.close_image),
                    contentDescription = "Remove ${item.name}",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// text field where you type an ingredient and get suggestions under it
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DropdownTextField(
    value: String,
    onValueChange: (String) -> Unit,
    options: List<String>,
    label: String,
    modifier: Modifier = Modifier
) {

    var expanded by remember { mutableStateOf(false) }

    val typed = value.trim()
    val suggestions = if (typed.isEmpty()) {
        emptyList()
    } else {
        options // a name that is already typed in full is left out
            .filter { it.contains(typed, ignoreCase = true) && !it.equals(typed, ignoreCase = true) }
            .take(5) // limit to 5
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        modifier = modifier.fillMaxWidth(),
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            label = { Text(label) },
            value = value,
            onValueChange = {
                onValueChange(it)
                expanded = true // show suggestions while typing
            },
            singleLine = true,
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable)
                .fillMaxWidth()
        )

        if (suggestions.isNotEmpty()) {
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                suggestions.forEach { suggestion ->
                    DropdownMenuItem(
                        text = { Text(suggestion) },
                        onClick = {
                            onValueChange(suggestion)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}



private fun <T> MutableList<T>.move(from: Int, to: Int) {
    add(to, removeAt(from))
}

@Composable
private fun StepsEditor(steps: MutableList<StepItem>, modifier: Modifier = Modifier){
    var stepText by rememberSaveable {mutableStateOf("")}

    var editingId by rememberSaveable {mutableStateOf<Int?>(null) }
    val isEditing = editingId != null

    fun clearTextField(){
        stepText = ""
        editingId = null
    }

    OutlinedTextField(
        value = stepText,
        onValueChange = {stepText = it },
        label = {Text("New step")},
        placeholder = {Text("Add milk...", color= MaterialTheme.colorScheme.onSurfaceVariant)},
        modifier = Modifier.fillMaxWidth(),
        minLines = 2,
        shape = RoundedCornerShape(16.dp)
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        if (isEditing){
            FilledTonalButton(
                onClick = { clearTextField()},
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f).height(48.dp),
            ) {
                Text("Cancel")
            }
        }

        // save button
        FilledTonalButton(
            onClick = {
                val id = editingId
                if (id == null) {
                    val newId = (steps.maxOfOrNull { it.id } ?: 0) + 1 // get biggest id else 0, +1
                    steps.add(StepItem(newId, stepText.trim()))
                } else {
                    steps.firstOrNull {it.id == id }?.text = stepText
                }

                clearTextField()
            },
            enabled = stepText.isNotBlank(),
            modifier = Modifier.weight(1f).height(48.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            if (isEditing) {
                Text("Save")
            } else {
                Text("Add step")
            }
        }
    }

    if (steps.isNotEmpty()) {
        HorizontalDivider()
    }

    var draggingId by remember {mutableStateOf<Int?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    val stepHeight = remember { mutableStateMapOf<Int, Int>() } // map each step container to its height

    LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp)){
        itemsIndexed(steps, key = { _, step -> step.id} ){ index, step -> // each item is identified with key step.id

            Surface(
                color = when {
                    editingId == step.id -> MaterialTheme.colorScheme.secondaryContainer
                    draggingId == step.id -> MaterialTheme.colorScheme.secondaryContainer
                    else -> Color.Transparent
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
                    .onSizeChanged {stepHeight[step.id] = it.height} // save each item height to map
                    .zIndex(if (draggingId != step.id) 1f else 0f) // let dragged row appear above others
                    .graphicsLayer( // a separate layer for drawing the item
                        // translationY = y position for given element
                        translationY = if (draggingId == step.id) dragOffsetY else 0f
                    )
                    .then( // attach a modifier
                        // if row not being dragged, animate item so it slides to new position
                        if (draggingId != step.id) Modifier.animateItem() else Modifier
                    ),
                shadowElevation = if (draggingId == step.id) 4.dp else 0.dp
            ) {
                Row(
                    modifier = Modifier.padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        painterResource(R.drawable.move_image),
                        contentDescription = "Move step",
                        modifier = Modifier.size(20.dp).weight(0.1f)
                            .pointerInput(step.id){
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        draggingId = step.id // which step by key are we trying to drag
                                        dragOffsetY = 0f
                                    },
                                    onDragEnd = {
                                        draggingId = null
                                        dragOffsetY = 0f
                                    },
                                    onDragCancel = {
                                        draggingId = null
                                        dragOffsetY = 0f
                                    },
                                    onDrag = {change, dragAmount ->
                                        // mark pointer event as handled so no other gestures can accept it
                                        change.consume()

                                        dragOffsetY += dragAmount.y

                                        // starting index of step we're dragging
                                        val from = steps.indexOfFirst { draggingId == it.id }

                                        if (from == -1){
                                            return@detectDragGesturesAfterLongPress
                                        }

                                        // if dragging up then stepIndex +1, else stepIndex -1
                                        val to = if (dragOffsetY > 0) from + 1 else from -1

                                        // get height of the neighbour we're dragging towards
                                        val neighbour = steps.getOrNull(to)
                                        val neighbourHeight = stepHeight[neighbour?.id]?.toFloat() ?: return@detectDragGesturesAfterLongPress

                                        // if distance of drag is more than 1/2 of neighbourHeight
                                        if (abs(dragOffsetY) > neighbourHeight / 2f){
                                            steps.move(from, to)

                                            // new value for dragOffset after each swap
                                            dragOffsetY -= (to - from) * neighbourHeight
                                        }
                                    }
                                )
                            }
                    )

                    // Step number indicator
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center){
                            Text(
                                text = "${index + 1}",
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    // step text
                    Text(
                        text = step.text,
                        modifier = Modifier.weight(1f).padding(horizontal = 10.dp)
                    )

                    // edit button
                    IconButton(
                        onClick = {
                            stepText = step.text
                            editingId = step.id
                        },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            painterResource(R.drawable.edit),
                            contentDescription = "Edit step ${index +1}",
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // remove button
                    IconButton(
                        onClick = {
                            steps.removeAll {it.id == step.id} // find matching id and remove it
                            if (editingId == step.id){
                                clearTextField()
                            }
                        },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            painterResource(R.drawable.close_image),
                            contentDescription = "Remove step ${index +1}",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}