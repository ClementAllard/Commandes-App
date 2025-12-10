package com.example.appcommandesmarchenoel.ui.viewmodel

import android.content.Context
import android.os.Environment
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appcommandesmarchenoel.data.dao.CommandeDao
import com.example.appcommandesmarchenoel.data.entity.Commande
import com.example.appcommandesmarchenoel.data.model.Drink
import com.example.appcommandesmarchenoel.data.preferences.UserPreferences
import com.example.appcommandesmarchenoel.data.repository.DrinkRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.threeten.bp.LocalDate
import org.threeten.bp.ZoneId
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

class DrinkViewModel(private val dao: CommandeDao) : ViewModel() {
    val selections: SnapshotStateMap<Drink, Int> = mutableStateMapOf()
    var tableNumber: Int = 0
    var editingCommand: List<Commande>? by mutableStateOf(null)
    private val _allCommandes = MutableStateFlow<List<Commande>>(emptyList())
    val allCommandes: StateFlow<List<Commande>> = _allCommandes

    private val _commandesByDay = MutableStateFlow<List<Commande>>(emptyList())
    val commandesByDay: StateFlow<List<Commande>> = _commandesByDay

    init {
        viewModelScope.launch {
            dao.getAll().collect { commandes ->
                _allCommandes.value = commandes
            }
        }
        // --- Commandes de test - DEV only ---
        //insertDummyCommandes()
    }

    private fun getDayRange(date: LocalDate): Pair<Long, Long> {
        val start = date.atTime(8, 0)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        val end = start + 24L * 60 * 60 * 1000
        return start to end
    }

    private var dayJob: Job? = null

    fun loadDay(date: LocalDate) {
        dayJob?.cancel()

        dayJob = viewModelScope.launch {
            val (start, end) = getDayRange(date)

            dao.getByDay(start, end).collect { list ->
                _commandesByDay.value = list
            }
        }
    }

    fun addDrink(drink: Drink) {
        selections[drink] = (selections[drink] ?: 0) + 1
    }

    fun removeDrink(drink: Drink) {
        val current = selections[drink] ?: return
        if (current > 1) selections[drink] = current - 1
        else selections.remove(drink)

        if (selections.isEmpty()) {
            editingCommand = null
        }
    }

    fun reset() {
        selections.clear()
        editingCommand = null
    }

    fun saveCommande() {
        viewModelScope.launch {
            val currentEditing = editingCommand

            if (currentEditing != null) {
                currentEditing.forEach { dao.delete(it) }
                editingCommand = null
            }

            val timestamp = System.currentTimeMillis()

            selections.forEach { (drink, qty) ->
                dao.insert(
                    Commande(
                        drinkName = drink.name,
                        price = drink.price,
                        quantity = qty,
                        timestamp = timestamp,
                        tableNumber = tableNumber
                    )
                )
            }
            reset()
        }
    }

    fun deleteCommande(commande: Commande) {
        viewModelScope.launch {
            dao.delete(commande)
        }
    }

    fun startEditCommande(commandes: List<Commande>) {
        editingCommand = commandes
        tableNumber = commandes.firstOrNull()?.tableNumber ?: 0
        selections.clear()
        commandes.forEach { cmd ->
            val drink = DrinkRepository.drinks.firstOrNull { it.name == cmd.drinkName }
            if (drink != null) {
                selections[drink] = cmd.quantity
            }
        }
    }

    fun exportAllSalesLegacy(context: Context) {
        viewModelScope.launch {
            val list = allCommandes.first()  // Récupère toutes les commandes
            val userName = UserPreferences.getUserName(context).first() ?: "inconnu"
            val safeName = userName.replace(" ", "_")

            if (list.isEmpty()) return@launch

            val csvBuilder = StringBuilder()
            csvBuilder.append("Boisson;Prix;Quantité;Total;Date;Table;Vendeur\n")

            // --- Détail des commandes ---
            list.forEach { c ->
                val total = c.price * c.quantity
                val date = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                    .format(c.timestamp)
                csvBuilder.append("${c.drinkName};${c.price};${c.quantity};${"%.2f".format(total)};$date;${c.tableNumber};${safeName}\n")
            }

            // --- Totaux par boisson ---
            csvBuilder.append("\nBoisson;Quantité Totale;Prix Total;Vendeur\n")
            val totalsParBoisson = list.groupBy { it.drinkName }
                .mapValues { entry ->
                    val quantity = entry.value.sumOf { it.quantity }
                    val total = entry.value.sumOf { it.quantity * it.price }
                    quantity to total
                }

            totalsParBoisson.forEach { (drinkName, pair) ->
                val (quantity, total) = pair
                csvBuilder.append("$drinkName;$quantity;${"%.2f".format(total)};${safeName}\n")
            }

            // --- Total général ---
            val totalGlobal = list.sumOf { it.price * it.quantity }
            csvBuilder.append("\nTOTAL GLOBAL;;${"%.2f".format(totalGlobal)}\n")

            saveCsvLegacy(context, csvBuilder.toString())
        }
    }

    private fun saveCsvLegacy(context: Context, csv: String) {
        viewModelScope.launch {
            try {
                val userName = UserPreferences.getUserName(context).first() ?: "inconnu"
                val safeName = userName.replace(" ", "_")

                val downloadsFolder = Environment
                    .getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)

                if (!downloadsFolder.exists()) downloadsFolder.mkdirs()

                val filename = "ventes_marche_noel_${safeName}.csv"
                val file = File(downloadsFolder, filename)

                file.writeText(csv)

                Toast.makeText(
                    context,
                    "Historique exporté : ${file.absolutePath}",
                    Toast.LENGTH_LONG
                ).show()

            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Erreur export : ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
                e.printStackTrace()
            }
        }
    }

    fun insertDummyCommandes() {
        val now = System.currentTimeMillis()
        val dummyList = listOf(
            Commande(
                id = 0,
                drinkName = "Dummy Coca",
                quantity = 2,
                price = 2.5,
                tableNumber = 1,
                timestamp = now - 2 * 60 * 60 * 1000 // 2 heures avant
            ),
            Commande(
                id = 0,
                drinkName = "Dummy Coca",
                quantity = 2,
                price = 2.5,
                tableNumber = 1,
                timestamp = now + 2 * 60 * 60 * 1000 // 2 heures après
            ),
            Commande(
                id = 0,
                drinkName = "Dummy Fanta",
                quantity = 1,
                price = 2.0,
                tableNumber = 2,
                timestamp = now - 24 * 60 * 60 * 1000 // hier
            ),
            Commande(
                id = 0,
                drinkName = "Dummy Fanta",
                quantity = 1,
                price = 2.0,
                tableNumber = 2,
                timestamp = now + 24 * 60 * 60 * 1000 // demain
            ),
            Commande(
                id = 0,
                drinkName = "Dummy Eau",
                quantity = 3,
                price = 1.5,
                tableNumber = 3,
                timestamp = now // aujourd'hui
            )
        )

        dummyList.forEach {
            viewModelScope.launch {
                dao.insert(it)
            }
        }
    }
}