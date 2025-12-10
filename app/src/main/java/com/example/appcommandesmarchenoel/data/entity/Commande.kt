package com.example.appcommandesmarchenoel.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Commande(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val drinkName: String,
    val price: Double,
    val quantity: Int,
    val timestamp: Long,
    val tableNumber: Int
)