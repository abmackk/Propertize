package com.propertize.app.domain.repository

import com.propertize.app.domain.model.BrokerReview
import com.propertize.app.domain.model.MonitoredLocation
import com.propertize.app.domain.model.SearchAlert
import com.propertize.app.domain.model.SearchFilterPreset
import com.propertize.app.domain.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    suspend fun createUser(user: User): Boolean
    suspend fun getUserById(id: String): User?
    suspend fun getUserByPhone(phoneNumber: String): User?
    suspend fun updateUser(user: User): Boolean
    fun getCurrentUserId(): String
    fun getSearchAlerts(): Flow<List<SearchAlert>>
    suspend fun saveSearchAlert(alert: SearchAlert)
    suspend fun deleteSearchAlert(alertId: String)
    fun getFavoriteIds(): Flow<Set<String>>
    suspend fun toggleFavorite(propertyId: String)
    fun getRecentIds(): Flow<Set<String>>
    suspend fun addRecentProperty(propertyId: String)
    fun getThemeMode(): Flow<Boolean>
    suspend fun setDarkMode(enabled: Boolean)
    fun getSearchPresets(): Flow<List<SearchFilterPreset>>
    suspend fun saveSearchPreset(preset: SearchFilterPreset)
    suspend fun deleteSearchPreset(presetId: String)
    fun getBrokerReviews(brokerId: String): Flow<List<BrokerReview>>
    suspend fun addBrokerReview(review: BrokerReview)
    fun getLocationAlertSettings(): Flow<Pair<Boolean, List<MonitoredLocation>>>
    suspend fun setLocationAlertsEnabled(enabled: Boolean)
    suspend fun addMonitoredLocation(location: MonitoredLocation)
    suspend fun removeMonitoredLocation(locationId: String)
}