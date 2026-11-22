package com.example.cooking.screens

import android.R.attr.label
import android.graphics.Outline
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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


private enum class ingredientUnit(val symbol: String){
    G("g"),
    LB("lb"),
    KG("kg"),
    OZ("oz"),
    TSP("tsp"),
    TBSP("tbsp"),
    PINCH("pinch"),
    LTR("ltr"),
    ML("ml")
}

private class ingredientItem{
    var name by mutableStateOf("")
    var amount by mutableStateOf("")
    var unit by mutableStateOf(ingredientUnit.G)
}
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

    var ingredients = rememberSaveable() { mutableStateListOf<ingredientItem>() }
    val ingredientOptions = listOf("Flour", "Milk", "Eggs")

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(state = rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text("Create & edit")

        //Reference: https://developer.android.com/develop/ui/compose/components/segmented-button
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, string ->
                SegmentedButton(
                    selected = selectedIndex == index,
                    onClick = {selectedIndex = index},
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = options.size
                    ),
                    label = { Text(string) }
                )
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

        SectionCard(
            title = "Ingredients"
        ) {
            ingredients.forEach { item ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

                    // row 1: ingredient name + remove button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DropdownField(
                            label = "Ingredient",
                            value = item.name.ifEmpty { "Select" },
                            options = ingredientOptions,
                            onChange = { item.name = it },
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { ingredients.remove(item) }) {
                            Icon(
                                painterResource(R.drawable.close_image),
                                contentDescription = "Remove ingredient",
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    // row 2: amount + unit
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        NumberField(
                            label = "Amount",
                            value = item.amount,
                            onValueChange = { item.amount = it },
                            modifier = Modifier.weight(1f),
                        )
                        DropdownField(
                            label = "Unit",
                            value = item.unit.symbol,
                            options = ingredientUnit.entries.map { it.symbol },
                            onChange = { selected ->
                                item.unit = ingredientUnit.entries.first { it.symbol == selected }
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = {ingredients.add(ingredientItem())},
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("+ Add ingredient")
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
                    }
                )
            }
        }
    }
}

@Composable
fun SectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)){
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content
            )
        }
    }
}

@Composable
private fun NumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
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
