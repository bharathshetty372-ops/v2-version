package com.spendsense.v2.data.local.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "user_banks",
    indices = [Index(value = ["bankId"], unique = true)]
)
data class UserBank(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val bankId: Int,
    val bankName: String,
    val isPrimary: Boolean = false,
    val budget: Double = 0.0   // 🔥 NEW FIELD
)

