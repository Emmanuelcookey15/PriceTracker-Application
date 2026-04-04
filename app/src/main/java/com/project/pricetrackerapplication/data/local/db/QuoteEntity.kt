package com.project.pricetrackerapplication.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quotes")
data class QuoteEntity(
    @PrimaryKey val symbol: String,
    val currentPrice: Double,
    val previousPrice: Double,
    val direction: String,
    val description: String?,
    val timestamp: Long
)
