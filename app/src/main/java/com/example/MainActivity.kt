package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AddAccountDialog
import com.example.ui.components.AddContributionDialog
import com.example.ui.components.AddExpenseDialog
import com.example.ui.components.AddMemberDialog
import com.example.ui.components.AddTourDialog
import com.example.ui.components.AddTransferDialog
import com.example.ui.screens.AccountsScreen
import com.example.ui.screens.ContributionsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExpensesScreen
import com.example.ui.screens.MembersScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.ToursScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.TourViewModel

enum class NavigationTab(val title: String) {
    DASHBOARD("Dashboard"),
    COLLECT("Contributions"),
    EXPENSES("Expenses"),
    MEMBERS("Members"),
    ACCOUNTS("Accounts"),
    REPORTS("Audit Report"),
    TOURS("Tours")
}

class MainActivity : ComponentActivity() {

    private val viewModel: TourViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val activeTour by viewModel.activeTour.collectAsStateWithLifecycle()
                val allTours by viewModel.allTours.collectAsStateWithLifecycle()
                val activeTourId by viewModel.activeTourId.collectAsStateWithLifecycle()

                val summary by viewModel.financialSummary.collectAsStateWithLifecycle()
                val members by viewModel.members.collectAsStateWithLifecycle()
                val accounts by viewModel.accounts.collectAsStateWithLifecycle()
                val contributions by viewModel.contributions.collectAsStateWithLifecycle()
                val expenses by viewModel.expenses.collectAsStateWithLifecycle()
                val transfers by viewModel.transfers.collectAsStateWithLifecycle()

                var currentTab by remember { mutableStateOf(NavigationTab.DASHBOARD) }

                // Dialog states
                var showAddContributionDialog by remember { mutableStateOf(false) }
                var showAddExpenseDialog by remember { mutableStateOf(false) }
                var showAddTransferDialog by remember { mutableStateOf(false) }
                var showAddMemberDialog by remember { mutableStateOf(false) }
                var showAddAccountDialog by remember { mutableStateOf(false) }
                var showAddTourDialog by remember { mutableStateOf(false) }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF0F172A),
                                    Color(0xFF1E1B4B),
                                    Color(0xFF0F172A)
                                )
                            )
                        )
                ) {
                    Scaffold(
                        containerColor = Color.Transparent,
                        topBar = {
                            TopAppBar(
                                title = {
                                    Text(
                                        text = when (currentTab) {
                                            NavigationTab.DASHBOARD -> "Tour Accountant"
                                            NavigationTab.COLLECT -> "Member Contributions"
                                            NavigationTab.EXPENSES -> "Tour Expenses"
                                            NavigationTab.MEMBERS -> "Tour Members"
                                            NavigationTab.ACCOUNTS -> "Cash & Bank Accounts"
                                            NavigationTab.REPORTS -> "Audit Statement"
                                            NavigationTab.TOURS -> "Tour Trips"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = Color(0x330F172A),
                                    titleContentColor = Color.White
                                )
                            )
                        },
                        bottomBar = {
                            NavigationBar(
                                modifier = Modifier.testTag("bottom_navigation_bar"),
                                containerColor = Color(0xCC0F172A),
                                contentColor = Color(0xFF818CF8)
                            ) {
                                NavigationBarItem(
                                    selected = (currentTab == NavigationTab.DASHBOARD),
                                    onClick = { currentTab = NavigationTab.DASHBOARD },
                                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                                    label = { Text("Overview") },
                                    modifier = Modifier.testTag("nav_dashboard")
                                )
                                NavigationBarItem(
                                    selected = (currentTab == NavigationTab.COLLECT),
                                    onClick = { currentTab = NavigationTab.COLLECT },
                                    icon = { Icon(Icons.Default.Payments, contentDescription = "Collect") },
                                    label = { Text("Funds In") },
                                    modifier = Modifier.testTag("nav_contributions")
                                )
                                NavigationBarItem(
                                    selected = (currentTab == NavigationTab.EXPENSES),
                                    onClick = { currentTab = NavigationTab.EXPENSES },
                                    icon = { Icon(Icons.Default.Receipt, contentDescription = "Expenses") },
                                    label = { Text("Expenses") },
                                    modifier = Modifier.testTag("nav_expenses")
                                )
                                NavigationBarItem(
                                    selected = (currentTab == NavigationTab.MEMBERS),
                                    onClick = { currentTab = NavigationTab.MEMBERS },
                                    icon = { Icon(Icons.Default.Group, contentDescription = "Members") },
                                    label = { Text("Members") },
                                    modifier = Modifier.testTag("nav_members")
                                )
                                NavigationBarItem(
                                    selected = (currentTab == NavigationTab.ACCOUNTS),
                                    onClick = { currentTab = NavigationTab.ACCOUNTS },
                                    icon = { Icon(Icons.Default.AccountBalance, contentDescription = "Accounts") },
                                    label = { Text("Cash/Bank") },
                                    modifier = Modifier.testTag("nav_accounts")
                                )
                                NavigationBarItem(
                                    selected = (currentTab == NavigationTab.REPORTS),
                                    onClick = { currentTab = NavigationTab.REPORTS },
                                    icon = { Icon(Icons.Default.Assessment, contentDescription = "Reports") },
                                    label = { Text("Report") },
                                    modifier = Modifier.testTag("nav_reports")
                                )
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            when (currentTab) {
                            NavigationTab.DASHBOARD -> DashboardScreen(
                                activeTour = activeTour,
                                allTours = allTours,
                                summary = summary,
                                accounts = accounts,
                                members = members,
                                contributions = contributions,
                                expenses = expenses,
                                transfers = transfers,
                                onSelectTour = { id -> viewModel.selectTour(id) },
                                onOpenAddTour = { showAddTourDialog = true },
                                onOpenAddContribution = { showAddContributionDialog = true },
                                onOpenAddExpense = { showAddExpenseDialog = true },
                                onOpenAddTransfer = { showAddTransferDialog = true },
                                onNavigateToExpenses = { currentTab = NavigationTab.EXPENSES },
                                onNavigateToContributions = { currentTab = NavigationTab.COLLECT },
                                onNavigateToAccounts = { currentTab = NavigationTab.ACCOUNTS }
                            )

                            NavigationTab.COLLECT -> ContributionsScreen(
                                contributions = contributions,
                                members = members,
                                accounts = accounts,
                                onOpenAddContribution = { showAddContributionDialog = true },
                                onDeleteContribution = { c -> viewModel.deleteContribution(c) }
                            )

                            NavigationTab.EXPENSES -> ExpensesScreen(
                                expenses = expenses,
                                accounts = accounts,
                                members = members,
                                onOpenAddExpense = { showAddExpenseDialog = true },
                                onDeleteExpense = { e -> viewModel.deleteExpense(e) }
                            )

                            NavigationTab.MEMBERS -> MembersScreen(
                                memberSummaries = summary.memberSummaries,
                                onOpenAddMember = { showAddMemberDialog = true },
                                onOpenAddContributionForMember = { showAddContributionDialog = true },
                                onDeleteMember = { m -> viewModel.deleteMember(m) }
                            )

                            NavigationTab.ACCOUNTS -> AccountsScreen(
                                accountBalances = summary.accountBalances,
                                transfers = transfers,
                                accounts = accounts,
                                onOpenAddAccount = { showAddAccountDialog = true },
                                onOpenAddTransfer = { showAddTransferDialog = true },
                                onDeleteAccount = { a -> viewModel.deleteAccount(a) }
                            )

                            NavigationTab.REPORTS -> ReportsScreen(
                                activeTour = activeTour,
                                summary = summary
                            )

                            NavigationTab.TOURS -> ToursScreen(
                                allTours = allTours,
                                activeTourId = activeTourId,
                                onSelectTour = { id -> viewModel.selectTour(id) },
                                onOpenAddTour = { showAddTourDialog = true },
                                onDeleteTour = { t -> viewModel.deleteTour(t) }
                            )
                        }
                    }

                    // Dialogs
                    if (showAddContributionDialog) {
                        AddContributionDialog(
                            members = members,
                            accounts = accounts,
                            onDismiss = { showAddContributionDialog = false },
                            onSubmit = { mId, aId, amount, mode, note ->
                                viewModel.addContribution(mId, aId, amount, mode, note)
                                showAddContributionDialog = false
                            }
                        )
                    }

                    if (showAddExpenseDialog) {
                        AddExpenseDialog(
                            accounts = accounts,
                            members = members,
                            onDismiss = { showAddExpenseDialog = false },
                            onSubmit = { aId, mId, title, amount, cat, vendor, note ->
                                viewModel.addExpense(aId, mId, title, amount, cat, vendor, note)
                                showAddExpenseDialog = false
                            }
                        )
                    }

                    if (showAddTransferDialog) {
                        AddTransferDialog(
                            accounts = accounts,
                            onDismiss = { showAddTransferDialog = false },
                            onSubmit = { fromId, toId, amount, note ->
                                viewModel.addTransfer(fromId, toId, amount, note)
                                showAddTransferDialog = false
                            }
                        )
                    }

                    if (showAddMemberDialog) {
                        AddMemberDialog(
                            onDismiss = { showAddMemberDialog = false },
                            onSubmit = { name, phone, role ->
                                viewModel.addMember(name, phone, role)
                                showAddMemberDialog = false
                            }
                        )
                    }

                    if (showAddAccountDialog) {
                        AddAccountDialog(
                            onDismiss = { showAddAccountDialog = false },
                            onSubmit = { name, type, bal ->
                                viewModel.addAccount(name, type, bal)
                                showAddAccountDialog = false
                            }
                        )
                    }

                    if (showAddTourDialog) {
                        AddTourDialog(
                            onDismiss = { showAddTourDialog = false },
                            onSubmit = { title, dest, start, end, budget ->
                                viewModel.addTour(title, dest, start, end, budget)
                                showAddTourDialog = false
                            }
                        )
                    }
                }
            }
        }
    }
}
}

