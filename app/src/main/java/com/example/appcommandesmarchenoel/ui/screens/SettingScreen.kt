package com.example.appcommandesmarchenoel.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.appcommandesmarchenoel.data.preferences.UserPreferences
import com.example.appcommandesmarchenoel.ui.viewmodel.DrinkViewModel
import kotlinx.coroutines.flow.first

@Composable
fun SettingsScreen(viewModel: DrinkViewModel, navController: NavController) {
    val context = LocalContext.current
    var userName by remember { mutableStateOf(viewModel.userName) }
    var cashier by remember { mutableStateOf(viewModel.cashierMode) }
    var tables by remember { mutableStateOf(viewModel.tablesEnabled) }

    LaunchedEffect(Unit) {
        userName = UserPreferences.getUserName(context).first() ?: ""
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Paramètres", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = userName,
            onValueChange = { userName = it },
            label = { Text("Nom d'utilisateur") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Mode caisse")
                Text(
                    if (cashier) "Caisse : tickets vendus" else "Serveur : tickets reçus",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Switch(checked = cashier, onCheckedChange = { cashier = it })
        }

        if (!cashier) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Utiliser les numéros de table", modifier = Modifier.weight(1f))
                Switch(checked = tables, onCheckedChange = { tables = it })
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.weight(1f)
            ) { Text("Annuler") }

            Button(
                onClick = {
                    if (userName.isNotBlank()) {
                        viewModel.saveUserName(context, userName.trim())
                    }
                    viewModel.setCashierMode(context, cashier)
                    viewModel.setTablesEnabled(context, tables)
                    navController.popBackStack()
                },
                modifier = Modifier.weight(1f)
            ) { Text("Enregistrer") }
        }
    }
}