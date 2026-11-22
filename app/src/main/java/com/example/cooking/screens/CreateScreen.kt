package com.example.cooking.screens

import androidx.compose.foundation.layout.Arrangement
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

data class IngredientItem(
    val name: String,
    val amount: String,
    val unit: IngredientUnit
)
@Composable
fun CreateScreen(modifier: Modifier = Modifier){

    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }
    val options = listOf("Recipes", "Ingredients")

    var name by rememberSaveable{ mutableStateOf("") }

    val cuisineOptions = listOf("1", "2", "3")
    var cuisineOption by rememberSaveable {mutableStateOf(cuisineOptions.first())}

    var showNewCuisine by rememberSaveable { mutableStateOf(false)}

    val methodOptions = listOf("Oven", "Fried", "Air-fryer")
    var methodOption by rememberSaveable {mutableStateOf(methodOptions.first()) }

    var cookTime by rememberSaveable {mutableStateOf("") }
    var servesAmnt by rememberSaveable {mutableStateOf("") }

    val ingredients = remember { mutableStateListOf<IngredientItem>() }
    val ingredientOptions = listOf("Flour", "Milk", "Eggs")

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(state = rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        var titleMenuExpanded by remember { mutableStateOf(false) }

        Row(
            modifier = Modifier.fillMaxWidth(),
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
                DropdownField(
                    modifier = Modifier.weight(1f),
                    label = "Cuisine",
                    value = cuisineOption,
                    options = cuisineOptions,
                    onChange = { cuisineOption = it }
                )

                FilledTonalButton(
                    onClick = { showNewCuisine = true },
                    modifier = Modifier.height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("New")
                }
            }

            DropdownField(
                modifier = Modifier.fillMaxWidth(),
                label = "Method",
                value = methodOption,
                options = methodOptions,
                onChange = {methodOption = it}
            )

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
                ingredientOptions = ingredientOptions
            )
        }

        SectionCard(title = "Steps"){
            StepsEditor()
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
    ingredientOptions: List<String>,
    modifier: Modifier = Modifier
) {
    var ingrName by remember { mutableStateOf("") }
    var ingrAmount by remember { mutableStateOf("") }
    var ingrUnit by remember { mutableStateOf(IngredientUnit.G) }

    val canAdd = ingrName.isNotEmpty() && ingrAmount.isNotEmpty()

    // select ingredient
    DropdownField(
        modifier = Modifier.fillMaxWidth(),
        label = "Ingredient",
        value = ingrName.ifEmpty { "Select" },
        options = ingredientOptions,
        onChange = { ingrName = it }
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
                ingredients.add(IngredientItem(ingrName, ingrAmount, ingrUnit))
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

data class StepItem(
    val id: Int,
    var text: String
)

@Composable
private fun StepsEditor(modifier: Modifier = Modifier){
    var stepText by rememberSaveable {mutableStateOf("")}
    val steps = remember { mutableStateListOf<StepItem>() }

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
                modifier = Modifier.weight(1f)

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
                    clearTextField()
                } else {
                    steps[id].text = stepText
                    clearTextField()
                }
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

    Column(modifier = Modifier.fillMaxWidth()){
        steps.toList().forEachIndexed { index, step ->
            Surface(
                color = when {
                    editingId == index -> MaterialTheme.colorScheme.secondaryContainer
                    else -> Color.Transparent
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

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
                            editingId = index
                        },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_favorite),
                            contentDescription = "Edit step ${index +1}",
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // remove button
                    IconButton(
                        onClick = {
                            steps.removeAll {it.id == step.id} // find matching id and remove it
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