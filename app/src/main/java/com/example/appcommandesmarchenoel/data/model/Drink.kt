package com.example.appcommandesmarchenoel.data.model

import androidx.annotation.DrawableRes

data class Drink(
    val name: String,
    val price: Double,
    @DrawableRes val imageRes: Int? = null
)