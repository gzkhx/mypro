package com.gzk.mypro.di

import com.gzk.mypro.data.remote.api.MessageService
import com.gzk.mypro.data.repository.MessageRepositoryImpl
import com.gzk.mypro.domain.repository.MessageRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
object MessageModule {

    @Provides
    fun provideMessageServcie(retrofit: Retrofit): MessageService{
        return retrofit.create(MessageService::class.java)
    }

    @Provides
    fun provideMessageRepository(messageService: MessageService): MessageRepository{
        return MessageRepositoryImpl(messageService)
    }

}