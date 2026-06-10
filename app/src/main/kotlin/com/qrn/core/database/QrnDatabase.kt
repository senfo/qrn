package com.qrn.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [SolarReadingEntity::class], version = 1, exportSchema = false)
abstract class QrnDatabase : RoomDatabase() {
    abstract fun solarReadingDao(): SolarReadingDao
}
