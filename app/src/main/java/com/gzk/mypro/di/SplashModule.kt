package com.gzk.mypro.di

import com.gzk.mypro.data.remote.api.SplashService
import com.gzk.mypro.data.repository.SplashRepositoryImpl
import com.gzk.mypro.domain.repository.SplashRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

/**
 * 绑定 service 和 Retrofit
 * 绑定 Repository 和 RepositoryImpl
 */
@Module
@InstallIn(SingletonComponent::class)
object SplashModule {

    @Provides
    @Singleton
    fun provideSplashService(retrofit: Retrofit): SplashService {
        return retrofit.create(SplashService::class.java)
    }

    @Provides
    fun provideSplashRepository(splashService: SplashService): SplashRepository{
        return SplashRepositoryImpl(splashService)
    }



}