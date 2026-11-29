package com.example.appcommandesmarchenoel.ui.Composites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.appcommandesmarchenoel.data.entity.Commande
import com.example.appcommandesmarchenoel.data.repository.DrinkRepository
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Locale

@Composable
fun OrderHistoryItem(
    commandes: List<Commande>,
    currentDay: LocalDate?,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val timestamp = commandes.firstOrNull()?.timestamp ?: return
    val dateFormat = remember(currentDay) {
        if (currentDay == null) SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        else SimpleDateFormat("HH:mm", Locale.getDefault())
    }

    val sortedCommandes = remember(commandes) {
        commandes.sortedWith(
            compareBy(
                { DrinkRepository.isTicket(it.drinkName) },
                { if (DrinkRepository.isTicket(it.drinkName)) DrinkRepository.sortIndex(it.drinkName) else 0 },
                { it.drinkName }
            )
        )
    }
    val totalCommande = remember(commandes) { commandes.sumOf { it.price * it.quantity } }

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

        sortedCommandes.forEach { commande ->
            val base = DrinkRepository.baseName(commande.drinkName)
            val options = commande.drinkName
                .removePrefix(base)
                .trim()
                .removeSurrounding("(", ")")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("$base x${commande.quantity}")
                    if (options.isNotEmpty()) {
                        Text(
                            options,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("${"%.2f".format(commande.price * commande.quantity)}€")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Text("Total = ${"%.2f".format(totalCommande)}€", style = MaterialTheme.typography.bodyMedium)
        }

        Divider(modifier = Modifier.padding(vertical = 8.dp))
    }
}