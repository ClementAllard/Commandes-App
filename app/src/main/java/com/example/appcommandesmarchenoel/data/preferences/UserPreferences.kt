package com.example.appcommandesmarchenoel.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.userDataStore by preferencesDataStore(name = "user_prefs")

object UserPreferences {
    private val USER_NAME = stringPreferencesKey("user_name")
    private val TABLES_ENABLED = booleanPreferencesKey("tables_enabled")
    private val CASHIER_MODE = booleanPreferencesKey("cashier_mode")

    fun getUserName(context: Context): Flow<String?> {
        return context.userDataStore.data.map { prefs ->
            prefs[USER_NAME]
        }
    }

    suspend fun saveUserName(context: Context, name: String) {
        context.userDataStore.edit { prefs ->
            prefs[USER_NAME] = name
        }
    }

    fun getTablesEnabled(context: Context): Flow<Boolean> {
        return context.userDataStore.data.map { prefs ->
            prefs[TABLES_ENABLED] ?: true
        }
    }

    suspend fun saveTablesEnabled(context: Context, enabled: Boolean) {
        context.userDataStore.edit { prefs ->
            prefs[TABLES_ENABLED] = enabled
        }
    }

    fun getCashierMode(context: Context): Flow<Boolean> {
        return context.userDataStore.data.map { prefs ->
            prefs[CASHIER_MODE] ?: false
        }
    }

    suspend fun saveCashierMode(context: Context, enabled: Boolean) {
        context.userDataStore.edit { prefs ->
            prefs[CASHIER_MODE] = enabled
        }
    }
}