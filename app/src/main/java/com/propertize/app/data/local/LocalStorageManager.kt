package com.propertize.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "propertize_prefs")

@Singleton
class LocalStorageManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val FAVORITES_KEY = stringPreferencesKey("favorites")
        private val RECENTLY_VIEWED_KEY = stringPreferencesKey("recently_viewed")
        private val DARK_MODE_KEY = booleanPreferencesKey("dark_mode")
        private val USER_NAME_KEY = stringPreferencesKey("user_name")
        private val USER_PHONE_KEY = stringPreferencesKey("user_phone")
        private val USER_TYPE_KEY = stringPreferencesKey("user_type")
        private val IS_LOGGED_IN_KEY = booleanPreferencesKey("is_logged_in")
    }

    suspend fun getUserName(): String? = context.dataStore.data.first()[USER_NAME_KEY]
    suspend fun getUserPhone(): String? = context.dataStore.data.first()[USER_PHONE_KEY]
    suspend fun getUserType(): String? = context.dataStore.data.first()[USER_TYPE_KEY]
    suspend fun isDarkMode(): Flow<Boolean> = context.dataStore.data.map { prefs -> prefs[DARK_MODE_KEY] ?: false }

    // User Profile
    val userName: Flow<String> = context.dataStore.data.map { prefs -> prefs[USER_NAME_KEY] ?: "" }
    val userPhone: Flow<String> = context.dataStore.data.map { prefs -> prefs[USER_PHONE_KEY] ?: "" }
    val userType: Flow<String> = context.dataStore.data.map { prefs -> prefs[USER_TYPE_KEY] ?: "" }
    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { prefs -> prefs[IS_LOGGED_IN_KEY] ?: false }

    suspend fun setUserName(name: String) {
        context.dataStore.edit { prefs -> prefs[USER_NAME_KEY] = name }
    }

    suspend fun setUserPhone(phone: String) {
        context.dataStore.edit { prefs -> prefs[USER_PHONE_KEY] = phone }
    }

    suspend fun setUserType(type: String) {
        context.dataStore.edit { prefs -> prefs[USER_TYPE_KEY] = type }
    }

    suspend fun setLoggedIn(loggedIn: Boolean) {
        context.dataStore.edit { prefs -> prefs[IS_LOGGED_IN_KEY] = loggedIn }
    }

    // Favorites
    val favorites: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[FAVORITES_KEY]?.split(",")?.filter { it.isNotBlank() }?.toSet() ?: emptySet()
    }

    suspend fun addFavorite(propertyId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[FAVORITES_KEY]?.split(",")?.filter { it.isNotBlank() }?.toMutableSet() ?: mutableSetOf()
            current.add(propertyId)
            prefs[FAVORITES_KEY] = current.joinToString(",")
        }
    }

    suspend fun removeFavorite(propertyId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[FAVORITES_KEY]?.split(",")?.filter { it.isNotBlank() }?.toMutableSet() ?: mutableSetOf()
            current.remove(propertyId)
            prefs[FAVORITES_KEY] = current.joinToString(",")
        }
    }

    // Recently Viewed
    val recentlyViewed: Flow<List<String>> = context.dataStore.data.map { prefs ->
        prefs[RECENTLY_VIEWED_KEY]?.split(",")?.filter { it.isNotBlank() }?.take(10) ?: emptyList()
    }

    suspend fun addRecentlyViewed(propertyId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[RECENTLY_VIEWED_KEY]?.split(",")?.filter { it.isNotBlank() }?.toMutableList() ?: mutableListOf()
            current.remove(propertyId)
            current.add(0, propertyId)
            val limited = current.take(10)
            prefs[RECENTLY_VIEWED_KEY] = limited.joinToString(",")
        }
    }

    // Dark Mode
    val isDarkMode: Flow<Boolean> = context.dataStore.data.map { prefs -> prefs[DARK_MODE_KEY] ?: false }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[DARK_MODE_KEY] = enabled }
    }

    suspend fun logout() {
        context.dataStore.edit { prefs ->
            prefs[USER_NAME_KEY] = ""
            prefs[USER_PHONE_KEY] = ""
            prefs[USER_TYPE_KEY] = ""
            prefs[IS_LOGGED_IN_KEY] = false
            prefs[FAVORITES_KEY] = ""
            prefs[RECENTLY_VIEWED_KEY] = ""
        }
    }
}