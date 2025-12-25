package com.finapp.domain.feedback

import com.finapp.data.Transaction
import com.finapp.data.repository.MonthlyIntentRepository
import com.finapp.data.repository.TransactionRepository
import com.finapp.domain.Category
import javax.inject.Inject

class SpendFeedbackEngine @Inject constructor(
    private val intentRepo: MonthlyIntentRepository,
    private val transactionDao: com.finapp.data.TransactionDao
) {
    suspend fun generate(transaction: Transaction): String? {
        val intent = intentRepo.getCurrentIntent() ?: return null
        val (start, end) = getMonthRange()

        val totalSpent = transactionDao.getTotalSpent(start, end)
        val categorySpent = try {
             // We need to resolve category from enum string
             val cat = Category.fromString(transaction.category)
             transactionDao.getCategorySpent(cat.name, start, end)
        } catch (e: Exception) {
             0.0
        }

        // 1️⃣ Total intent breached
        if (totalSpent > intent.totalLimit) {
            return "You've crossed your monthly spending intent."
        }

        // 2️⃣ Category nearing limit
        val cat = Category.fromString(transaction.category)
        val categoryLimit = intent.limitFor(cat)
        if (categoryLimit != null && categorySpent > categoryLimit * 0.9) {
            return "You're close to your ${cat.name.lowercase()} limit."
        }

        // 3️⃣ Unusual spend (simple 2x average heuristic)
        val avg = transactionDao.getAverageSpendForCategory(cat.name)
        if (avg > 0 && transaction.amount > avg * 2) {
            return "This is higher than your usual ${cat.name.lowercase()} spend."
        }

        return null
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
