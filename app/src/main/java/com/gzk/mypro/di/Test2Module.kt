package com.gzk.mypro.di

import com.gzk.mypro.data.remote.api.Test2Service
import com.gzk.mypro.data.repository.Test2RepositoryImpl
import com.gzk.mypro.domain.repository.Test2Repository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
object Test2Module {

    @Provides
    fun provideTest2Repository(test2Service: Test2Service): Test2Repository{
        return Test2RepositoryImpl(test2Service)
    }

    @Provides
    fun provideTest2Service(retrofit: Retrofit): Test2Service{
        return retrofit.create(Test2Service::class.java)
    }

}