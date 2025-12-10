package com.example.appcommandesmarchenoel.utils

import androidx.compose.ui.graphics.Color
import com.example.appcommandesmarchenoel.data.model.Drink
import kotlin.math.absoluteValue

val priceColors = mapOf(
    2.0 to Color(0xFFFFE066),
    2.5 to Color(0xFFFFA726),
    3.0 to Color(0xFFB0BEC5),
    3.5 to Color(0xFF3949AB),
    4.0 to Color(0xFF8E24AA),
    4.5 to Color(0xFF388E3C),
    5.0 to Color(0xFFD32F2F),
    8.0 to Color(0xFFD32F2F),
    9.0 to Color(0xFF64B5F6),
    11.0 to Color(0xFFF48FB1),
    17.0 to Color(0xFF616161)
)

fun colorForPrice(price: Double) = priceColors[price.absoluteValue] ?: Color.LightGray

fun categoryForDrink(drink: Drink): Double {
    return when (drink.name) {
        "Caution planche" -> 8.0
        "Caution rendue" -> 8.0
        else -> drink.price.absoluteValue
    }
}