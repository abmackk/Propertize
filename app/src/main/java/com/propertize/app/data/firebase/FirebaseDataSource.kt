package com.propertize.app.data.firebase

import android.content.Context
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.snapshots
import com.propertize.app.data.local.LocalAssetsDataSource
import com.propertize.app.data.model.BrokerDto
import com.propertize.app.data.model.PropertyDto
import com.propertize.app.data.model.UserDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseDataSource @Inject constructor(
    private val firestore: FirebaseFirestore,
    context: Context
) {
    private val localAssetsDataSource = LocalAssetsDataSource(context)
    private var localPropertiesCache: List<PropertyDto>? = null
    private var localBrokersCache: List<BrokerDto>? = null

    private fun getLocalProperties(): List<PropertyDto> {
        if (localPropertiesCache == null) {
            localPropertiesCache = localAssetsDataSource.loadProperties()
        }
        return localPropertiesCache!!
    }

    private fun getLocalBrokers(): List<BrokerDto> {
        if (localBrokersCache == null) {
            localBrokersCache = localAssetsDataSource.loadBrokers()
        }
        return localBrokersCache!!
    }

    private fun toPropertyDto(doc: DocumentSnapshot): PropertyDto? {
        return try {
            val vastuMap = doc.get("vastu", Map::class.java)
            PropertyDto(
                id = doc.id,
                title = doc.get("title", String::class.java) ?: "",
                type = doc.get("type", String::class.java) ?: "flat",
                price = doc.get("price", Long::class.java) ?: 0L,
                location = doc.get("location", String::class.java) ?: "",
                area = doc.get("area", String::class.java) ?: "",
                description = doc.get("description", String::class.java) ?: "",
                imageUrls = (doc.get("imageUrls", List::class.java) as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                facingDirection = (vastuMap as? Map<*, *>)?.get("facingDirection") as? String,
                entranceDirection = (vastuMap as? Map<*, *>)?.get("entranceDirection") as? String,
                isVastuCompliant = (vastuMap as? Map<*, *>)?.get("isVastuCompliant") as? Boolean,
                brokerId = doc.get("brokerId", String::class.java) ?: "",
                latitude = doc.get("latitude", Double::class.java),
                longitude = doc.get("longitude", Double::class.java),
                bedrooms = (doc.get("bedrooms", Long::class.java) ?: 0L).toInt(),
                bathrooms = (doc.get("bathrooms", Long::class.java) ?: 0L).toInt(),
                bhk = doc.get("bhk", String::class.java) ?: "",
                furnished = doc.get("furnished", String::class.java) ?: "",
                amenities = (doc.get("amenities", List::class.java) as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                createdAt = doc.get("createdAt", Long::class.java) ?: 0L
            )
        } catch (e: Exception) {
            null
        }
    }

    private fun toBrokerDto(doc: DocumentSnapshot): BrokerDto {
        return BrokerDto(
            id = doc.id,
            name = doc.get("name", String::class.java) ?: "",
            phoneNumber = doc.get("phoneNumber", String::class.java) ?: "",
            photoUrl = doc.get("photoUrl", String::class.java) ?: "",
            rating = doc.get("rating", Double::class.java) ?: 0.0,
            reviewCount = (doc.get("reviewCount", Long::class.java) ?: 0L).toInt(),
            specialty = doc.get("specialty", String::class.java) ?: "",
            bio = doc.get("bio", String::class.java) ?: "",
            activeListings = (doc.get("activeListings", Long::class.java) ?: 0L).toInt()
        )
    }

    fun getProperties(): Flow<List<PropertyDto>> {
        return firestore.collection("properties")
            .snapshots()
            .map { snapshot ->
                val dtos = snapshot.documents.mapNotNull { toPropertyDto(it) }
                if (dtos.isEmpty()) getLocalProperties() else dtos
            }
    }

    fun getBrokers(): Flow<List<BrokerDto>> {
        return firestore.collection("brokers")
            .snapshots()
            .map { snapshot ->
                val dtos = snapshot.documents.map { toBrokerDto(it) }
                if (dtos.isEmpty()) getLocalBrokers() else dtos
            }
    }

    suspend fun getBrokerById(id: String): BrokerDto? {
        return try {
            val doc = firestore.collection("brokers").document(id).get().await()
            if (doc.exists()) toBrokerDto(doc) else getLocalBrokers().find { it.id == id }
        } catch (e: Exception) {
            getLocalBrokers().find { it.id == id }
        }
    }

    fun getPropertiesByBrokerId(brokerId: String): Flow<List<PropertyDto>> {
        return firestore.collection("properties")
            .whereEqualTo("brokerId", brokerId)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { toPropertyDto(it) }
            }
    }

    suspend fun getPropertiesPage(
        pageSize: Int,
        lastDocument: DocumentSnapshot? = null
    ): PaginatedResult {
        return try {
            var query = firestore.collection("properties")
                .orderBy("createdAt")
                .limit(pageSize.toLong())

            if (lastDocument != null) {
                query = query.startAfter(lastDocument)
            }

            val snapshot = query.get().await()
            val lastDoc = if (snapshot.documents.isNotEmpty()) {
                snapshot.documents.last()
            } else null

            val properties = snapshot.documents.mapNotNull { toPropertyDto(it) }

            if (properties.isEmpty() && lastDocument == null) {
                PaginatedResult(getLocalProperties(), null)
            } else {
                PaginatedResult(properties, lastDoc)
            }
        } catch (e: Exception) {
            if (lastDocument == null) {
                PaginatedResult(getLocalProperties(), null)
            } else {
                PaginatedResult(emptyList(), null)
            }
        }
    }

    suspend fun getPropertyById(id: String): PropertyDto? {
        return try {
            val doc = firestore.collection("properties").document(id).get().await()
            if (doc.exists()) toPropertyDto(doc) else getLocalProperties().find { it.id == id }
        } catch (e: Exception) {
            getLocalProperties().find { it.id == id }
        }
    }

    suspend fun createUser(user: UserDto): Boolean {
        return try {
            firestore.collection("users").document(user.id).set(mapOf(
                "phoneNumber" to user.phoneNumber,
                "name" to user.name,
                "userType" to user.userType,
                "isProfileComplete" to user.isProfileComplete
            )).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun getUserById(id: String): UserDto? {
        return try {
            val doc = firestore.collection("users").document(id).get().await()
            if (doc.exists()) {
                UserDto(
                    id = doc.id,
                    phoneNumber = doc.get("phoneNumber", String::class.java) ?: "",
                    name = doc.get("name", String::class.java) ?: "",
                    userType = doc.get("userType", String::class.java) ?: "user",
                    isProfileComplete = doc.get("isProfileComplete", Boolean::class.java) ?: false
                )
            } else null
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getUserByPhone(phoneNumber: String): UserDto? {
        return try {
            val docs = firestore.collection("users")
                .whereEqualTo("phoneNumber", phoneNumber)
                .get()
                .await()
            docs.documents.firstOrNull()?.let { doc ->
                UserDto(
                    id = doc.id,
                    phoneNumber = doc.get("phoneNumber", String::class.java) ?: "",
                    name = doc.get("name", String::class.java) ?: "",
                    userType = doc.get("userType", String::class.java) ?: "user",
                    isProfileComplete = doc.get("isProfileComplete", Boolean::class.java) ?: false
                )
            }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun updateUser(user: UserDto): Boolean {
        return try {
            firestore.collection("users").document(user.id).update(mapOf(
                "name" to user.name,
                "userType" to user.userType,
                "isProfileComplete" to user.isProfileComplete
            )).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun addProperty(property: PropertyDto): Boolean {
        return try {
            firestore.collection("properties").add(mapOf(
                "title" to property.title,
                "type" to property.type,
                "price" to property.price,
                "location" to property.location,
                "area" to property.area,
                "description" to property.description,
                "imageUrls" to property.imageUrls,
                "vastu" to mapOf(
                    "facingDirection" to property.facingDirection,
                    "entranceDirection" to property.entranceDirection,
                    "isVastuCompliant" to property.isVastuCompliant
                ),
                "brokerId" to property.brokerId,
                "bedrooms" to property.bedrooms,
                "bathrooms" to property.bathrooms,
                "bhk" to property.bhk,
                "furnished" to property.furnished,
                "amenities" to property.amenities,
                "createdAt" to (if (property.createdAt > 0) property.createdAt else System.currentTimeMillis())
            )).await()
            true
        } catch (e: Exception) {
            false
        }
    }
}