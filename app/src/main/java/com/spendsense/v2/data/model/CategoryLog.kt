package com.spendsense.v2.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "category_logs")
data class CategoryLog(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val userId: String,

    val title: String,           // Gym, Rent, Travel
    val plannedAmount: Double,
    val paidAmount: Double
)
