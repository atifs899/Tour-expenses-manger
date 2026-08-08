package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.entities.Account
import com.example.data.entities.Contribution
import com.example.data.entities.Expense
import com.example.data.entities.Member
import com.example.data.entities.Tour
import com.example.data.entities.Transfer
import kotlinx.coroutines.flow.Flow

@Dao
interface TourDao {
    @Query("SELECT * FROM tours ORDER BY createdAt DESC")
    fun getAllTours(): Flow<List<Tour>>

    @Query("SELECT * FROM tours WHERE id = :tourId")
    fun getTourById(tourId: Long): Flow<Tour?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTour(tour: Tour): Long

    @Update
    suspend fun updateTour(tour: Tour)

    @Delete
    suspend fun deleteTour(tour: Tour)
}

@Dao
interface MemberDao {
    @Query("SELECT * FROM members WHERE tourId = :tourId ORDER BY name ASC")
    fun getMembersByTour(tourId: Long): Flow<List<Member>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: Member): Long

    @Update
    suspend fun updateMember(member: Member)

    @Delete
    suspend fun deleteMember(member: Member)
}

@Dao
interface AccountDao {
    @Query("SELECT * FROM accounts WHERE tourId = :tourId ORDER BY accountType DESC, accountName ASC")
    fun getAccountsByTour(tourId: Long): Flow<List<Account>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: Account): Long

    @Update
    suspend fun updateAccount(account: Account)

    @Delete
    suspend fun deleteAccount(account: Account)
}

@Dao
interface ContributionDao {
    @Query("SELECT * FROM contributions WHERE tourId = :tourId ORDER BY date DESC")
    fun getContributionsByTour(tourId: Long): Flow<List<Contribution>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContribution(contribution: Contribution): Long

    @Delete
    suspend fun deleteContribution(contribution: Contribution)
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses WHERE tourId = :tourId ORDER BY date DESC")
    fun getExpensesByTour(tourId: Long): Flow<List<Expense>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: Expense): Long

    @Delete
    suspend fun deleteExpense(expense: Expense)
}

@Dao
interface TransferDao {
    @Query("SELECT * FROM transfers WHERE tourId = :tourId ORDER BY date DESC")
    fun getTransfersByTour(tourId: Long): Flow<List<Transfer>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransfer(transfer: Transfer): Long

    @Delete
    suspend fun deleteTransfer(transfer: Transfer)
}
