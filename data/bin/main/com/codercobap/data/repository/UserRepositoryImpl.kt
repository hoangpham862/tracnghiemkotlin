package com.codercobap.data.repository

import com.codercobap.core.ApiResult
import com.codercobap.data.remote.dto.UserDto
import com.codercobap.data.remote.dto.toDomain
import com.codercobap.domain.model.UserEntity
import com.codercobap.domain.repository.UserRepository

class UserRepositoryImpl(
    // private val apiClient: ApiClient 
) : UserRepository {
    
    override suspend fun getUserInfo(): ApiResult<UserEntity> {
        // Giả lập gọi API qua ApiClient
        val result: ApiResult<UserDto> = ApiResult.APISuccess(
            UserDto("123", "admin", "admin@gmail.com", "Hoàng", "Phạm")
        )

        return when (result) {
            is ApiResult.APISuccess -> ApiResult.APISuccess(result.data.toDomain())
            is ApiResult.APIError -> ApiResult.APIError(result.code, result.message, result.errorBody)
            is ApiResult.APIException -> ApiResult.APIException(result.throwable)
        }
    }
}
