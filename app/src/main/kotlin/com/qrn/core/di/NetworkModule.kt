package com.qrn.core.di

import com.qrn.core.network.OkHttpClientFactory
import com.qrn.core.network.RetrofitFactory
import com.qrn.dashboard.data.remote.HamQslRemoteSource
import com.qrn.dashboard.data.remote.NoaaRemoteSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.create
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    @Named("noaa")
    fun provideOkHttpClient(): OkHttpClient =
        OkHttpClientFactory.create(debug = com.qrn.BuildConfig.DEBUG)

    @Provides
    @Singleton
    fun provideNoaaRetrofit(@Named("noaa") client: OkHttpClient): Retrofit =
        RetrofitFactory.create("https://services.swpc.noaa.gov/", client)

    @Provides
    @Singleton
    fun provideNoaaRemoteSource(retrofit: Retrofit): NoaaRemoteSource = retrofit.create()

    @Provides
    @Singleton
    @Named("hamqsl")
    fun provideHamQslOkHttpClient(): OkHttpClient =
        OkHttpClientFactory.create(debug = com.qrn.BuildConfig.DEBUG)

    @Provides
    @Singleton
    fun provideHamQslRemoteSource(@Named("hamqsl") client: OkHttpClient): HamQslRemoteSource =
        HamQslRemoteSource(client)
}
