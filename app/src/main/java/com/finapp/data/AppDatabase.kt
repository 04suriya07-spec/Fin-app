package com.finapp.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [Transaction::class, MerchantCategory::class, MonthlyIntent::class], version = 3, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun monthlyIntentDao(): MonthlyIntentDao
}
