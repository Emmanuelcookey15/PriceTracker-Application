package com.project.pricetrackerapplication.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuoteDao {
    @Query("SELECT * FROM quotes ORDER BY currentPrice DESC")
    fun observeQuotes(): Flow<List<QuoteEntity>>

    @Query("SELECT * FROM quotes WHERE symbol = :symbol LIMIT 1")
    fun observeSymbol(symbol: String): Flow<QuoteEntity?>

    @Query("SELECT * FROM quotes ORDER BY currentPrice DESC")
    suspend fun getQuotes(): List<QuoteEntity>

    @Query("SELECT * FROM quotes WHERE symbol = :symbol LIMIT 1")
    suspend fun getQuote(symbol: String): QuoteEntity?

    @Query("SELECT COUNT(*) FROM quotes")
    suspend fun countQuotes(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuotes(quotes: List<QuoteEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuote(quote: QuoteEntity)

    @Query("DELETE FROM quotes")
    suspend fun clearQuotes()
}
