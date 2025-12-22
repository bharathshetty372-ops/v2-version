package com.spendsense.v2.data.local.db.dao

import androidx.room.*
import com.spendsense.v2.data.local.db.entity.TransactionEntity

@Dao
interface TransactionDao {

    @Insert
    fun insert(txn: TransactionEntity)

    @Query("SELECT * FROM transactions WHERE bankId = :bankId ORDER BY timestamp DESC")
    fun getTransactionsByBank(bankId: Int): List<TransactionEntity>

    @Query("DELETE FROM transactions WHERE bankId = :bankId")
    fun deleteByBankId(bankId: Int)
}
