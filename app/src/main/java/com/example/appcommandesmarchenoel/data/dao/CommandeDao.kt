package com.example.appcommandesmarchenoel.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.appcommandesmarchenoel.data.entity.Commande
import kotlinx.coroutines.flow.Flow

@Dao
interface CommandeDao {
    @Query("SELECT * FROM Commande ORDER BY timestamp DESC")
    fun getAll(): Flow<List<Commande>>

    @Query("""
    SELECT * FROM Commande
    WHERE timestamp >= :dayStart
      AND timestamp < :dayEnd
    ORDER BY timestamp DESC
""")
    fun getByDay(dayStart: Long, dayEnd: Long): Flow<List<Commande>>

    @Insert
    suspend fun insert(commande: Commande)

    @Delete
    suspend fun delete(commande: Commande)
}