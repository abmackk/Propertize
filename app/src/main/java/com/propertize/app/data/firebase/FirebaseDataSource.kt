package com.propertize.app.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.snapshots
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
    private val firestore: FirebaseFirestore
) {
    fun getProperties(): Flow<List<PropertyDto>> {
        return firestore.collection("properties")
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    try {
                        PropertyDto(
                            id = doc.id,
                            title = doc.getString("title") ?: "",
                            type = doc.getString("type") ?: "flat",
                            price = doc.getLong("price") ?: 0L,
                            location = doc.getString("location") ?: "",
                            area = doc.getString("area") ?: "",
                            description = doc.getString("description") ?: "",
                            imageUrls = (doc.get("imageUrls") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                            facingDirection = doc.getString("vastu.facingDirection"),
                            entranceDirection = doc.getString("vastu.entranceDirection"),
                            isVastuCompliant = doc.getBoolean("vastu.isVastuCompliant"),
                            brokerId = doc.getString("brokerId") ?: ""
                        )
                    } catch (e: Exception) {
                        null
                    }
                }
            }
    }

    suspend fun getPropertyById(id: String): PropertyDto? {
        return try {
            val doc = firestore.collection("properties").document(id).get().await()
            if (doc.exists()) {
                PropertyDto(
                    id = doc.id,
                    title = doc.getString("title") ?: "",
                    type = doc.getString("type") ?: "flat",
                    price = doc.getLong("price") ?: 0L,
                    location = doc.getString("location") ?: "",
                    area = doc.getString("area") ?: "",
                    description = doc.getString("description") ?: "",
                    imageUrls = (doc.get("imageUrls") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                    facingDirection = doc.getString("vastu.facingDirection"),
                    entranceDirection = doc.getString("vastu.entranceDirection"),
                    isVastuCompliant = doc.getBoolean("vastu.isVastuCompliant"),
                    brokerId = doc.getString("brokerId") ?: ""
                )
            } else null
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getBrokerById(id: String): BrokerDto? {
        return try {
            val doc = firestore.collection("brokers").document(id).get().await()
            if (doc.exists()) {
                BrokerDto(
                    id = doc.id,
                    name = doc.getString("name") ?: "",
                    phoneNumber = doc.getString("phoneNumber") ?: ""
                )
            } else null
        } catch (e: Exception) {
            null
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
                    phoneNumber = doc.getString("phoneNumber") ?: "",
                    name = doc.getString("name") ?: "",
                    userType = doc.getString("userType") ?: "user",
                    isProfileComplete = doc.getBoolean("isProfileComplete") ?: false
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
                    phoneNumber = doc.getString("phoneNumber") ?: "",
                    name = doc.getString("name") ?: "",
                    userType = doc.getString("userType") ?: "user",
                    isProfileComplete = doc.getBoolean("isProfileComplete") ?: false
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
                "brokerId" to property.brokerId
            )).await()
            true
        } catch (e: Exception) {
            false
        }
    }
}