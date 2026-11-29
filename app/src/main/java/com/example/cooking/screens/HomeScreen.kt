package com.example.cooking.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.cooking.R
import com.example.cooking.data.CookingViewModel
import androidx.core.content.edit

@SuppressLint("UseKtx")
@Composable
fun HomeScreen(
    viewModel: CookingViewModel,
    darkMode: Boolean?,
    onDarkModeChange: (Boolean?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("cooking_settings", 0) }
    var name by remember { mutableStateOf(prefs.getString("name", "") ?: "") }
    var nameDialog by remember { mutableStateOf(false) }
    val recipes by viewModel.recipes.collectAsState()
    val topIngredients by viewModel.topIngredients.collectAsState()

    val averageTime = if (recipes.isEmpty()) {
        0
    } else {
        recipes.map { it.recipe.cookTimeMinutes }.average().toInt()
    }

    val priced = recipes.filter { it.price > 0f }
    val averagePrice = if (priced.isEmpty()) {
        0f
    } else {
        priced.map { it.price }.average().toFloat()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            if (name.isBlank()) "Welcome!" else "Welcome, $name!",
            style = MaterialTheme.typography.headlineSmall
        )

        FilledTonalButton(onClick = { nameDialog = true }) {
            Text(if (name.isBlank()) "Set name" else "Change name")
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MacroTile(
                "Recipes",
                "${recipes.size}",
                Modifier.weight(1f)
            )
            MacroTile(
                "Avg. time",
                "$averageTime min",
                Modifier.weight(1f)
            )
            MacroTile(
                "Avg. price",
                averagePrice.toString().removeSuffix(".0"),
                Modifier.weight(1f)
            )
        }

        Text(
            "Top ingredients",
            style = MaterialTheme.typography.titleMedium
        )
        val maxCount = topIngredients.maxOfOrNull { it.count } ?: 1
        topIngredients.forEach { item ->
            Row(
                modifier = Modifier.fillMaxWidth().height(36.dp).semantics {
                    contentDescription = "${item.name}, used in ${item.count} recipes"
                },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(item.name, modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier.width((8 * item.count * 20 / maxCount).dp
                        .coerceAtLeast(8.dp))
                        .height(18.dp)
                        .background(
                            MaterialTheme.colorScheme.primary,
                            RoundedCornerShape(9.dp)
                        )
                )
                Text("${item.count}")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.dark_mode), modifier = Modifier.weight(1f))
            // no saved choice yet means the app follows the phone, so show the switch that way too
            Switch(checked = darkMode ?: isSystemInDarkTheme(), onCheckedChange = { onDarkModeChange(it) })
        }

        // shake to cook, only used while the Recipes tab is open
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.shake_to_cook))
                Text(
                    stringResource(R.string.shake_to_cook_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(checked = viewModel.shakeToCook, onCheckedChange = { viewModel.changeShakeToCook(it) })
        }
    }

    if (nameDialog) {
        var draft by remember(name) { mutableStateOf(name) }
        AlertDialog(
            onDismissRequest = { nameDialog = false },
            title = { Text("Name") },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    singleLine = true)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        name = draft.trim()
                        prefs.edit {
                            putString(
                                "name",
                                name
                            )
                        }
                        nameDialog = false
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        nameDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}