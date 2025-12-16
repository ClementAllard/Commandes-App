package com.example.appcommandesmarchenoel.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appcommandesmarchenoel.data.entity.Commande
import java.text.SimpleDateFormat
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import java.time.LocalDate

@Composable
fun OrderHistoryItem(
    commandes: List<Commande>,
    currentDay: LocalDate?,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val timestamp = commandes.firstOrNull()?.timestamp ?: return
    val dateFormat = if (currentDay == null) {
        SimpleDateFormat("dd/MM/yyyy HH:mm")
    } else {
        SimpleDateFormat("HH:mm")
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Table ${commandes.first().tableNumber} - ${dateFormat.format(timestamp)}",
                style = MaterialTheme.typography.titleMedium
            )

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Button(
                    onClick = onEdit,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                    contentPadding = PaddingValues(4.dp),
                    modifier = Modifier.height(30.dp)
                ) {
                    Text("Modifier", color = Color.White)
                }

                Button(
                    onClick = onDelete,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                    contentPadding = PaddingValues(4.dp),
                    modifier = Modifier.height(30.dp)
                ) {
                    Text("Supprimer", color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        val sortedCommandes = commandes.sortedBy { it.drinkName }
        sortedCommandes.forEach { commande ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("${commande.drinkName} x${commande.quantity}")
                Text("${"%.2f".format(commande.price * commande.quantity)}€")
            }
        }

        val totalCommande = commandes.sumOf { it.price * it.quantity }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Text("Total = ${"%.2f".format(totalCommande)}€", style = MaterialTheme.typography.bodyMedium)
        }

        Divider(modifier = Modifier.padding(vertical = 8.dp))
    }
}