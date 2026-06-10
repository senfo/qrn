package com.qrn.core.di

import android.content.Context
import androidx.room.Room
import com.qrn.core.database.QrnDatabase
import com.qrn.core.database.SolarReadingDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): QrnDatabase =
        Room.databaseBuilder(context, QrnDatabase::class.java, "qrn.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideSolarReadingDao(db: QrnDatabase): SolarReadingDao = db.solarReadingDao()
}
