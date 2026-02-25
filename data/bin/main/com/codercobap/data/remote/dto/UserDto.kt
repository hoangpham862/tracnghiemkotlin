package com.codercobap.data.remote.dto

import com.codercobap.domain.model.UserEntity

data class UserDto(
    val uid: String?,
    val user_name: String?,
    val user_email: String?,
    val first_name: String?,
    val last_name: String?
)

fun UserDto.toDomain(): UserEntity {
    return UserEntity(
        id = uid ?: "",
        username = user_name ?: "Unknown",
        email = user_email ?: "",
        fullName = "${first_name ?: ""} ${last_name ?: ""}".trim()
    )
}
