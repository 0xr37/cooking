package com.example.cooking

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.excludeFromSystemGesture
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cooking.data.CookingViewModel
import com.example.cooking.ui.theme.CookingTheme

import com.example.cooking.screens.HomeScreen
import com.example.cooking.screens.CreateScreen
import com.example.cooking.screens.ViewScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CookingTheme {
                CookingApp()
            }
        }
    }
}

@PreviewScreenSizes
@Composable
fun CookingApp() {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.HOME) }

    val viewModel: CookingViewModel = viewModel()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel.message) {
        val text = viewModel.message

        if (text != null) {
            snackbarHostState.showSnackbar(text)
            viewModel.messageShown() // clear message in case of recomposition
        }
    }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestinations.entries.forEach {
                item(
                    icon = {
                        Icon(
                            painterResource(it.icon),
                            contentDescription = it.label
                        )
                    },
                    label = { Text(it.label) },
                    selected = it == currentDestination,
                    onClick = { currentDestination = it }
                )
            }
        }
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(snackbarHostState)}
        ) { innerPadding ->
            when (currentDestination){
                AppDestinations.HOME ->
                    HomeScreen(modifier = Modifier.padding(innerPadding))

                AppDestinations.CREATE ->
                    CreateScreen(viewModel, modifier = Modifier.padding(innerPadding))

                AppDestinations.VIEW ->
                    ViewScreen(
                        viewModel,
                        onEdit = {currentDestination = AppDestinations.CREATE},
                        modifier = Modifier.padding(innerPadding))
            }
        }
    }
}

enum class AppDestinations(
    val label: String,
    val icon: Int,
) {
    HOME("Home", R.drawable.ic_home),
    CREATE("Create", R.drawable.ic_favorite),
    VIEW("Recipes", R.drawable.ic_account_box),
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    CookingTheme {
        Greeting("Android")
    }
}