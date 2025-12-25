package com.finapp.di

import android.content.Context
import androidx.room.Room
import com.finapp.data.AppDatabase
import com.finapp.data.TransactionDao
import com.finapp.data.repository.TransactionRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "finapp.db"
        )
        // In a real app, you might want to provide migration strategies properly
        .fallbackToDestructiveMigration() 
        .build()
    }

    @Provides
    fun provideTransactionDao(appDatabase: AppDatabase): TransactionDao {
        return appDatabase.transactionDao()
    }

    @Provides
    @Singleton
    fun provideTransactionRepository(
        transactionDao: TransactionDao,
        categoryResolver: CategoryResolver
    ): TransactionRepository {
        return TransactionRepository(transactionDao, categoryResolver)
    }

    @Provides
    @Singleton
    fun provideUserCategoryOverrides(transactionDao: TransactionDao): UserCategoryOverrides {
        return UserCategoryOverrides(transactionDao)
    }

    @Provides
    @Singleton
    fun provideCategoryResolver(userCategoryOverrides: UserCategoryOverrides): CategoryResolver {
        return CategoryResolver(userCategoryOverrides)
    }

    @Provides
    fun provideMonthlyIntentDao(appDatabase: AppDatabase): MonthlyIntentDao {
        return appDatabase.monthlyIntentDao()
    }
}
