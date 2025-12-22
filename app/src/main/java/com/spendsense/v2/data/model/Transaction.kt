package com.spendsense.v2.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["smsHash"], unique = true)
    ]
)
data class Transaction(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val amount: Double,
    val type: String,
    val category: String,
    val source: String,
    val timestamp: Long,

    // 🔐 PREVENT DUPLICATE SMS (Truecaller / repeated broadcasts)
    val smsHash: Int
)
