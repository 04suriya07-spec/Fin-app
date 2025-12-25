package com.finapp.data.repository

import com.finapp.data.MonthlyIntent
import com.finapp.data.MonthlyIntentDao
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MonthlyIntentRepository @Inject constructor(
    private val dao: MonthlyIntentDao
) {
    suspend fun getCurrentIntent(): MonthlyIntent? {
        return dao.getIntent(getCurrentMonthYear())
    }

    suspend fun saveIntent(intent: MonthlyIntent) {
        dao.upsert(intent)
    }
    
    fun getCurrentMonthYear(): String {
        return SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())
    }
}
