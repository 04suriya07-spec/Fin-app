package com.finapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentTransactions(limit: Int): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<Transaction>>

    @Insert
    suspend fun insertTransaction(transaction: Transaction)

    @Query("SELECT COUNT(*) FROM transactions WHERE amount = :amount AND merchant = :merchant AND timestamp BETWEEN :startTime AND :endTime")
    suspend fun checkDuplicate(amount: Double, merchant: String?, startTime: Long, endTime: Long): Int

    @Query("SELECT category FROM merchant_categories WHERE merchant = :merchant")
    suspend fun getUserCategoryForMerchant(merchant: String): String?

    @Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun saveUserCategoryOverride(merchantCategory: MerchantCategory)

    @Query("UPDATE transactions SET category = :category WHERE id = :transactionId")
    suspend fun updateTransactionCategory(transactionId: Long, category: String)

    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE timestamp BETWEEN :startTime AND :endTime")
    suspend fun getTotalSpent(startTime: Long, endTime: Long): Double

    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE category = :category AND timestamp BETWEEN :startTime AND :endTime")
    suspend fun getCategorySpent(category: String, startTime: Long, endTime: Long): Double
    
    @Query("SELECT COALESCE(AVG(amount), 0) FROM transactions WHERE category = :category")
    suspend fun getAverageSpendForCategory(category: String): Double
}
