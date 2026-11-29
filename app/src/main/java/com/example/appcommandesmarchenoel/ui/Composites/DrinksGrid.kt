package com.example.appcommandesmarchenoel.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appcommandesmarchenoel.data.model.Drink
import com.example.appcommandesmarchenoel.data.model.DrinkOptions
import com.example.appcommandesmarchenoel.ui.Composites.DrinkOptionsDialog
import com.example.appcommandesmarchenoel.ui.viewmodel.DrinkViewModel
import com.example.appcommandesmarchenoel.utils.DrinkImageCache
import com.example.appcommandesmarchenoel.utils.categoryForDrink
import com.example.appcommandesmarchenoel.utils.colorForPrice
import kotlin.math.abs

@Composable
fun DrinksGrid(
    drinksList: List<Drink>,
    viewModel: DrinkViewModel,
    modifier: Modifier = Modifier
) {
    var optionsFor by remember { mutableStateOf<Drink?>(null) }
    val drinksByPrice = remember(drinksList) {
        drinksList.groupBy { categoryForDrink(it) }.toSortedMap()
    }

    val baseTextStyle = LocalTextStyle.current
    val labelStyle = remember(baseTextStyle) {
        baseTextStyle.copy(
            shadow = Shadow(
                color = Color.Black,
                offset = Offset(1f, 1f),
                blurRadius = 3f
            )
        )
    }

    val spacing = 8.dp
    val minCell = 110.dp

    BoxWithConstraints(modifier = modifier) {
        val columns = maxOf(1, ((maxWidth + spacing) / (minCell + spacing)).toInt())
        val cellSize = (maxWidth - spacing * (columns - 1)) / columns
        val rowsByPrice = remember(drinksByPrice, columns) {
            drinksByPrice.mapValues { balancedChunks(it.value, columns) }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(spacing)
        ) {
            rowsByPrice.forEach { (price, rows) ->
                item(key = "header_$price") {
                    val chipColor = colorForPrice(price)
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Prix : ${"%.2f".format(price)}€",
                            color = MaterialTheme.colorScheme.onBackground,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(chipColor.copy(alpha = 0.25f))
                                .border(2.dp, chipColor, RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }

                items(rows, key = { it.first().name }, contentType = { "row" }) { rowDrinks ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing, Alignment.CenterHorizontally)
                    ) {
                        rowDrinks.forEach { drink ->
                            DrinkCell(
                                drink = drink,
                                size = cellSize,
                                labelStyle = labelStyle,
                                onClick = {
                                    if (DrinkOptions.groups.containsKey(drink.name)) optionsFor = drink
                                    else viewModel.addDrink(drink)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    optionsFor?.let { drink ->
        DrinkOptionsDialog(
            drinkName = drink.name,
            groups = DrinkOptions.groups.getValue(drink.name),
            onConfirm = { choices ->
                viewModel.addDrink(drink.copy(name = "${drink.name} (${choices.joinToString(", ")})"))
                optionsFor = null
            },
            onDismiss = { optionsFor = null }
        )
    }
}

@Composable
private fun DrinkCell(
    drink: Drink,
    size: Dp,
    labelStyle: TextStyle,
    onClick: () -> Unit
) {
    val isTicket = drink.name.startsWith("Ticket")
    val label = if (isTicket) drink.name.removePrefix("Ticket ") else drink.name
    val longestWord = label.split(" ").maxOf { it.length }

    Box(
        modifier = Modifier
            .size(size)
            .clip(ButtonDefaults.shape)
            .background(colorForPrice(drink.price))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        drink.imageRes?.let { res ->
            DrinkImageCache.get(res)?.let { bitmap ->
                Image(
                    bitmap = bitmap,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    alpha = if (isTicket) 1f else 0.5f
                )
            }
        }
        Text(
            label.replace("-", "-\u200B"),
            color = MaterialTheme.colorScheme.onPrimary,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            fontSize = if (longestWord > 10) 12.sp else TextUnit.Unspecified,
            style = labelStyle,
            modifier = Modifier
                .align(if (isTicket) Alignment.BottomCenter else Alignment.Center)
                .padding(bottom = if (isTicket) 16.dp else 4.dp, start = 4.dp, end = 4.dp, top = 4.dp)
        )
        if (drink.price < 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 16.dp, end = 16.dp)
                    .size(24.dp)
                    .background(Color(0xFFD32F2F), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("−", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun <T> balancedChunks(items: List<T>, maxPerRow: Int): List<List<T>> {
    if (items.isEmpty()) return emptyList()
    val rows = (items.size + maxPerRow - 1) / maxPerRow
    val base = items.size / rows
    val extra = items.size % rows
    val center = (rows - 1) / 2.0
    val biggerRows = (0 until rows)
        .sortedBy { abs(it - center) }
        .take(extra)
        .toSet()
    var index = 0
    return List(rows) { r ->
        val count = base + if (r in biggerRows) 1 else 0
        items.subList(index, index + count).also { index += count }
    }
}