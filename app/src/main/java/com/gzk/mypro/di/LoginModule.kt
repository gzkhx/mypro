package com.gzk.mypro.di

import com.gzk.mypro.data.remote.api.LoginService
import com.gzk.mypro.data.repository.LoginRepositoryImpl
import com.gzk.mypro.domain.repository.LoginRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LoginModule {

    @Singleton
    @Provides
    fun provideLoginService(retrofit: Retrofit): LoginService{
        return retrofit.create(LoginService::class.java)
    }

    @Provides
    fun provideLoginRepository(loginService: LoginService): LoginRepository{
        return LoginRepositoryImpl(loginService)
    }

}