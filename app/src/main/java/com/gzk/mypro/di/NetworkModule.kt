package com.gzk.mypro.di

import com.gzk.mypro.BuildConfig
import com.gzk.mypro.config.AppConfig
import com.gzk.mypro.data.remote.api.ApiService
import com.gzk.mypro.data.remote.api.SplashService
import com.gzk.mypro.utils.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideHttpLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG_MODE) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
    }

    class BaseUrlInterceptor : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val request = chain.request()
            val oldUrl = request.url

            // 判断是否需要替换 baseUrl
            if (shouldReplaceBaseUrl(oldUrl)) {
                val newBaseUrl = AppConfig.SERVER_IP
                val baseHttpUrl = newBaseUrl.toHttpUrl()

                // 用新 baseUrl 替换 scheme、host、port
                val newUrl = oldUrl.newBuilder()
                    .scheme(baseHttpUrl.scheme)
                    .host(baseHttpUrl.host)
                    .port(baseHttpUrl.port)
                    .build()

                val newRequest = request.newBuilder().url(newUrl).build()
                return chain.proceed(newRequest)
            }
            return chain.proceed(request)
        }

        private fun shouldReplaceBaseUrl(url: okhttp3.HttpUrl): Boolean {
            // 只要不是 hostapp 配置接口就替换
            return !url.encodedPath.contains("appconfig.php")
        }
    }
//    class BaseUrlInterceptor : Interceptor {
//        override fun intercept(chain: Interceptor.Chain): Response {
//            var request = chain.request()
//            val newUrl = request.url.newBuilder()
//                .scheme("https")
//                .host(AppConfig.SERVER_IP.replace("https://", "").replace("/", ""))
//                .build()
//            request = request.newBuilder().url(newUrl).build()
//            return chain.proceed(request)
//        }
//    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor(BaseUrlInterceptor())
            .connectTimeout(Constants.CONNECT_TIMEOUT, TimeUnit.SECONDS)
            .readTimeout(Constants.READ_TIMEOUT, TimeUnit.SECONDS)
            .writeTimeout(Constants.WRITE_TIMEOUT, TimeUnit.SECONDS)
            .build()
    }


    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(AppConfig.SERVER_IP)

            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): ApiService {
        return retrofit.create(ApiService::class.java)
    }

}