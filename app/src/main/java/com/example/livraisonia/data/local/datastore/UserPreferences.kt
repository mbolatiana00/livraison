package com.example.livraisonia.data.local.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "livreur_prefs")

/**
 * Gère la persistance de la session de l'utilisateur connecté (livreur).
 * userId correspond à User.id (table users), pas à Driver.id — pour obtenir
 * le Driver.id, appeler GET /resto_api/drivers/me après connexion et
 * appeler saveDriverId().
 */
class UserPreferences(private val context: Context) {

    private object Keys {
        val TOKEN = stringPreferencesKey("token")
        val USER_ID = intPreferencesKey("user_id")
        val DRIVER_ID = intPreferencesKey("driver_id")
        val NOM = stringPreferencesKey("nom")
        val PHONE = stringPreferencesKey("phone")
    }

    val tokenFlow: Flow<String?> = context.dataStore.data.map { it[Keys.TOKEN] }
    val userIdFlow: Flow<Int?> = context.dataStore.data.map { it[Keys.USER_ID] }
    val driverIdFlow: Flow<Int?> = context.dataStore.data.map { it[Keys.DRIVER_ID] }

    val isLoggedInFlow: Flow<Boolean> = tokenFlow.map { !it.isNullOrBlank() }

    suspend fun saveSession(token: String, userId: Int, nom: String, phone: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TOKEN] = token
            prefs[Keys.USER_ID] = userId
            prefs[Keys.NOM] = nom
            prefs[Keys.PHONE] = phone
        }
    }

    suspend fun saveDriverId(driverId: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DRIVER_ID] = driverId
        }
    }

    suspend fun getTokenOnce(): String? = tokenFlow.first()

    suspend fun getDriverIdOnce(): Int? = driverIdFlow.first()

    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }
}