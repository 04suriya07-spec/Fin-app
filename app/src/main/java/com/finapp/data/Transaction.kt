package com.finapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,
    val category: String, // "Food", "Transport", "Bills", "Other"
    val timestamp: Long,
    val merchant: String?,
    val source: String, // "SMS", "MANUAL"
    val rawMessage: String?
)
