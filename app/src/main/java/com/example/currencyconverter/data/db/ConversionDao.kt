package com.example.currencyconverter.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ConversionDao {
    @Query("SELECT * FROM conversions ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<ConversionEntity>>

    @Insert
    suspend fun insert(conversion: ConversionEntity)

    @Query("DELETE FROM conversions")
    suspend fun clear()
}