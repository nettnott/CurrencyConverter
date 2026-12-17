package com.example.currencyconverter.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "conversions")
data class ConversionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fromCode: String,
    val toCode: String,
    val amount: Double,
    val result: Double,
    val timestamp: Long = System.currentTimeMillis()
)