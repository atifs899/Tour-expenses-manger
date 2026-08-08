package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.dao.AccountDao
import com.example.data.dao.ContributionDao
import com.example.data.dao.ExpenseDao
import com.example.data.dao.MemberDao
import com.example.data.dao.TourDao
import com.example.data.dao.TransferDao
import com.example.data.entities.Account
import com.example.data.entities.Contribution
import com.example.data.entities.Expense
import com.example.data.entities.Member
import com.example.data.entities.Tour
import com.example.data.entities.Transfer

@Database(
    entities = [
        Tour::class,
        Member::class,
        Account::class,
        Contribution::class,
        Expense::class,
        Transfer::class
    ],
    version = 1,
    exportSchema = false
)
abstract class TourDatabase : RoomDatabase() {
    abstract fun tourDao(): TourDao
    abstract fun memberDao(): MemberDao
    abstract fun accountDao(): AccountDao
    abstract fun contributionDao(): ContributionDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun transferDao(): TransferDao

    companion object {
        @Volatile
        private var INSTANCE: TourDatabase? = null

        fun getDatabase(context: Context): TourDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TourDatabase::class.java,
                    "tour_accountant_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
