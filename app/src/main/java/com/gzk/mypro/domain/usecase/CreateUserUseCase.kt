package com.gzk.mypro.domain.usecase

import com.gzk.mypro.domain.model.User
import com.gzk.mypro.domain.repository.UserRepository
import com.gzk.mypro.network.NetworkResult
import javax.inject.Inject

class CreateUserUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(user: User): NetworkResult<User> {
        // 业务逻辑验证
        if (!user.isValidEmail()) {
            return NetworkResult.Error("邮箱格式不正确")
        }

        if (!user.hasCompleteProfile()) {
            return NetworkResult.Error("用户信息不完整")
        }

        return userRepository.createUser(user)
    }
}