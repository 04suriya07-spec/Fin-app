package com.finapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.finapp.domain.Category

@Entity
data class MonthlyIntent(
    @PrimaryKey
    val monthYear: String, // Format: "yyyy-MM" e.g., "2025-12"
    val totalLimit: Double,
    val foodLimit: Double? = null,
    val transportLimit: Double? = null,
    val billsLimit: Double? = null,
    val shoppingLimit: Double? = null
) {
    fun limitFor(category: Category): Double? = when (category) {
        Category.FOOD -> foodLimit
        Category.TRANSPORT -> transportLimit
        Category.BILLS -> billsLimit
        Category.SHOPPING -> shoppingLimit
        else -> null
    }
}
