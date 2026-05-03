package com.lottery.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.lottery.app.data.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferences(private val context: Context) {
    
    private object PreferencesKeys {
        val TOKEN = stringPreferencesKey("token")
        val USER = stringPreferencesKey("user")
    }
    
    val tokenFlow: Flow<String?> = context.dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.TOKEN]
        }
    
    val userFlow: Flow<User?> = context.dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.USER]?.let { json ->
                Gson().fromJson(json, User::class.java)
            }
        }
    
    fun getUserFlow(): Flow<User?> = userFlow
    
    val isLoggedInFlow: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.TOKEN] != null && preferences[PreferencesKeys.USER] != null
        }
    
    suspend fun getUser(): User? {
        return try {
            val json = context.dataStore.data.firstOrNull()?.get(PreferencesKeys.USER)
            json?.let { Gson().fromJson(it, User::class.java) }
        } catch (e: Exception) {
            null
        }
    }
    
    suspend fun saveToken(token: String) {
        context.dataStore.updateData { preferences ->
            preferences.toMutablePreferences().apply {
                set(PreferencesKeys.TOKEN, token)
            }
        }
    }
    
    suspend fun saveUser(user: User) {
        val json = Gson().toJson(user)
        context.dataStore.updateData { preferences ->
            preferences.toMutablePreferences().apply {
                set(PreferencesKeys.USER, json)
            }
        }
    }
    
    suspend fun clear() {
        context.dataStore.updateData { preferences ->
            preferences.toMutablePreferences().apply {
                clear()
            }
        }
    }
}
