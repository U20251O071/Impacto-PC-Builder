package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.di

import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.repository.*
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.remote.api.*
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.repository.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val BASE_URL = "https://i7qbyjqx71.execute-api.us-east-1.amazonaws.com/"

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // --- ApiServices ---
    @Provides
    @Singleton
    fun provideComponenteApiService(retrofit: Retrofit): ComponenteApiService =
        retrofit.create(ComponenteApiService::class.java)

    @Provides
    @Singleton
    fun provideEnsambleApiService(retrofit: Retrofit): EnsambleApiService =
        retrofit.create(EnsambleApiService::class.java)

    @Provides
    @Singleton
    fun providePedidoApiService(retrofit: Retrofit): PedidoApiService =
        retrofit.create(PedidoApiService::class.java)

    @Provides
    @Singleton
    fun provideUsuarioApiService(retrofit: Retrofit): UsuarioApiService =
        retrofit.create(UsuarioApiService::class.java)

    // --- Repositories ---
    @Provides
    @Singleton
    fun provideComponenteRepository(api: ComponenteApiService): ComponenteRepository =
        ComponenteRepositoryImpl(api)

    @Provides
    @Singleton
    fun provideEnsambleRepository(api: EnsambleApiService): EnsambleRepository =
        EnsambleRepositoryImpl(api)

    @Provides
    @Singleton
    fun providePedidoRepository(api: PedidoApiService): PedidoRepository =
        PedidoRepositoryImpl(api)

    @Provides
    @Singleton
    fun provideUsuarioRepository(api: UsuarioApiService): UsuarioRepository =
        UsuarioRepositoryImpl(api)
}