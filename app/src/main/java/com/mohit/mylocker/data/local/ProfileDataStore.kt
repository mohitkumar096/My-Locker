package com.mohit.mylocker.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "profile")

@Singleton
class ProfileDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        val NAME = stringPreferencesKey("name")
        val EMAIL = stringPreferencesKey("email")
        val SHORT_INTRO = stringPreferencesKey("intro")
        val LONG_INTRO = stringPreferencesKey("long_intro")
        val IS_ONBOARDED = booleanPreferencesKey("is_onboarded")
        val LAST_BACKGROUND_TIME = longPreferencesKey("last_background_time")
        val APP_PIN = stringPreferencesKey("app_pin")
        val SECURITY_TYPE = stringPreferencesKey("security_type")
        val SECURITY_WARNING_DISMISSED = booleanPreferencesKey("security_warning_dismissed")
    }

    val name: Flow<String> = context.dataStore.data.map { it[NAME] ?: "" }
    val email: Flow<String> = context.dataStore.data.map { it[EMAIL] ?: "" }
    val shortIntro: Flow<String> = context.dataStore.data.map { it[SHORT_INTRO] ?: "" }
    val longIntro: Flow<String> = context.dataStore.data.map { it[LONG_INTRO] ?: "" }
    val isOnboarded: Flow<Boolean> = context.dataStore.data.map { it[IS_ONBOARDED] ?: false }
    val lastBackgroundTime: Flow<Long> =
        context.dataStore.data.map { it[LAST_BACKGROUND_TIME] ?: 0L }
    val appPin: Flow<String> = context.dataStore.data.map { Crypto.decrypt(it[APP_PIN] ?: "") }
    val securityType: Flow<String> = context.dataStore.data.map { it[SECURITY_TYPE] ?: "" }
    val securityWarningDismissed: Flow<Boolean> =
        context.dataStore.data.map { it[SECURITY_WARNING_DISMISSED] ?: false }

    suspend fun saveName(value: String) { context.dataStore.edit { it[NAME] = value } }
    suspend fun saveEmail(value: String) { context.dataStore.edit { it[EMAIL] = value } }
    suspend fun saveShortIntro(value: String) { context.dataStore.edit { it[SHORT_INTRO] = value } }
    suspend fun saveLongIntro(value: String) { context.dataStore.edit { it[LONG_INTRO] = value } }
    suspend fun setOnboarded(value: Boolean) { context.dataStore.edit { it[IS_ONBOARDED] = value } }
    suspend fun saveLastBackgroundTime(time: Long) {
        context.dataStore.edit { it[LAST_BACKGROUND_TIME] = time }
    }
    suspend fun saveAppPin(pin: String) { context.dataStore.edit { it[APP_PIN] = Crypto.encrypt(pin) } }
    suspend fun saveSecurityType(type: String) {
        context.dataStore.edit { it[SECURITY_TYPE] = type }
    }
    suspend fun dismissSecurityWarning() {
        context.dataStore.edit { it[SECURITY_WARNING_DISMISSED] = true }
    }
}