package com.gzk.mypro.di

import com.gzk.mypro.domain.repository.UserRepository
import com.gzk.mypro.domain.usecase.CreateUserUseCase
import com.gzk.mypro.domain.usecase.GetUserByIdUseCase
import com.gzk.mypro.domain.usecase.GetUsersUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides
    fun provideGetUsersUseCase(
        userRepository: UserRepository
    ): GetUsersUseCase {
        return GetUsersUseCase(userRepository)
    }


    @Provides
    fun provideGetUserByIdUseCase(
        userRepository: UserRepository
    ): GetUserByIdUseCase {
        return GetUserByIdUseCase(userRepository)
    }

    @Provides
    fun provideCreateUserUseCase(
        userRepository: UserRepository
    ): CreateUserUseCase {
        return CreateUserUseCase(userRepository)
    }
}