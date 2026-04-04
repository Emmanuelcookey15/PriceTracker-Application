package com.project.pricetrackerapplication.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [QuoteEntity::class],
    version = 2,
    exportSchema = false
)
abstract class PriceTrackerDatabase : RoomDatabase() {
    abstract fun quoteDao(): QuoteDao
}
