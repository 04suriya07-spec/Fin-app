package com.finapp.domain.categorization

import com.finapp.data.MerchantCategory
import com.finapp.data.TransactionDao
import com.finapp.domain.Category
import javax.inject.Inject

class UserCategoryOverrides @Inject constructor(
    private val dao: TransactionDao
) {
    suspend fun getOverride(merchant: String): Category? {
        val categoryName = dao.getUserCategoryForMerchant(merchant)
        return categoryName?.let { Category.fromString(it) }
    }

    suspend fun saveOverride(merchant: String, category: Category) {
        dao.saveUserCategoryOverride(MerchantCategory(merchant, category.name))
    }
}
