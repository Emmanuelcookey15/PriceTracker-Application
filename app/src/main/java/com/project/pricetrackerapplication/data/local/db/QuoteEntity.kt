package com.project.pricetrackerapplication.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quotes")
data class QuoteEntity(
    @PrimaryKey val symbol: String,
    val symbolDescription: String,
    val currentPrice: String,
    val previousPrice: String,
    val direction: String,
    val description: String
)
