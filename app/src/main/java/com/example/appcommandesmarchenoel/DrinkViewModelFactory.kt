package com.example.appcommandesmarchenoel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class DrinkViewModelFactory(private val dao: CommandeDao) :
        ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DrinkViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DrinkViewModel(dao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}