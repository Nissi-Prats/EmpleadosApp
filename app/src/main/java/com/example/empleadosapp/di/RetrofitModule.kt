
package com.example.empleadosapp.di

import com.example.empleadosapp.data.local.datastore.TokenManager
import com.example.empleadosapp.data.remote.api.EmpleadoApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton
import java.util.concurrent.TimeUnit

@Module
@InstallIn(SingletonComponent::class)
object RetrofitModule {

    private const val BASE_URL = "https://proyectoapirest-n9a5.onrender.com/"//APIREST JSON

    @Provides
    @Singleton
    fun provideOkHttpClient(tokenManager: TokenManager): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS) // Espera hasta 60s para conectar
            .readTimeout(60, TimeUnit.SECONDS)    // Espera hasta 60s para leer datos
            .addInterceptor { chain ->
                // Interceptor empresarial: extrae el Token de DataStore síncronamente en el hilo de red
                val token = runBlocking { tokenManager.token.first() }
                val requestBuilder = chain.request().newBuilder()
                if (!token.isNullOrEmpty()) {
                    requestBuilder.addHeader("Authorization", token)
                }
                chain.proceed(requestBuilder.build())
            }
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY
                }
            )
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideEmpleadoApi(retrofit: Retrofit): EmpleadoApi {
        return retrofit.create(EmpleadoApi::class.java)
    }
}