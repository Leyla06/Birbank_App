package com.example.birbank_app.data.local

import android.content.Context
import android.icu.number.NumberFormatter
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "session")

@Singleton
class SessionLocalDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore get() = context.sessionDataStore
    suspend fun getPhone(): String? = dataStore.data.first()[PHONE]
    suspend fun getPinHash(): Pair<String, String>? {
        val prefs = dataStore.data.first()
        val hash = prefs[PIN_HASH] ?: return null
        val salt = prefs[PIN_SALT] ?: return null
        return hash to salt
    }
    suspend fun isBiometricEnabled(): Boolean = dataStore.data.first()[BIOMETRIC] ?: false
    suspend fun getFailedAttempts(): Int = dataStore.data.first()[FAILED_ATTEMPTS] ?: 0
    suspend fun savePhone(phone: String) {
        dataStore.edit { it[PHONE] = phone }
    }
    suspend fun getFullName(): String? = dataStore.data.first()[FULL_NAME]

    suspend fun saveFullName(name: String) {
        dataStore.edit { it[FULL_NAME] = name }
    }
    suspend fun savePinHash(hash: String, salt: String) {
        dataStore.edit {
            it[PIN_HASH] = hash
            it[PIN_SALT] = salt
            it[FAILED_ATTEMPTS] = 0
        }
    }
    suspend fun setBiometricEnabled(enabled: Boolean) {
        dataStore.edit { it[BIOMETRIC] = enabled }
    }
    suspend fun setFailedAttempts(count: Int) {
        dataStore.edit { it[FAILED_ATTEMPTS] = count }
    }
    suspend fun clear() {
        dataStore.edit { it.clear() }
    }
    private companion object {
        val FULL_NAME = stringPreferencesKey("full_name")
        val PHONE = stringPreferencesKey("phone")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_SALT = stringPreferencesKey("pin_salt")
        val BIOMETRIC = booleanPreferencesKey("biometric_enabled")
        val FAILED_ATTEMPTS = intPreferencesKey("failed_attempts")
    }
}
