package com.example.appcommandesmarchenoel.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.example.appcommandesmarchenoel.data.entity.Commande
import com.example.appcommandesmarchenoel.ui.viewmodel.DrinkViewModel

@Composable
fun CommandDeleteDialog(
    commandes: List<Commande>,
    viewModel: DrinkViewModel? = null,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Supprimer la commande") },
        text = { Text("Voulez-vous vraiment supprimer cette commande ?") },
        confirmButton = {
            TextButton(onClick = {
                viewModel?.let { commandes.forEach { c -> it.deleteCommande(c) } }
                onConfirm()
            }) {
                Text("Oui")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Non")
            }
        }
    )
}