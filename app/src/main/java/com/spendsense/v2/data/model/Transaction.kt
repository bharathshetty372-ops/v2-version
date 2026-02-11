package com.spendsense.v2.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["smsHash"], unique = true),
        Index(value = ["bankId"]),
        Index(value = ["userId"])   // 🔥 NEW
    ]
)
data class Transaction(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val userId: String,   // 🔥 NEW FIELD (CRITICAL)

    val bankId: Int,
    val amount: Double,
    val type: String,
    val category: String,
    val source: String,
    val timestamp: Long,
    val smsHash: Int
)
