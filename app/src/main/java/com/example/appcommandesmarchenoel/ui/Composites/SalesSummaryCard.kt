package com.example.appcommandesmarchenoel.ui.Composites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appcommandesmarchenoel.data.entity.Commande
import com.example.appcommandesmarchenoel.data.repository.DrinkRepository
import java.time.LocalDate

data class BoissonTotal(val name: String, val quantity: Int, val sousTotal: Double)

@Composable
fun SalesSummaryCard(commandes: List<Commande>, currentDay: LocalDate?, modifier: Modifier) {
    val total = remember(commandes) { commandes.sumOf { it.price * it.quantity } }

    val totalParBoisson: List<BoissonTotal> = remember(commandes) {
        commandes
            .groupBy { DrinkRepository.baseName(it.drinkName) }
            .map { (name, liste) ->
                BoissonTotal(name, liste.sumOf { it.quantity }, liste.sumOf { it.price * it.quantity })
            }
            .sortedBy { boisson -> DrinkRepository.sortIndex(boisson.name) }
    }

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text("Quantités vendues", style = MaterialTheme.typography.titleMedium)
            Divider(modifier = Modifier.padding(vertical = 4.dp))
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 200.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                items(totalParBoisson, key = { it.name }) { boisson ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(boisson.name, modifier = Modifier.weight(1f).padding(end = 8.dp))
                        Text("x${boisson.quantity} = ${"%.2f".format(boisson.sousTotal)}€")
                    }
                }
            }
        }
    }
    Spacer(modifier = Modifier.height(8.dp))
    val labelTotal = if (currentDay == null) "TOTAL GLOBAL" else "TOTAL DU JOUR"
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(55.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Text("$labelTotal = ${"%.2f".format(total)}€",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(12.dp)
        )
    }
}