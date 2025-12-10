package com.example.appcommandesmarchenoel.ui.screens

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.navigation.NavController
import com.example.appcommandesmarchenoel.ui.viewmodel.DrinkViewModel

@Composable
fun CommandeListScreen(viewModel: DrinkViewModel, navController: NavController) {
    val configuration = LocalConfiguration.current

    if (configuration.orientation == Configuration.ORIENTATION_PORTRAIT) {
        CommandeListByDayPortrait(viewModel, navController)
    } else {
        CommandeListByDayLandscape(viewModel, navController)
    }
}