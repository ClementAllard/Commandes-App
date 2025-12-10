package com.example.appcommandesmarchenoel.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.userDataStore by preferencesDataStore(name = "user_prefs")

object UserPreferences {
    private val USER_NAME = stringPreferencesKey("user_name")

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
}