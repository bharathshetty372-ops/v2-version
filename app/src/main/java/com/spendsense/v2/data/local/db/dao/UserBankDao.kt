package com.spendsense.v2.data.local.db.dao

import androidx.room.*
import com.spendsense.v2.data.local.db.entity.UserBank

@Dao
interface UserBankDao {

    // ---------------------------------------
    // NORMAL INSERT (Used when needed)
    // ---------------------------------------
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bank: UserBank)

    // ---------------------------------------
    // INSERT WITH LIMIT (MAX 5 BANKS)
    // 🔥 FIXED: Added budget column (NOT NULL)
    // ---------------------------------------
    @Query("""
        INSERT INTO user_banks (bankId, bankName, isPrimary, budget)
        SELECT :bankId, :bankName, 0, 0.0
        WHERE (SELECT COUNT(*) FROM user_banks) < 5
    """)
    suspend fun insertIfUnderLimit(
        bankId: Int,
        bankName: String
    ): Long

    // ---------------------------------------
    // GET ALL BANKS
    // ---------------------------------------
    @Query("SELECT * FROM user_banks")
    suspend fun getAll(): List<UserBank>

    // ---------------------------------------
    // DELETE BANK
    // ---------------------------------------
    @Query("DELETE FROM user_banks WHERE id = :id")
    suspend fun delete(id: Int)

    // ---------------------------------------
    // PRIMARY CONTROL
    // ---------------------------------------
    @Query("UPDATE user_banks SET isPrimary = 0")
    suspend fun clearPrimary()

    @Query("UPDATE user_banks SET isPrimary = 1 WHERE id = :id")
    suspend fun setPrimary(id: Int)

    @Query("SELECT * FROM user_banks WHERE isPrimary = 1 LIMIT 1")
    suspend fun getPrimaryBank(): UserBank?

    // ---------------------------------------
    // UPDATE BUDGET
    // ---------------------------------------
    @Query("UPDATE user_banks SET budget = :budget WHERE id = :id")
    suspend fun updateBudget(id: Int, budget: Double)
}
