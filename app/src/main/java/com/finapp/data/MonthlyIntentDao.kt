package com.finapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface MonthlyIntentDao {
    @Query("SELECT * FROM MonthlyIntent WHERE monthYear = :monthYear")
    suspend fun getIntent(monthYear: String): MonthlyIntent?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(intent: MonthlyIntent)
}
