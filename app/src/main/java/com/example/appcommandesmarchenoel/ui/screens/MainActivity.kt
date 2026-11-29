package com.example.appcommandesmarchenoel.ui.screens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import com.example.appcommandesmarchenoel.data.database.AppDatabase
import com.example.appcommandesmarchenoel.ui.Composites.AskUserNameDialog
import com.example.appcommandesmarchenoel.ui.theme.AppCommandesMarcheNoelTheme
import com.example.appcommandesmarchenoel.ui.viewmodel.DrinkViewModel
import com.example.appcommandesmarchenoel.ui.viewmodel.DrinkViewModelFactory
import com.example.appcommandesmarchenoel.utils.DrinkImageCache

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "commandes.db"
        )
            .fallbackToDestructiveMigration()
            .build()

        val viewModelFactory = DrinkViewModelFactory(db.commandeDao())
        val viewModel: DrinkViewModel = ViewModelProvider(this, viewModelFactory)[DrinkViewModel::class.java]

        enableEdgeToEdge()
        hideSystemBars()
        setContent {
            val context = LocalContext.current
            var showNameDialog by remember { mutableStateOf(false) }
            var prefsLoaded by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                viewModel.loadPreferences(context)
                DrinkImageCache.preload(context)
                showNameDialog = viewModel.userName.isEmpty()
                prefsLoaded = true
            }

            CompositionLocalProvider(
                LocalDensity provides Density(
                    density = 2.5f,
                    fontScale = 1f
                )
            ) {
                AppCommandesMarcheNoelTheme {
                    if (showNameDialog) {
                        AskUserNameDialog { name, cashier, tables ->
                            viewModel.saveUserName(context, name)
                            viewModel.setCashierMode(context, cashier)
                            viewModel.setTablesEnabled(context, tables)
                            showNameDialog = false
                        }
                    }

                    val navController = rememberNavController()
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        if (prefsLoaded) {
                            NavHost(
                                navController = navController,
                                startDestination = "main",
                            ) {
                                composable("main") {
                                    MainPagerScreen(
                                        viewModel = viewModel,
                                        navController = navController
                                    )
                                }

                                composable("settings") {
                                    SettingsScreen(
                                        viewModel = viewModel,
                                        navController = navController
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun hideSystemBars() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }
}