package com.example.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tours")
data class Tour(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val destination: String,
    val startDate: Long,
    val endDate: Long,
    val status: String = "ACTIVE",
    val initialBudget: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "members")
data class Member(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tourId: Long,
    val name: String,
    val phone: String = "",
    val role: String = "Member"
)

@Entity(tableName = "accounts")
data class Account(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tourId: Long,
    val accountName: String,
    val accountType: String, // "CASH" or "BANK"
    val initialBalance: Double = 0.0
)

@Entity(tableName = "contributions")
data class Contribution(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tourId: Long,
    val memberId: Long,
    val accountId: Long,
    val amount: Double,
    val date: Long = System.currentTimeMillis(),
    val paymentMode: String = "Cash",
    val note: String = ""
)

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tourId: Long,
    val accountId: Long,
    val recordedByMemberId: Long? = null,
    val title: String,
    val amount: Double,
    val category: String, // "Food & Dining", "Transport", "Lodging", etc.
    val date: Long = System.currentTimeMillis(),
    val vendor: String = "",
    val note: String = ""
)

@Entity(tableName = "transfers")
data class Transfer(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tourId: Long,
    val fromAccountId: Long,
    val toAccountId: Long,
    val amount: Double,
    val date: Long = System.currentTimeMillis(),
    val note: String = ""
)
