package com.finapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "merchant_categories")
data class MerchantCategory(
    @PrimaryKey
    val merchant: String,
    val category: String // Stored as Enum name
)
