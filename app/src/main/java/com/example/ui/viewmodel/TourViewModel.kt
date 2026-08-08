package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.TourDatabase
import com.example.data.entities.Account
import com.example.data.entities.Contribution
import com.example.data.entities.Expense
import com.example.data.entities.Member
import com.example.data.entities.Tour
import com.example.data.entities.Transfer
import com.example.data.repository.TourRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AccountBalanceInfo(
    val account: Account,
    val totalInflow: Double,
    val totalOutflow: Double,
    val currentBalance: Double
)

data class MemberFinancialSummary(
    val member: Member,
    val totalContributed: Double,
    val fairShareExpense: Double,
    val netBalance: Double // > 0 means paid extra, < 0 means owes money
)

data class TourFinancialSummary(
    val totalCollected: Double = 0.0,
    val totalSpent: Double = 0.0,
    val netAvailable: Double = 0.0,
    val totalCash: Double = 0.0,
    val totalBank: Double = 0.0,
    val accountBalances: List<AccountBalanceInfo> = emptyList(),
    val memberSummaries: List<MemberFinancialSummary> = emptyList(),
    val categoryBreakdown: Map<String, Double> = emptyMap()
)

@OptIn(ExperimentalCoroutinesApi::class)
class TourViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TourRepository

    val allTours: StateFlow<List<Tour>>
    private val _activeTourId = MutableStateFlow<Long?>(null)
    val activeTourId: StateFlow<Long?> = _activeTourId.asStateFlow()

    init {
        val database = TourDatabase.getDatabase(application)
        repository = TourRepository(database)

        allTours = repository.allTours.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        viewModelScope.launch {
            val id = repository.seedInitialDataIfEmpty()
            _activeTourId.value = id
        }
    }

    fun selectTour(id: Long) {
        _activeTourId.value = id
    }

    val activeTour: StateFlow<Tour?> = _activeTourId.flatMapLatest { id ->
        if (id == null) flowOf(null) else repository.allTours.flatMapLatest { list ->
            flowOf(list.find { it.id == id })
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val members: StateFlow<List<Member>> = _activeTourId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repository.getMembers(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val accounts: StateFlow<List<Account>> = _activeTourId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repository.getAccounts(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val contributions: StateFlow<List<Contribution>> = _activeTourId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repository.getContributions(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val expenses: StateFlow<List<Expense>> = _activeTourId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repository.getExpenses(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transfers: StateFlow<List<Transfer>> = _activeTourId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repository.getTransfers(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val financialSummary: StateFlow<TourFinancialSummary> = combine(
        accounts,
        contributions,
        expenses,
        transfers,
        members
    ) { accList, contribList, expList, transList, membList ->
        val totalCollected = contribList.sumOf { it.amount }
        val totalSpent = expList.sumOf { it.amount }
        val netAvailable = totalCollected - totalSpent

        val accountBalances = accList.map { acc ->
            val contribIn = contribList.filter { it.accountId == acc.id }.sumOf { it.amount }
            val transferIn = transList.filter { it.toAccountId == acc.id }.sumOf { it.amount }
            val totalIn = acc.initialBalance + contribIn + transferIn

            val expOut = expList.filter { it.accountId == acc.id }.sumOf { it.amount }
            val transferOut = transList.filter { it.fromAccountId == acc.id }.sumOf { it.amount }
            val totalOut = expOut + transferOut

            AccountBalanceInfo(
                account = acc,
                totalInflow = totalIn,
                totalOutflow = totalOut,
                currentBalance = totalIn - totalOut
            )
        }

        val totalCash = accountBalances.filter { it.account.accountType == "CASH" }.sumOf { it.currentBalance }
        val totalBank = accountBalances.filter { it.account.accountType == "BANK" }.sumOf { it.currentBalance }

        val fairShare = if (membList.isNotEmpty()) totalSpent / membList.size else 0.0

        val memberSummaries = membList.map { m ->
            val memberContrib = contribList.filter { it.memberId == m.id }.sumOf { it.amount }
            MemberFinancialSummary(
                member = m,
                totalContributed = memberContrib,
                fairShareExpense = fairShare,
                netBalance = memberContrib - fairShare
            )
        }

        val categoryMap = expList.groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { it.amount } }

        TourFinancialSummary(
            totalCollected = totalCollected,
            totalSpent = totalSpent,
            netAvailable = netAvailable,
            totalCash = totalCash,
            totalBank = totalBank,
            accountBalances = accountBalances,
            memberSummaries = memberSummaries,
            categoryBreakdown = categoryMap
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TourFinancialSummary()
    )

    // Action methods
    fun addTour(title: String, destination: String, startDate: Long, endDate: Long, budget: Double) {
        viewModelScope.launch {
            val newId = repository.insertTour(
                Tour(
                    title = title,
                    destination = destination,
                    startDate = startDate,
                    endDate = endDate,
                    initialBudget = budget
                )
            )

            // Create default Cash & Bank accounts for new tour
            repository.insertAccount(Account(tourId = newId, accountName = "Cash in Hand Wallet", accountType = "CASH"))
            repository.insertAccount(Account(tourId = newId, accountName = "Primary Bank Account", accountType = "BANK"))

            // Create default accountant member
            repository.insertMember(Member(tourId = newId, name = "Tour Accountant", role = "Accountant"))

            _activeTourId.value = newId
        }
    }

    fun addMember(name: String, phone: String, role: String) {
        val tourId = _activeTourId.value ?: return
        viewModelScope.launch {
            repository.insertMember(Member(tourId = tourId, name = name, phone = phone, role = role))
        }
    }

    fun addAccount(accountName: String, accountType: String, initialBalance: Double) {
        val tourId = _activeTourId.value ?: return
        viewModelScope.launch {
            repository.insertAccount(
                Account(
                    tourId = tourId,
                    accountName = accountName,
                    accountType = accountType,
                    initialBalance = initialBalance
                )
            )
        }
    }

    fun addContribution(memberId: Long, accountId: Long, amount: Double, paymentMode: String, note: String) {
        val tourId = _activeTourId.value ?: return
        viewModelScope.launch {
            repository.insertContribution(
                Contribution(
                    tourId = tourId,
                    memberId = memberId,
                    accountId = accountId,
                    amount = amount,
                    paymentMode = paymentMode,
                    note = note
                )
            )
        }
    }

    fun addExpense(
        accountId: Long,
        recordedByMemberId: Long?,
        title: String,
        amount: Double,
        category: String,
        vendor: String,
        note: String
    ) {
        val tourId = _activeTourId.value ?: return
        viewModelScope.launch {
            repository.insertExpense(
                Expense(
                    tourId = tourId,
                    accountId = accountId,
                    recordedByMemberId = recordedByMemberId,
                    title = title,
                    amount = amount,
                    category = category,
                    vendor = vendor,
                    note = note
                )
            )
        }
    }

    fun addTransfer(fromAccountId: Long, toAccountId: Long, amount: Double, note: String) {
        val tourId = _activeTourId.value ?: return
        viewModelScope.launch {
            repository.insertTransfer(
                Transfer(
                    tourId = tourId,
                    fromAccountId = fromAccountId,
                    toAccountId = toAccountId,
                    amount = amount,
                    note = note
                )
            )
        }
    }

    fun deleteContribution(contribution: Contribution) {
        viewModelScope.launch { repository.deleteContribution(contribution) }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch { repository.deleteExpense(expense) }
    }

    fun deleteMember(member: Member) {
        viewModelScope.launch { repository.deleteMember(member) }
    }

    fun deleteAccount(account: Account) {
        viewModelScope.launch { repository.deleteAccount(account) }
    }

    fun deleteTour(tour: Tour) {
        viewModelScope.launch {
            repository.deleteTour(tour)
            val remaining = repository.allTours.first()
            if (remaining.isNotEmpty()) {
                _activeTourId.value = remaining.first().id
            } else {
                _activeTourId.value = null
            }
        }
    }
}
