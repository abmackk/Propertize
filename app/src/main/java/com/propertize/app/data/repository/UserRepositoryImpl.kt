package com.propertize.app.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.propertize.app.data.firebase.FirebaseDataSource
import com.propertize.app.data.local.LocalStorageManager
import com.propertize.app.data.model.UserDto
import com.propertize.app.domain.model.BrokerReview
import com.propertize.app.domain.model.MonitoredLocation
import com.propertize.app.domain.model.PropertyType
import com.propertize.app.domain.model.SearchAlert
import com.propertize.app.domain.model.SearchFilterPreset
import com.propertize.app.domain.model.User
import com.propertize.app.domain.repository.UserRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import javax.inject.Inject

private val Context.userDataStore by preferencesDataStore(name = "user_prefs")
private val Context.alertsDataStore by preferencesDataStore(name = "search_alerts")
private val Context.favoritesDataStore by preferencesDataStore(name = "favorites")
private val Context.recentDataStore by preferencesDataStore(name = "recent_properties")
private val Context.settingsDataStore by preferencesDataStore(name = "app_settings")
private val Context.presetsDataStore by preferencesDataStore(name = "search_presets")
private val Context.reviewsDataStore by preferencesDataStore(name = "broker_reviews")
private val Context.locationAlertsDataStore by preferencesDataStore(name = "location_alerts")

class UserRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val firebaseDataSource: FirebaseDataSource,
    private val localStorageManager: LocalStorageManager
) : UserRepository {

    override suspend fun createUser(user: User): Boolean {
        return firebaseDataSource.createUser(UserDto.fromDomain(user))
    }

    override suspend fun getUserById(id: String): User? {
        return firebaseDataSource.getUserById(id)?.toDomain()
    }

    override suspend fun getUserByPhone(phoneNumber: String): User? {
        return firebaseDataSource.getUserByPhone(phoneNumber)?.toDomain()
    }

    override suspend fun updateUser(user: User): Boolean {
        return firebaseDataSource.updateUser(UserDto.fromDomain(user))
    }

    override fun getCurrentUserId(): String {
        return "demo_user"
    }

    override fun getSearchAlerts(): Flow<List<SearchAlert>> {
        return context.alertsDataStore.data.map { prefs ->
            val alertsJson = prefs[stringPreferencesKey("alerts")] ?: "[]"
            parseAlertsJson(alertsJson)
        }
    }

    override suspend fun saveSearchAlert(alert: SearchAlert) {
        context.alertsDataStore.edit { prefs ->
            val currentAlerts = prefs[stringPreferencesKey("alerts")] ?: "[]"
            val alertsList = parseAlertsJson(currentAlerts).toMutableList()
            val existingIndex = alertsList.indexOfFirst { it.id == alert.id }
            if (existingIndex >= 0) {
                alertsList[existingIndex] = alert
            } else {
                alertsList.add(alert)
            }
            prefs[stringPreferencesKey("alerts")] = alertsToJson(alertsList)
        }
    }

    override suspend fun deleteSearchAlert(alertId: String) {
        context.alertsDataStore.edit { prefs ->
            val currentAlerts = prefs[stringPreferencesKey("alerts")] ?: "[]"
            val alertsList = parseAlertsJson(currentAlerts).filter { it.id != alertId }
            prefs[stringPreferencesKey("alerts")] = alertsToJson(alertsList)
        }
    }

    override fun getFavoriteIds(): Flow<Set<String>> {
        return context.favoritesDataStore.data.map { prefs ->
            val favoritesJson = prefs[stringPreferencesKey("favorites")] ?: "[]"
            try {
                val array = JSONArray(favoritesJson)
                (0 until array.length()).map { array.getString(it) }.toSet()
            } catch (e: Exception) {
                emptySet()
            }
        }
    }

    override suspend fun toggleFavorite(propertyId: String) {
        context.favoritesDataStore.edit { prefs ->
            val currentFavorites = getFavoriteIds().first().toMutableSet()
            if (currentFavorites.contains(propertyId)) {
                currentFavorites.remove(propertyId)
            } else {
                currentFavorites.add(propertyId)
            }
            val array = JSONArray()
            currentFavorites.forEach { array.put(it) }
            prefs[stringPreferencesKey("favorites")] = array.toString()
        }
    }

    override fun getRecentIds(): Flow<Set<String>> {
        return context.recentDataStore.data.map { prefs ->
            val recentJson = prefs[stringPreferencesKey("recent")] ?: "[]"
            try {
                val array = JSONArray(recentJson)
                (0 until array.length()).map { array.getString(it) }.toSet()
            } catch (e: Exception) {
                emptySet()
            }
        }
    }

    override suspend fun addRecentProperty(propertyId: String) {
        context.recentDataStore.edit { prefs ->
            val currentRecent = getRecentIds().first().toMutableList()
            currentRecent.remove(propertyId)
            currentRecent.add(0, propertyId)
            val trimmed = currentRecent.take(20)
            val array = JSONArray()
            trimmed.forEach { array.put(it) }
            prefs[stringPreferencesKey("recent")] = array.toString()
        }
    }

    private fun parseAlertsJson(json: String): List<SearchAlert> {
        return try {
            val array = JSONArray(json)
            (0 until array.length()).map { i ->
                val obj = array.getJSONObject(i)
                SearchAlert(
                    id = obj.optString("id", ""),
                    userId = obj.optString("userId", ""),
                    propertyType = obj.optString("propertyType").takeIf { it.isNotBlank() }?.let { PropertyType.valueOf(it) },
                    minPrice = obj.optLong("minPrice").takeIf { it > 0 },
                    maxPrice = obj.optLong("maxPrice").takeIf { it > 0 },
                    location = obj.optString("location", ""),
                    vastuOnly = obj.optBoolean("vastuOnly", false),
                    isActive = obj.optBoolean("isActive", true),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun alertsToJson(alerts: List<SearchAlert>): String {
        val array = JSONArray()
        alerts.forEach { alert ->
            val obj = JSONObject().apply {
                put("id", alert.id)
                put("userId", alert.userId)
                alert.propertyType?.let { put("propertyType", it.name) }
                alert.minPrice?.let { put("minPrice", it) }
                alert.maxPrice?.let { put("maxPrice", it) }
                put("location", alert.location)
                put("vastuOnly", alert.vastuOnly)
                put("isActive", alert.isActive)
                put("createdAt", alert.createdAt)
            }
            array.put(obj)
        }
        return array.toString()
    }

    override fun getThemeMode(): Flow<Boolean> {
        return context.settingsDataStore.data.map { prefs ->
            prefs[booleanPreferencesKey("dark_mode")] ?: false
        }
    }

    override suspend fun setDarkMode(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[booleanPreferencesKey("dark_mode")] = enabled
        }
    }

    override fun getSearchPresets(): Flow<List<SearchFilterPreset>> {
        return context.presetsDataStore.data.map { prefs ->
            val presetsJson = prefs[stringPreferencesKey("presets")] ?: "[]"
            parsePresetsJson(presetsJson)
        }
    }

    override suspend fun saveSearchPreset(preset: SearchFilterPreset) {
        context.presetsDataStore.edit { prefs ->
            val currentPresets = prefs[stringPreferencesKey("presets")] ?: "[]"
            val presetsList = parsePresetsJson(currentPresets).toMutableList()
            val existingIndex = presetsList.indexOfFirst { it.id == preset.id }
            if (existingIndex >= 0) {
                presetsList[existingIndex] = preset
            } else {
                presetsList.add(preset)
            }
            prefs[stringPreferencesKey("presets")] = presetsToJson(presetsList)
        }
    }

    override suspend fun deleteSearchPreset(presetId: String) {
        context.presetsDataStore.edit { prefs ->
            val currentPresets = prefs[stringPreferencesKey("presets")] ?: "[]"
            val presetsList = parsePresetsJson(currentPresets).filter { it.id != presetId }
            prefs[stringPreferencesKey("presets")] = presetsToJson(presetsList)
        }
    }

    private fun parsePresetsJson(json: String): List<SearchFilterPreset> {
        return try {
            val array = JSONArray(json)
            (0 until array.length()).map { i ->
                val obj = array.getJSONObject(i)
                SearchFilterPreset(
                    id = obj.optString("id", ""),
                    userId = obj.optString("userId", ""),
                    name = obj.optString("name", ""),
                    propertyType = obj.optString("propertyType").takeIf { it.isNotBlank() }?.let { PropertyType.valueOf(it) },
                    minPrice = obj.optLong("minPrice").takeIf { it > 0 },
                    maxPrice = obj.optLong("maxPrice").takeIf { it > 0 },
                    location = obj.optString("location", ""),
                    vastuOnly = obj.optBoolean("vastuOnly", false),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun presetsToJson(presets: List<SearchFilterPreset>): String {
        val array = JSONArray()
        presets.forEach { preset ->
            val obj = JSONObject().apply {
                put("id", preset.id)
                put("userId", preset.userId)
                put("name", preset.name)
                preset.propertyType?.let { put("propertyType", it.name) }
                preset.minPrice?.let { put("minPrice", it) }
                preset.maxPrice?.let { put("maxPrice", it) }
                put("location", preset.location)
                put("vastuOnly", preset.vastuOnly)
                put("createdAt", preset.createdAt)
            }
            array.put(obj)
        }
        return array.toString()
    }

    override fun getBrokerReviews(brokerId: String): Flow<List<BrokerReview>> {
        return context.reviewsDataStore.data.map { prefs ->
            val reviewsJson = prefs[stringPreferencesKey("reviews")] ?: "[]"
            parseReviewsJson(reviewsJson).filter { it.brokerId == brokerId }
        }
    }

    override suspend fun addBrokerReview(review: BrokerReview) {
        context.reviewsDataStore.edit { prefs ->
            val currentReviews = prefs[stringPreferencesKey("reviews")] ?: "[]"
            val reviewsList = parseReviewsJson(currentReviews).toMutableList()
            reviewsList.add(review.copy(id = java.util.UUID.randomUUID().toString()))
            prefs[stringPreferencesKey("reviews")] = reviewsToJson(reviewsList)
        }
    }

    private fun parseReviewsJson(json: String): List<BrokerReview> {
        return try {
            val array = JSONArray(json)
            (0 until array.length()).map { i ->
                val obj = array.getJSONObject(i)
                BrokerReview(
                    id = obj.optString("id", ""),
                    brokerId = obj.optString("brokerId", ""),
                    userId = obj.optString("userId", ""),
                    rating = obj.optDouble("rating", 0.0).toFloat(),
                    comment = obj.optString("comment", ""),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun reviewsToJson(reviews: List<BrokerReview>): String {
        val array = JSONArray()
        reviews.forEach { review ->
            val obj = JSONObject().apply {
                put("id", review.id)
                put("brokerId", review.brokerId)
                put("userId", review.userId)
                put("rating", review.rating)
                put("comment", review.comment)
                put("createdAt", review.createdAt)
            }
            array.put(obj)
        }
        return array.toString()
    }

    override fun getLocationAlertSettings(): Flow<Pair<Boolean, List<MonitoredLocation>>> {
        return context.locationAlertsDataStore.data.map { prefs ->
            val enabled = prefs[booleanPreferencesKey("enabled")] ?: false
            val locationsJson = prefs[stringPreferencesKey("locations")] ?: "[]"
            val locations = parseLocationsJson(locationsJson)
            Pair(enabled, locations)
        }
    }

    override suspend fun setLocationAlertsEnabled(enabled: Boolean) {
        context.locationAlertsDataStore.edit { prefs ->
            prefs[booleanPreferencesKey("enabled")] = enabled
        }
    }

    override suspend fun addMonitoredLocation(location: MonitoredLocation) {
        context.locationAlertsDataStore.edit { prefs ->
            val currentJson = prefs[stringPreferencesKey("locations")] ?: "[]"
            val locations = parseLocationsJson(currentJson).toMutableList()
            locations.add(location.copy(id = UUID.randomUUID().toString()))
            prefs[stringPreferencesKey("locations")] = locationsToJson(locations)
        }
    }

    override suspend fun removeMonitoredLocation(locationId: String) {
        context.locationAlertsDataStore.edit { prefs ->
            val currentJson = prefs[stringPreferencesKey("locations")] ?: "[]"
            val locations = parseLocationsJson(currentJson).filter { it.id != locationId }
            prefs[stringPreferencesKey("locations")] = locationsToJson(locations)
        }
    }

    private fun parseLocationsJson(json: String): List<MonitoredLocation> {
        return try {
            val array = JSONArray(json)
            (0 until array.length()).map { i ->
                val obj = array.getJSONObject(i)
                MonitoredLocation(
                    id = obj.optString("id", ""),
                    name = obj.optString("name", ""),
                    radiusKm = obj.optInt("radiusKm", 5)
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun locationsToJson(locations: List<MonitoredLocation>): String {
        val array = JSONArray()
        locations.forEach { loc ->
            val obj = JSONObject().apply {
                put("id", loc.id)
                put("name", loc.name)
                put("radiusKm", loc.radiusKm)
            }
            array.put(obj)
        }
        return array.toString()
    }
}