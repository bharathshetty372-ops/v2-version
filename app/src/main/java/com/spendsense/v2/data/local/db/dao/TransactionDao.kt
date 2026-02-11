package com.spendsense.v2.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.spendsense.v2.data.model.Transaction
import com.spendsense.v2.data.model.CategorySum

@Dao
interface TransactionDao {

    // ---------------------------------------
    // INSERT
    // ---------------------------------------

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(transaction: Transaction): Long


    // ---------------------------------------
    // GET ALL TRANSACTIONS (PRIMARY BANK)
    // ---------------------------------------

    @Query("""
        SELECT * FROM transactions 
        WHERE bankId = :bankId
        AND userId = :userId
        ORDER BY timestamp DESC
    """)
    suspend fun getTransactionsByBank(
        bankId: Int,
        userId: String
    ): List<Transaction>


    // ---------------------------------------
    // FULL BALANCE (ALL TIME)
    // ---------------------------------------

    @Query("""
        SELECT SUM(
            CASE 
                WHEN UPPER(type) LIKE '%CREDIT%' THEN amount 
                WHEN UPPER(type) LIKE '%DEBIT%' THEN -amount 
                ELSE 0 
            END
        ) 
        FROM transactions
        WHERE bankId = :bankId
        AND userId = :userId
    """)
    suspend fun getBalanceByBank(
        bankId: Int,
        userId: String
    ): Double?


    // ---------------------------------------
    // MONTHLY INCOME (FIXED FOR AIRTEL)
    // ---------------------------------------

    @Query("""
        SELECT SUM(amount)
        FROM transactions
        WHERE bankId = :bankId
        AND userId = :userId
        AND timestamp >= :start
        AND timestamp < :end
        AND UPPER(type) LIKE '%CREDIT%'
    """)
    suspend fun getMonthlyIncome(
        bankId: Int,
        userId: String,
        start: Long,
        end: Long
    ): Double?


    // ---------------------------------------
    // MONTHLY EXPENSE (FIXED FOR AIRTEL)
    // ---------------------------------------

    @Query("""
        SELECT SUM(amount)
        FROM transactions
        WHERE bankId = :bankId
        AND userId = :userId
        AND timestamp >= :start
        AND timestamp < :end
        AND UPPER(type) LIKE '%DEBIT%'
    """)
    suspend fun getMonthlyExpense(
        bankId: Int,
        userId: String,
        start: Long,
        end: Long
    ): Double?


    // ---------------------------------------
    // UPDATE CATEGORY (3-dot menu)
    // ---------------------------------------

    @Query("UPDATE transactions SET category = :category WHERE id = :id")
    suspend fun updateCategory(
        id: Int,
        category: String
    )
    @Query("""
    SELECT category AS category, SUM(amount) AS total
    FROM transactions
    WHERE bankId = :bankId
    AND userId = :userId
    AND UPPER(type) LIKE '%DEBIT%'
    GROUP BY category
""")

    suspend fun getExpenseByCategory(
        bankId: Int,
        userId: String
    ): List<CategorySum>
    @Query("""
    SELECT category as category,
           SUM(amount) as total
    FROM transactions
    WHERE bankId = :bankId
      AND userId = :userId
      AND timestamp >= :start
      AND timestamp < :end
      AND UPPER(type) LIKE '%DEBIT%'
    GROUP BY category
    ORDER BY total DESC
""")
    suspend fun getExpenseByCategory(
        bankId: Int,
        userId: String,
        start: Long,
        end: Long
    ): List<CategorySum>

}
