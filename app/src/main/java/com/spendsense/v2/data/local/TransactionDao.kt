package com.spendsense.v2.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.spendsense.v2.data.model.Transaction

@Dao
interface TransactionDao {

    // ✅ IGNORE duplicate SMS using smsHash
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(transaction: Transaction): Long

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    suspend fun getAllTransactions(): List<Transaction>

    @Query("""
    SELECT 
    SUM(
        CASE 
            WHEN type = 'CREDIT' THEN amount 
            WHEN type = 'DEBIT' THEN -amount 
            ELSE 0 
        END
    )
    FROM transactions
""")
    suspend fun getBalance(): Double?


}
