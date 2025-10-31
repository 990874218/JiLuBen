package com.example.jiluben.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.jiluben.model.Transaction

@Dao
interface TransactionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(transactions: List<Transaction>)

    @Update
    suspend fun updateTransaction(transaction: Transaction)

    @Delete
    suspend fun deleteTransaction(transaction: Transaction)

    @Query("SELECT * FROM `transaction` ORDER BY time DESC")
    suspend fun getAllTransactions(): List<Transaction>

    // 本月总收入/支出
    @Query(
        "SELECT SUM(amount) FROM `transaction` " +
            "WHERE type = :type AND strftime('%Y-%m', time / 1000, 'unixepoch', 'localtime') = :month",
    )
    suspend fun getMonthlySum(
        type: String,
        month: String,
    ): Double?

    // 本月按分类汇总支出
    @Query(
        """
        SELECT category AS category, SUM(amount) AS total
        FROM `transaction`
        WHERE type = '支出'
          AND strftime('%Y-%m', time / 1000, 'unixepoch', 'localtime') = :month
        GROUP BY category
        HAVING total > 0
        ORDER BY total DESC
        """,
    )
    suspend fun getMonthlyExpenseByCategory(month: String): List<com.example.jiluben.model.CategorySum>

    @Query(
        "SELECT * FROM `transaction` " +
            "WHERE strftime('%Y-%m', time / 1000, 'unixepoch', 'localtime') = :month " +
            "ORDER BY time DESC",
    )
    suspend fun getTransactionsByMonth(month: String): List<Transaction>
}
