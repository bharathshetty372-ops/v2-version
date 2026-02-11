package com.spendsense.v2.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.spendsense.v2.data.model.CategoryLog

@Dao
interface CategoryLogDao {

    @Insert
    suspend fun insert(log: CategoryLog)

    @Query("""
        SELECT * FROM category_logs
        WHERE userId = :userId
        ORDER BY id DESC
    """)
    suspend fun getLogs(userId: String): List<CategoryLog>
    @Query("SELECT * FROM category_logs WHERE userId = :userId ORDER BY id DESC")
    suspend fun getLogsByUser(userId: String): List<CategoryLog>

}

