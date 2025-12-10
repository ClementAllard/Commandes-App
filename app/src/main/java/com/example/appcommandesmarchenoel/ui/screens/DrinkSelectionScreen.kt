package com.example.appcommandesmarchenoel.ui.screens

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.navigation.NavController
import com.example.appcommandesmarchenoel.ui.viewmodel.DrinkViewModel

@Composable
fun DrinkSelectionScreen(viewModel: DrinkViewModel, navController: NavController) {
    val configuration = LocalConfiguration.current

    if (configuration.orientation == Configuration.ORIENTATION_PORTRAIT) {
        DrinkSelectionPortrait(viewModel, navController)
    } else {
        DrinkSelectionLandscape(viewModel, navController)
    }
}