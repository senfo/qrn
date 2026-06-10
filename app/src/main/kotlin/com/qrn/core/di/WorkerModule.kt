package com.qrn.core.di

import androidx.work.WorkerFactory
import com.qrn.core.worker.SolarDataSyncWorker
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.hilt.migration.DisableInstallInCheck
import androidx.hilt.work.HiltWorkerFactory
import dagger.Binds
import dagger.Module
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class WorkerModule {

    @Binds
    @Singleton
    abstract fun bindWorkerFactory(factory: HiltWorkerFactory): WorkerFactory
}
