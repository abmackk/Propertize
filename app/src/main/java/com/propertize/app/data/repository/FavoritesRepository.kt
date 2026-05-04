@file:Suppress("UNUSED_PARAMETER")

package com.propertize.app.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.propertize.app.data.firebase.FirebaseDataSource
import com.propertize.app.domain.model.Property
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.favoritesDataStore by preferencesDataStore(name = "favorites")

@Singleton
class FavoritesRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val firebaseDataSource: FirebaseDataSource
) {
    companion object {
        private val FAVORITES_KEY = stringPreferencesKey("favorites_list")
        private val MAX_FAVORITES = 100
    }

    fun getFavorites(): Flow<List<String>> {
        return context.favoritesDataStore.data.map { prefs ->
            prefs[FAVORITES_KEY]?.split(",")?.filter { it.isNotBlank() } ?: emptyList()
        }
    }

    fun getFavoritesFlow(): Flow<List<String>> {
        return context.favoritesDataStore.data.map { prefs ->
            val favoritesJson = prefs[FAVORITES_KEY] ?: ""
            if (favoritesJson.isBlank()) emptyList()
            else favoritesJson.split(",").filter { it.isNotBlank() }
        }
    }

    suspend fun addFavorite(propertyId: String) {
        context.favoritesDataStore.edit { prefs ->
            val currentFavorites = prefs[FAVORITES_KEY]?.split(",")?.filter { it.isNotBlank() }?.toMutableList() ?: mutableListOf()
            if (propertyId !in currentFavorites) {
                if (currentFavorites.size >= MAX_FAVORITES) {
                    currentFavorites.removeAt(0)
                }
                currentFavorites.add(propertyId)
                prefs[FAVORITES_KEY] = currentFavorites.joinToString(",")
            }
        }
        syncToCloud(propertyId, true)
    }

    suspend fun removeFavorite(propertyId: String) {
        context.favoritesDataStore.edit { prefs ->
            val currentFavorites = prefs[FAVORITES_KEY]?.split(",")?.filter { it.isNotBlank() }?.toMutableList() ?: mutableListOf()
            currentFavorites.remove(propertyId)
            prefs[FAVORITES_KEY] = currentFavorites.joinToString(",")
        }
        syncToCloud(propertyId, false)
    }

    suspend fun toggleFavorite(propertyId: String): Boolean {
        val isFavorite = isFavorite(propertyId)
        if (isFavorite) {
            removeFavorite(propertyId)
        } else {
            addFavorite(propertyId)
        }
        return !isFavorite
    }

    suspend fun isFavorite(propertyId: String): Boolean {
        val prefs = context.favoritesDataStore.data.first()
        val favorites = prefs[FAVORITES_KEY]?.split(",")?.filter { it.isNotBlank() } ?: emptyList()
        return propertyId in favorites
    }

    suspend fun clearAllFavorites() {
        context.favoritesDataStore.edit { prefs ->
            prefs[FAVORITES_KEY] = ""
        }
    }

    private suspend fun syncToCloud(propertyId: String, isFavorite: Boolean) {
        // In production, this would sync to Firestore
        // For now, we keep it local-first
    }

    suspend fun syncFromCloud(userId: String) {
        // In production, fetch from Firestore and merge
    }
}

private val Context.recentlyViewedDataStore by preferencesDataStore(name = "recently_viewed")

@Singleton
class RecentlyViewedRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val RECENTLY_VIEWED_KEY = stringPreferencesKey("recently_viewed_list")
        private val MAX_RECENT = 50
    }

    fun getRecentlyViewed(): Flow<List<String>> {
        return context.recentlyViewedDataStore.data.map { prefs ->
            prefs[RECENTLY_VIEWED_KEY]?.split(",")?.filter { it.isNotBlank() }?.take(MAX_RECENT) ?: emptyList()
        }
    }

    suspend fun addRecentlyViewed(propertyId: String) {
        context.recentlyViewedDataStore.edit { prefs ->
            val current = prefs[RECENTLY_VIEWED_KEY]?.split(",")?.filter { it.isNotBlank() }?.toMutableList() ?: mutableListOf()
            
            current.remove(propertyId)
            current.add(0, propertyId)
            
            if (current.size > MAX_RECENT) {
                current.removeLast()
            }
            
            prefs[RECENTLY_VIEWED_KEY] = current.joinToString(",")
        }
    }

    suspend fun clearRecentlyViewed() {
        context.recentlyViewedDataStore.edit { prefs ->
            prefs[RECENTLY_VIEWED_KEY] = ""
        }
    }

    suspend fun isRecentlyViewed(propertyId: String): Boolean {
        val prefs = context.recentlyViewedDataStore.data.first()
        val recent = prefs[RECENTLY_VIEWED_KEY]?.split(",")?.filter { it.isNotBlank() } ?: emptyList()
        return propertyId in recent
    }
}