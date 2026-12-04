package com.nusapay.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val fullNameKey = stringPreferencesKey("full_name")
    private val emailKey = stringPreferencesKey("email")
    private val phoneKey = stringPreferencesKey("phone")
    private val pinKey = stringPreferencesKey("pin")

    val userFullName: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[fullNameKey] ?: "Pengguna Baru"
    }

    val userEmail: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[emailKey] ?: ""
    }

    val userPhone: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[phoneKey] ?: ""
    }

    suspend fun saveUserSession(fullName: String, phone: String, pin: String) {
        context.dataStore.edit { prefs ->
            prefs[fullNameKey] = fullName
            prefs[phoneKey] = phone
            prefs[pinKey] = pin
            prefs[emailKey] = "$phone@nusapay.id" // default dummy email
        }
    }

    suspend fun updateProfile(fullName: String, email: String, phone: String) {
        context.dataStore.edit { prefs ->
            prefs[fullNameKey] = fullName
            prefs[emailKey] = email
            prefs[phoneKey] = phone
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
