package com.example.appcommandesmarchenoel.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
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
fun CommandeListScreenPortrait(viewModel: DrinkViewModel, navController: NavController) {
    var isNavigatingBack by remember { mutableStateOf(false) }
    val commandes by viewModel.allCommandes.collectAsState(initial = emptyList())
    var commandesToDelete by remember { mutableStateOf<List<com.example.appcommandesmarchenoel.data.entity.Commande>?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        Text("Historique des commandes :", style = MaterialTheme.typography.titleLarge)

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(commandes.groupBy { it.timestamp }.toSortedMap(reverseOrder()).toList()) { (timestamp, listeCommandes) ->
                OrderHistoryItem(
                    commandes = listeCommandes,
                    onEdit = { viewModel.startEditCommande(listeCommandes); navController.navigate("selection") },
                    onDelete = { commandesToDelete = listeCommandes }
                )
            }
        }

        // --- Dialog de confirmation pour supprimer une commande ---
        commandesToDelete?.let { CommandDeleteDialog(commandes = it, onConfirm = { commandesToDelete = null }, onDismiss = { commandesToDelete = null }) }

        // --- Quantités vendues par boisson et total global ---
        SalesSummaryCard(commandes = commandes, modifier = Modifier.fillMaxWidth().heightIn(min = 150.dp, max = 175.dp))

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { if (!isNavigatingBack) { isNavigatingBack = true; navController.popBackStack() } },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isNavigatingBack
        ) { Text("Retour") }

        val context = LocalContext.current
        Button(
            onClick = { viewModel.exportAllSalesLegacy(context) },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Télécharger l'historique complet") }
    }
}