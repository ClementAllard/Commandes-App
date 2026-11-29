package com.example.appcommandesmarchenoel.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.appcommandesmarchenoel.ui.Composites.CurrentOrderCard
import com.example.appcommandesmarchenoel.ui.Composites.SettingsIconButton
import com.example.appcommandesmarchenoel.ui.Composites.TableNumberDialog
import com.example.appcommandesmarchenoel.ui.Composites.TotalCard
import com.example.appcommandesmarchenoel.ui.components.DrinksGrid
import com.example.appcommandesmarchenoel.ui.viewmodel.DrinkViewModel

@Composable
fun DrinkSelectionLandscape(
    viewModel: DrinkViewModel,
    navController: NavController,
    onOpenCommandes: () -> Unit
) {
    var askTableNumber by remember { mutableStateOf(false) }
    val selections = viewModel.selections

    Box(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxSize().padding(12.dp)) {

            // --- Colonne gauche : grille des boissons ---
            DrinksGrid(
                drinksList = viewModel.visibleDrinks,
                viewModel = viewModel,
                modifier = Modifier.weight(1.2f).fillMaxHeight()
            )

            Spacer(modifier = Modifier.width(12.dp))

            // --- Colonne droite : commande + total + boutons ---
            Column(modifier = Modifier.weight(1f).fillMaxHeight()) {

                // Carte commande
                CurrentOrderCard(selections = selections, viewModel = viewModel, modifier = Modifier.weight(1f))

                Spacer(modifier = Modifier.height(8.dp))

                // Total
                val total = selections.entries.sumOf { (drink, count) -> drink.price * count }
                TotalCard(total = total, modifier = Modifier.fillMaxWidth())

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { viewModel.reset() },
                        modifier = Modifier.weight(1f).height(55.dp)
                    ) { Text("Effacer la commande") }

                    Button(
                        onClick = {
                            if (selections.isNotEmpty()) {
                                if (!viewModel.trySaveWithInputTable()) {
                                    if (viewModel.editingCommand != null) {
                                        viewModel.saveCommande()
                                    } else {
                                        askTableNumber = true
                                    }
                                }
                            }
                        },
                        modifier = Modifier.weight(1f).height(55.dp)
                    ) {
                        Text(if (viewModel.editingCommand != null) "Sauvegarder la modification" else "Sauvegarder la commande",
                            textAlign = TextAlign.Center)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = onOpenCommandes,
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) { Text("Voir toutes les commandes") }
            }
        }

        SettingsIconButton(
            onClick = { navController.navigate("settings") { launchSingleTop = true } },
            modifier = Modifier.align(Alignment.TopEnd).padding(4.dp)
        )
    }

    // --- Dialog numéro de table ---
    TableNumberDialog(
        showDialog = askTableNumber,
        onDismiss = { askTableNumber = false },
        onConfirm = { tableNum ->
            viewModel.tableNumber = tableNum
            viewModel.saveCommande()
            askTableNumber = false
        }
    )
}