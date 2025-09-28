package com.gzk.mypro.domain.usecase

import com.gzk.mypro.domain.model.User
import com.gzk.mypro.domain.repository.UserRepository
import com.gzk.mypro.network.NetworkResult
import javax.inject.Inject

class GetUserByIdUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(id: Int): NetworkResult<User> {
        return userRepository.getUserById(id)
    }
}