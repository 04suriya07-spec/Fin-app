package com.finapp.domain.categorization

import com.finapp.data.Transaction
import com.finapp.domain.Category
import javax.inject.Inject

class CategoryResolver @Inject constructor(
    private val overrides: UserCategoryOverrides
) {

    suspend fun resolve(transaction: Transaction): Category {
        val merchant = transaction.merchant?.lowercase() ?: return Category.OTHER

        // 1️⃣ User override has highest priority
        overrides.getOverride(merchant)?.let {
            return it
        }

        // 2️⃣ Rule-based resolution
        return when {
            CategoryRules.FOOD.any { merchant.contains(it) } ->
                Category.FOOD

            CategoryRules.TRANSPORT.any { merchant.contains(it) } ->
                Category.TRANSPORT

            CategoryRules.BILLS.any { merchant.contains(it) } ->
                Category.BILLS

            CategoryRules.SHOPPING.any { merchant.contains(it) } ->
                Category.SHOPPING

            else -> Category.OTHER
        }
    }
}
