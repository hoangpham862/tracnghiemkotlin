package com.codercobap.domain.repository

import com.codercobap.core.ApiResult
import com.codercobap.domain.model.UserEntity

interface UserRepository {
    suspend fun getUserInfo(): ApiResult<UserEntity>
}
