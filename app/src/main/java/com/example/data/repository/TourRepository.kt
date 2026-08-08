package com.example.data.repository

import com.example.data.database.TourDatabase
import com.example.data.entities.Account
import com.example.data.entities.Contribution
import com.example.data.entities.Expense
import com.example.data.entities.Member
import com.example.data.entities.Tour
import com.example.data.entities.Transfer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.Calendar

class TourRepository(private val db: TourDatabase) {

    val allTours: Flow<List<Tour>> = db.tourDao().getAllTours()

    fun getMembers(tourId: Long): Flow<List<Member>> = db.memberDao().getMembersByTour(tourId)

    fun getAccounts(tourId: Long): Flow<List<Account>> = db.accountDao().getAccountsByTour(tourId)

    fun getContributions(tourId: Long): Flow<List<Contribution>> = db.contributionDao().getContributionsByTour(tourId)

    fun getExpenses(tourId: Long): Flow<List<Expense>> = db.expenseDao().getExpensesByTour(tourId)

    fun getTransfers(tourId: Long): Flow<List<Transfer>> = db.transferDao().getTransfersByTour(tourId)

    suspend fun insertTour(tour: Tour): Long = db.tourDao().insertTour(tour)

    suspend fun insertMember(member: Member): Long = db.memberDao().insertMember(member)

    suspend fun insertAccount(account: Account): Long = db.accountDao().insertAccount(account)

    suspend fun insertContribution(contribution: Contribution): Long = db.contributionDao().insertContribution(contribution)

    suspend fun insertExpense(expense: Expense): Long = db.expenseDao().insertExpense(expense)

    suspend fun insertTransfer(transfer: Transfer): Long = db.transferDao().insertTransfer(transfer)

    suspend fun deleteContribution(contribution: Contribution) = db.contributionDao().deleteContribution(contribution)

    suspend fun deleteExpense(expense: Expense) = db.expenseDao().deleteExpense(expense)

    suspend fun deleteMember(member: Member) = db.memberDao().deleteMember(member)

    suspend fun deleteAccount(account: Account) = db.accountDao().deleteAccount(account)

    suspend fun deleteTour(tour: Tour) = db.tourDao().deleteTour(tour)

    suspend fun seedInitialDataIfEmpty(): Long {
        val tours = db.tourDao().getAllTours().first()
        if (tours.isNotEmpty()) {
            return tours.first().id
        }

        // Create initial sample Tour
        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance()
        val startDate = cal.timeInMillis
        cal.add(Calendar.DAY_OF_MONTH, 5)
        val endDate = cal.timeInMillis

        val tourId = db.tourDao().insertTour(
            Tour(
                title = "Hunza & Skardu Valley Tour 2026",
                destination = "Hunza, GB",
                startDate = startDate,
                endDate = endDate,
                status = "ACTIVE",
                initialBudget = 150000.0
            )
        )

        // Seed Members
        val accountantId = db.memberDao().insertMember(Member(tourId = tourId, name = "Alex (Accountant)", phone = "+92 300 1234567", role = "Tour Accountant"))
        val m1 = db.memberDao().insertMember(Member(tourId = tourId, name = "Hamza Khan", phone = "+92 301 9876543", role = "Member"))
        val m2 = db.memberDao().insertMember(Member(tourId = tourId, name = "Ayesha Ahmed", phone = "+92 302 8765432", role = "Member"))
        val m3 = db.memberDao().insertMember(Member(tourId = tourId, name = "Usman Ali", phone = "+92 303 7654321", role = "Member"))
        val m4 = db.memberDao().insertMember(Member(tourId = tourId, name = "Zainab Malik", phone = "+92 304 6543210", role = "Member"))

        // Seed Accounts (Cash & Bank)
        val cashAccount = db.accountDao().insertAccount(Account(tourId = tourId, accountName = "Cash in Hand Wallet", accountType = "CASH", initialBalance = 0.0))
        val bankAccount = db.accountDao().insertAccount(Account(tourId = tourId, accountName = "Meezan Bank (Tour Account)", accountType = "BANK", initialBalance = 0.0))

        // Seed Contributions
        db.contributionDao().insertContribution(Contribution(tourId = tourId, memberId = accountantId, accountId = bankAccount, amount = 30000.0, paymentMode = "UPI/Bank", note = "Advance fund payment"))
        db.contributionDao().insertContribution(Contribution(tourId = tourId, memberId = m1, accountId = bankAccount, amount = 30000.0, paymentMode = "UPI/Bank", note = "Bank Transfer"))
        db.contributionDao().insertContribution(Contribution(tourId = tourId, memberId = m2, accountId = cashAccount, amount = 25000.0, paymentMode = "Cash", note = "Handed cash to accountant"))
        db.contributionDao().insertContribution(Contribution(tourId = tourId, memberId = m3, accountId = bankAccount, amount = 30000.0, paymentMode = "UPI/Bank", note = "Online transfer"))
        db.contributionDao().insertContribution(Contribution(tourId = tourId, memberId = m4, accountId = cashAccount, amount = 15000.0, paymentMode = "Cash", note = "First installment cash"))

        // Seed Transfers (Bank to Cash)
        db.transferDao().insertTransfer(Transfer(tourId = tourId, fromAccountId = bankAccount, toAccountId = cashAccount, amount = 20000.0, note = "ATM Cash Withdrawal for local trip expenses"))

        // Seed Expenses
        db.expenseDao().insertExpense(Expense(tourId = tourId, accountId = bankAccount, recordedByMemberId = accountantId, title = "Coaster Bus Booking (Islamabad - Hunza)", amount = 45000.0, category = "Transport & Fuel", vendor = "Faisal Movers", note = "Group Coaster transport"))
        db.expenseDao().insertExpense(Expense(tourId = tourId, accountId = cashAccount, recordedByMemberId = accountantId, title = "Highway Restaurant Lunch", amount = 6500.0, category = "Food & Dining", vendor = "Abbottabad Heights Dhaba", note = "Lunch for group members"))
        db.expenseDao().insertExpense(Expense(tourId = tourId, accountId = bankAccount, recordedByMemberId = accountantId, title = "Hotel Booking Advance (Hunza)", amount = 40000.0, category = "Lodging & Stay", vendor = "Hunza Serena Resort", note = "Rooms reserved for 3 nights"))
        db.expenseDao().insertExpense(Expense(tourId = tourId, accountId = cashAccount, recordedByMemberId = accountantId, title = "Attabad Lake Boating & Entry", amount = 12000.0, category = "Tickets & Entry", vendor = "Boating Club", note = "Boating passes for group"))

        return tourId
    }
}
