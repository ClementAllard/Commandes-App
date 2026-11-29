package com.example.appcommandesmarchenoel.ui.Composites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AskUserNameDialog(
    onConfirm: (name: String, cashier: Boolean, tables: Boolean) -> Unit
) {
    var text by remember { mutableStateOf("") }
    var cashier by remember { mutableStateOf(false) }
    var tables by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = {},
        title = { Text("Bienvenue !") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Veuillez entrer votre nom :")
                TextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true
                )

                Text("Votre poste :")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = cashier, onClick = { cashier = true })
                    Text("Caisse")
                    Spacer(modifier = Modifier.width(16.dp))
                    RadioButton(selected = !cashier, onClick = { cashier = false })
                    Text("Serveur")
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
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (text.isNotBlank()) onConfirm(text.trim(), cashier, !cashier && tables)
                }
            ) { Text("OK") }
        }
    )
}