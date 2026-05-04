package com.propertize.app.domain.model

data class User(
    val id: String = "",
    val phoneNumber: String = "",
    val name: String = "",
    val userType: UserType = UserType.USER,
    val isProfileComplete: Boolean = false
)

enum class UserType(val displayName: String) {
    USER("User"),
    BROKER("Broker")
}