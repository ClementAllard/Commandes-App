package com.example.appcommandesmarchenoel

import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DrinkViewModel(private val dao: CommandeDao) : ViewModel() {
    val selections: SnapshotStateMap<Drink, Int> = mutableStateMapOf()
    var tableNumber: Int = 0
    private val _allCommandes = MutableStateFlow<List<Commande>>(emptyList())
    val allCommandes: StateFlow<List<Commande>> = _allCommandes

    init {
        viewModelScope.launch {
            dao.getAll().collect { commandes ->
                _allCommandes.value = commandes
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
    }

    fun reset() {
        selections.clear()
    }

    fun saveCommande() {
        val timestamp = System.currentTimeMillis()

        viewModelScope.launch {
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
}