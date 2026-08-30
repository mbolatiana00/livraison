package com.example.livraisonia.data.local.datastore


import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "livreur_prefs")

/**
 * Wrapper autour de DataStore pour persister les infos de session du livreur.
 */
class UserPreferences(private val context: Context) {

    companion object {
        private val KEY_TOKEN = stringPreferencesKey("auth_token")
        private val KEY_LIVREUR_ID = stringPreferencesKey("livreur_id")
        private val KEY_LIVREUR_NOM = stringPreferencesKey("livreur_nom")
        private val KEY_LIVREUR_PHONE = stringPreferencesKey("livreur_phone")
        private val KEY_STATUT = stringPreferencesKey("livreur_statut")
    }

    val authToken: Flow<String?> = context.dataStore.data.map { it[KEY_TOKEN] }
    val livreurId: Flow<String?> = context.dataStore.data.map { it[KEY_LIVREUR_ID] }
    val livreurNom: Flow<String?> = context.dataStore.data.map { it[KEY_LIVREUR_NOM] }
    val livreurPhone: Flow<String?> = context.dataStore.data.map { it[KEY_LIVREUR_PHONE] }
    val statut: Flow<String?> = context.dataStore.data.map { it[KEY_STATUT] }

    suspend fun saveSession(
        token: String,
        livreurId: Int,
        nom: String,
        phone: String?
    ) {
        context.dataStore.edit { prefs ->
            prefs[KEY_TOKEN] = token
            prefs[KEY_LIVREUR_ID] = livreurId.toString()
            prefs[KEY_LIVREUR_NOM] = nom
            prefs[KEY_LIVREUR_PHONE] = phone as String
        }
    }

    suspend fun updateStatut(statut: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_STATUT] = statut
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }
}
