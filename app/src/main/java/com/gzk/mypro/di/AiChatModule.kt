package com.gzk.mypro.di

import com.gzk.mypro.BuildConfig
import com.gzk.mypro.data.remote.api.AiChatService
import com.gzk.mypro.data.repository.AiChatRepositoryImpl
import com.gzk.mypro.domain.repository.AiChatRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AiRetrofit

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AiOkHttpClient

@Module
@InstallIn(SingletonComponent::class)
object AiChatModule {

    @AiOkHttpClient
    @Provides
    @Singleton
    fun provideAiOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = if (BuildConfig.DEBUG_MODE) {
                        HttpLoggingInterceptor.Level.BODY
                    } else {
                        HttpLoggingInterceptor.Level.NONE
                    }
                }
            )
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    @AiRetrofit
    @Provides
    @Singleton
    fun provideAiRetrofit(@AiOkHttpClient okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.AI_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideAiChatService(@AiRetrofit retrofit: Retrofit): AiChatService {
        return retrofit.create(AiChatService::class.java)
    }

    @Provides
    @Singleton
    fun provideAiChatRepository(aiChatService: AiChatService): AiChatRepository {
        return AiChatRepositoryImpl(aiChatService)
    }
}
