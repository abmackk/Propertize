package com.propertize.app.data.local

import android.content.Context
import com.propertize.app.data.model.BrokerDto
import com.propertize.app.data.model.PropertyDto
import org.json.JSONArray
import org.json.JSONObject

class LocalAssetsDataSource(private val context: Context) {

    fun loadProperties(): List<PropertyDto> {
        return try {
            val json = context.assets.open("properties.json").bufferedReader().use { it.readText() }
            val array = JSONArray(json)
            (0 until array.length()).mapNotNull { index ->
                try {
                    val obj = array.getJSONObject(index)
                    val vastu = obj.optJSONObject("vastu")
                    PropertyDto(
                        id = obj.getString("id"),
                        title = obj.optString("title", ""),
                        type = obj.optString("type", "flat"),
                        price = obj.optLong("price", 0),
                        location = obj.optString("location", ""),
                        area = obj.optString("area", ""),
                        description = obj.optString("description", ""),
                        imageUrls = parseStringList(obj.optJSONArray("imageUrls")),
                        facingDirection = vastu?.optString("facingDirection"),
                        entranceDirection = vastu?.optString("entranceDirection"),
                        isVastuCompliant = vastu?.optBoolean("isVastuCompliant"),
                        brokerId = obj.optString("brokerId", ""),
                        latitude = if (obj.has("latitude") && !obj.isNull("latitude")) obj.getDouble("latitude") else null,
                        longitude = if (obj.has("longitude") && !obj.isNull("longitude")) obj.getDouble("longitude") else null,
                        bedrooms = obj.optInt("bedrooms", 0),
                        bathrooms = obj.optInt("bathrooms", 0),
                        bhk = obj.optString("bhk", ""),
                        furnished = obj.optString("furnished", ""),
                        amenities = parseStringList(obj.optJSONArray("amenities")),
                        createdAt = obj.optLong("createdAt", 0)
                    )
                } catch (e: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun loadBrokers(): List<BrokerDto> {
        return try {
            val json = context.assets.open("brokers.json").bufferedReader().use { it.readText() }
            val array = JSONArray(json)
            (0 until array.length()).mapNotNull { index ->
                try {
                    val obj = array.getJSONObject(index)
                    BrokerDto(
                        id = obj.getString("id"),
                        name = obj.optString("name", ""),
                        phoneNumber = obj.optString("phoneNumber", ""),
                        photoUrl = obj.optString("photoUrl", ""),
                        rating = obj.optDouble("rating", 0.0),
                        reviewCount = obj.optInt("reviewCount", 0),
                        specialty = obj.optString("specialty", ""),
                        bio = obj.optString("bio", ""),
                        activeListings = obj.optInt("activeListings", 0)
                    )
                } catch (e: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun parseStringList(array: JSONArray?): List<String> {
        if (array == null) return emptyList()
        return (0 until array.length()).mapNotNull { index ->
            array.optString(index)
        }.filter { it.isNotEmpty() }
    }
}
