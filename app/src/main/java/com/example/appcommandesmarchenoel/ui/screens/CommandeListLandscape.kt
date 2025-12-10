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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.appcommandesmarchenoel.ui.components.CommandDeleteDialog
import com.example.appcommandesmarchenoel.ui.components.OrderHistoryItem
import com.example.appcommandesmarchenoel.ui.components.SalesSummaryCard
import com.example.appcommandesmarchenoel.ui.viewmodel.DrinkViewModel

@Composable
fun CommandeListScreenLandscape(viewModel: DrinkViewModel, navController: NavController) {
    var isNavigatingBack by remember { mutableStateOf(false) }
    val commandes by viewModel.allCommandes.collectAsState(initial = emptyList())
    var commandesToDelete by remember { mutableStateOf<List<com.example.appcommandesmarchenoel.data.entity.Commande>?>(null) }

    Row(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        // --- Colonne gauche : Historique des commandes ---
        Column(modifier = Modifier.weight(1.5f).fillMaxHeight()) {
            Text("Historique des commandes :", style = MaterialTheme.typography.titleLarge)

            LazyColumn(modifier = Modifier.fillMaxSize().padding(end = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(commandes.groupBy { it.timestamp }.toSortedMap(reverseOrder()).toList()) { (timestamp, listeCommandes) ->
                    OrderHistoryItem(
                        commandes = listeCommandes,
                        onEdit = { viewModel.startEditCommande(listeCommandes); navController.navigate("selection") },
                        onDelete = { commandesToDelete = listeCommandes }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // --- Colonne droite : Quantités vendues / Total global / Boutons ---
        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
            SalesSummaryCard(commandes = commandes, modifier = Modifier.fillMaxWidth().weight(1f))

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { viewModel.reset() }, modifier = Modifier.weight(1f).height(55.dp)) { Text("Effacer la commande") }
                Button(onClick = { /* Sauvegarder commande */ }, modifier = Modifier.weight(1f).height(55.dp)) { Text("Sauvegarder la commande") }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(onClick = { if (!isNavigatingBack) { isNavigatingBack = true; navController.popBackStack() } },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isNavigatingBack
            ) { Text("Retour") }

            val context = LocalContext.current
            Button(onClick = { viewModel.exportAllSalesLegacy(context) }, modifier = Modifier.fillMaxWidth()) { Text("Télécharger l'historique complet") }
        }
    }

    commandesToDelete?.let { CommandDeleteDialog(commandes = it, onConfirm = { commandesToDelete = null }, onDismiss = { commandesToDelete = null }) }
}