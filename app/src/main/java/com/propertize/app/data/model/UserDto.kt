package com.propertize.app.data.model

import com.propertize.app.domain.model.User
import com.propertize.app.domain.model.UserType

data class UserDto(
    val id: String = "",
    val phoneNumber: String = "",
    val name: String = "",
    val userType: String = "user",
    val isProfileComplete: Boolean = false
) {
    fun toDomain(): User {
        return User(
            id = id,
            phoneNumber = phoneNumber,
            name = name,
            userType = UserType.entries.find { it.name.equals(userType, ignoreCase = true) } ?: UserType.USER,
            isProfileComplete = isProfileComplete
        )
    }

    companion object {
        fun fromDomain(domain: User): UserDto {
            return UserDto(
                id = domain.id,
                phoneNumber = domain.phoneNumber,
                name = domain.name,
                userType = domain.userType.name.lowercase(),
                isProfileComplete = domain.isProfileComplete
            )
        }
    }
}