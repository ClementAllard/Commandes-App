package com.example.appcommandesmarchenoel.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.appcommandesmarchenoel.ui.components.CommandDeleteDialog
import com.example.appcommandesmarchenoel.ui.components.OrderHistoryItem
import com.example.appcommandesmarchenoel.ui.components.SalesSummaryCard
import com.example.appcommandesmarchenoel.ui.viewmodel.DrinkViewModel
import java.time.format.DateTimeFormatter

@Composable
fun CommandeListByDayLandscape(viewModel: DrinkViewModel, navController: NavController) {
    var isNavigatingBack by remember { mutableStateOf(false) }
    val commandes by viewModel.commandesByDay.collectAsState()
    val currentDay by viewModel.currentDay.collectAsState()
    val availableDays by viewModel.availableDays.collectAsState()
    var commandesToDelete by remember { mutableStateOf<List<com.example.appcommandesmarchenoel.data.entity.Commande>?>(null) }
    val sortedDays = availableDays.sorted()
    val currentIndex = currentDay?.let { sortedDays.indexOf(it) } ?: -1

    // --- Restaurer le dernier jour ou toutes les commandes au lancement ---
    LaunchedEffect(Unit) {
        viewModel.restoreLastViewedDayOrAll()
    }

    Row(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        // --- Colonne gauche : Historique des commandes ---
        Column(modifier = Modifier.weight(1.5f).fillMaxHeight()) {

            // --- Barre de navigation des jours ---
            Row(modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { viewModel.showAllCommandes() },
                    enabled = currentDay != null
                ) {
                    Text("Toutes")
                }
                Spacer(modifier = Modifier.weight(1f))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = { viewModel.showPreviousDay() },
                        enabled = currentDay != null
                    ) { Text("<") }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = currentDay?.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) ?: "Toutes",
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = { viewModel.showNextDay() },
                        enabled = currentDay == null && sortedDays.isNotEmpty() ||
                                (currentDay != null && currentIndex < sortedDays.lastIndex)
                    ) { Text(">") }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(end = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(commandes.groupBy { it.timestamp }.toSortedMap(reverseOrder()).toList()) { (timestamp, listeCommandes) ->
                    OrderHistoryItem(
                        commandes = listeCommandes,
                        currentDay = currentDay,
                        onEdit = { viewModel.startEditCommande(listeCommandes); navController.navigate("selection") },
                        onDelete = { commandesToDelete = listeCommandes },
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // --- Colonne droite : résumé et boutons ---
        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
            SalesSummaryCard(
                commandes = commandes,
                currentDay = currentDay,
                modifier = Modifier.fillMaxWidth().weight(1f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { if (!isNavigatingBack) { isNavigatingBack = true; navController.popBackStack() } },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isNavigatingBack
            ) { Text("Retour") }

            val context = LocalContext.current
            Button(
                onClick = { viewModel.exportAllSalesLegacy(context) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Télécharger l'historique") }
        }
    }

    commandesToDelete?.let {
        CommandDeleteDialog(
            commandes = it,
            viewModel = viewModel,
            onConfirm = { commandesToDelete = null },
            onDismiss = { commandesToDelete = null }
        )
    }
}