package com.finapp.data.repository

import com.finapp.data.Transaction
import com.finapp.data.TransactionDao
import com.finapp.domain.Category
import com.finapp.domain.categorization.CategoryResolver
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepository @Inject constructor(
    private val transactionDao: TransactionDao,
    private val categoryResolver: CategoryResolver,
    private val feedbackEngineProvider: javax.inject.Provider<com.finapp.domain.feedback.SpendFeedbackEngine> // Use Provider to avoid circular dependency loop if any
) {
    private val _feedback = kotlinx.coroutines.flow.MutableSharedFlow<String?>()
    val feedback: kotlinx.coroutines.flow.SharedFlow<String?> = _feedback

    // Adjusted for UI performance (limit 50)
    fun getRecentTransactions(): Flow<List<Transaction>> {
        return transactionDao.getRecentTransactions(50)
    }

    fun getAllTransactions(): Flow<List<Transaction>> {
        return transactionDao.getAllTransactions()
    }

    suspend fun insertTransaction(transaction: Transaction) {
        val category = categoryResolver.resolve(transaction)
        val categorizedTransaction = transaction.copy(category = category.name)
        transactionDao.insertTransaction(categorizedTransaction)
        
        // Trigger feedback
        try {
            val feedbackMsg = feedbackEngineProvider.get().generate(categorizedTransaction)
            if (feedbackMsg != null) {
                _feedback.emit(feedbackMsg)
            }
        } catch (e: Exception) {
            // Fail silently, feedback is optional
        }
    }

    suspend fun isDuplicate(amount: Double, merchant: String?, timestamp: Long): Boolean {
        // Check for duplicate within +/- 2 minutes
        val delta = 2 * 60 * 1000L // 2 minutes
        val start = timestamp - delta
        val end = timestamp + delta
        val count = transactionDao.checkDuplicate(amount, merchant, start, end)
        return count > 0
    }

    suspend fun saveUserOverride(merchant: String, category: Category) {
        transactionDao.saveUserCategoryOverride(com.finapp.data.MerchantCategory(merchant, category.name))
    }

    suspend fun updateTransactionCategory(transactionId: Long, category: Category) {
        transactionDao.updateTransactionCategory(transactionId, category.name)
    }

    suspend fun totalSpentThisMonth(): Double {
        val (start, end) = getMonthRange()
        return transactionDao.getTotalSpent(start, end)
    }

    suspend fun categorySpentThisMonth(category: Category): Double {
        val (start, end) = getMonthRange()
        return transactionDao.getCategorySpent(category.name, start, end)
    }

    suspend fun avgForCategory(category: Category): Double {
        return transactionDao.getAverageSpendForCategory(category.name)
    }
    
    private fun getMonthRange(): Pair<Long, Long> {
        val calendar = java.util.Calendar.getInstance()
        calendar.set(java.util.Calendar.DAY_OF_MONTH, 1)
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
        calendar.set(java.util.Calendar.MINUTE, 0)
        calendar.set(java.util.Calendar.SECOND, 0)
        calendar.set(java.util.Calendar.MILLISECOND, 0)
        val start = calendar.timeInMillis
        
        calendar.add(java.util.Calendar.MONTH, 1)
        val end = calendar.timeInMillis - 1
        return Pair(start, end)
    }
}
