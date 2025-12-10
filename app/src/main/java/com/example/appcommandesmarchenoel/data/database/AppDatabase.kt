package com.example.appcommandesmarchenoel.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.appcommandesmarchenoel.data.dao.CommandeDao
import com.example.appcommandesmarchenoel.data.entity.Commande

@Database(entities = [Commande::class], version = 2)
abstract class AppDatabase : RoomDatabase() {
    abstract fun commandeDao(): CommandeDao
}