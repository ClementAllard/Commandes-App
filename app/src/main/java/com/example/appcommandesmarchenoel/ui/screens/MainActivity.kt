package com.example.appcommandesmarchenoel.ui.screens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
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
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import com.example.appcommandesmarchenoel.data.database.AppDatabase
import com.example.appcommandesmarchenoel.data.preferences.UserPreferences
import com.example.appcommandesmarchenoel.ui.components.AskUserNameDialog
import com.example.appcommandesmarchenoel.ui.theme.AppCommandesMarcheNoelTheme
import com.example.appcommandesmarchenoel.ui.viewmodel.DrinkViewModel
import com.example.appcommandesmarchenoel.ui.viewmodel.DrinkViewModelFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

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
        setContent {
            val context = LocalContext.current
            var showNameDialog by remember { mutableStateOf(false) }
            var savedName by remember { mutableStateOf<String?>(null) }

            LaunchedEffect(Unit) {
                savedName = UserPreferences.getUserName(context).first()
                showNameDialog = savedName == null
            }

            CompositionLocalProvider(
                LocalDensity provides Density(
                    density = 2.5f,
                    fontScale = 1f
                )
            ) {
                AppCommandesMarcheNoelTheme {
                    if (showNameDialog) {
                        AskUserNameDialog { name ->
                            lifecycleScope.launch {
                                UserPreferences.saveUserName(context, name)
                                savedName = name
                                showNameDialog = false
                            }
                        }
                    }

                    val navController = rememberNavController()
                    Scaffold { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = "selection",
                            modifier = Modifier.padding(innerPadding)
                        ) {
                            composable("selection") {
                                DrinkSelectionScreen(
                                    viewModel = viewModel,
                                    navController = navController
                                )
                            }

                            composable("commandes") {
                                CommandeListScreen(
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