package com.example.appcommandesmarchenoel.ui.screens

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.navigation.NavController
import com.example.appcommandesmarchenoel.ui.viewmodel.DrinkViewModel
import kotlinx.coroutines.launch

@Composable
fun MainPagerScreen(viewModel: DrinkViewModel, navController: NavController) {
    val pagerState = rememberPagerState(pageCount = { 2 })
    val scope = rememberCoroutineScope()
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    val goToSelection: () -> Unit = { scope.launch { pagerState.animateScrollToPage(0) } }
    val goToCommandes: () -> Unit = { scope.launch { pagerState.animateScrollToPage(1) } }

    BackHandler(enabled = pagerState.currentPage == 1) { goToSelection() }

    HorizontalPager(
        state = pagerState,
        beyondViewportPageCount = 1,
        modifier = Modifier.fillMaxSize()
    ) { page ->
        when (page) {
            0 -> if (isLandscape) {
                DrinkSelectionLandscape(
                    viewModel = viewModel,
                    navController = navController,
                    onOpenCommandes = goToCommandes
                )
            } else {
                DrinkSelectionPortrait(
                    viewModel = viewModel,
                    navController = navController,
                    onOpenCommandes = goToCommandes
                )
            }
            else -> if (isLandscape) {
                CommandeListByDayLandscape(viewModel = viewModel, onBack = goToSelection)
            } else {
                CommandeListByDayPortrait(viewModel = viewModel, onBack = goToSelection)
            }
        }
    }
}