package com.example.currencyconverter.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository(context: Context) {
    private val store = context.applicationContext.dataStore

    private val fromKey = stringPreferencesKey("from_currency")
    private val toKey = stringPreferencesKey("to_currency")

    val fromCurrencyCode: Flow<String> = store.data.map { it[fromKey] ?: "RUB" }
    val toCurrencyCode: Flow<String> = store.data.map { it[toKey] ?: "USD" }

    suspend fun setFrom(code: String) {
        store.edit { it[fromKey] = code }
    }

    suspend fun setTo(code: String) {
        store.edit { it[toKey] = code }
    }
}