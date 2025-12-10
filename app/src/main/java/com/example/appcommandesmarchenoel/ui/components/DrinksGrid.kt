package com.example.appcommandesmarchenoel.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appcommandesmarchenoel.data.model.Drink
import com.example.appcommandesmarchenoel.ui.viewmodel.DrinkViewModel
import com.example.appcommandesmarchenoel.utils.categoryForDrink
import com.example.appcommandesmarchenoel.utils.colorForPrice

@Composable
fun DrinksGrid(
    drinksList: List<Drink>,
    viewModel: DrinkViewModel,
    modifier: Modifier = Modifier
) {
    val drinksByPrice = drinksList.groupBy { categoryForDrink(it) }.toSortedMap()

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 110.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
    ) {
        drinksByPrice.forEach { (price, drinkList) ->
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    "Prix : ${"%.2f".format(price)}€",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            items(drinkList) { drink ->
                Button(
                    onClick = { viewModel.addDrink(drink) },
                    modifier = Modifier.aspectRatio(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = colorForPrice(drink.price))
                ) {
                    Text(drink.name, maxLines = 4)
                }
            }
        }
    }
}