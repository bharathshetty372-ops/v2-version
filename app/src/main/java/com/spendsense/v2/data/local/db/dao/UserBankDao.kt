package com.spendsense.v2.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.spendsense.v2.data.local.db.entity.UserBank

@Dao
interface UserBankDao {

    // ✅ Insert bank safely (NO overwrite)
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(bank: UserBank)

    // ✅ Get all synced banks
    @Query("SELECT * FROM user_banks")
    suspend fun getAllBanks(): List<UserBank>

    // ✅ Clear primary flag from all banks
    @Query("UPDATE user_banks SET isPrimary = 0")
    suspend fun clearPrimary()

    // ✅ Set one bank as primary
    @Query("UPDATE user_banks SET isPrimary = 1 WHERE id = :id")
    suspend fun setPrimary(id: Int)

    // ✅ Get current primary bank (used by SMS parser)
    @Query("SELECT * FROM user_banks WHERE isPrimary = 1 LIMIT 1")
    suspend fun getPrimaryBank(): UserBank?
}
