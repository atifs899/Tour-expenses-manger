package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Money
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entities.Account
import com.example.data.entities.Contribution
import com.example.data.entities.Expense
import com.example.data.entities.Member
import com.example.data.entities.Tour
import com.example.data.entities.Transfer
import com.example.ui.components.FrostedGlassCard
import com.example.ui.utils.Formatters
import com.example.ui.viewmodel.TourFinancialSummary

@Composable
fun DashboardScreen(
    activeTour: Tour?,
    allTours: List<Tour>,
    summary: TourFinancialSummary,
    accounts: List<Account>,
    members: List<Member>,
    contributions: List<Contribution>,
    expenses: List<Expense>,
    transfers: List<Transfer>,
    onSelectTour: (Long) -> Unit,
    onOpenAddTour: () -> Unit,
    onOpenAddContribution: () -> Unit,
    onOpenAddExpense: () -> Unit,
    onOpenAddTransfer: () -> Unit,
    onNavigateToExpenses: () -> Unit,
    onNavigateToContributions: () -> Unit,
    onNavigateToAccounts: () -> Unit
) {
    var tourDropdownExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Tour Header Banner / Selector
        item {
            Spacer(modifier = Modifier.height(8.dp))
            FrostedGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tour_header_banner"),
                cornerRadius = 20.dp,
                backgroundColor = Color(0x26FFFFFF)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.FlightTakeoff,
                                contentDescription = null,
                                tint = Color(0xFF818CF8),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = activeTour?.destination?.ifBlank { "Active Tour" } ?: "Select Tour",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFF818CF8)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = activeTour?.title ?: "No Tour Selected",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Box {
                        OutlinedButton(
                            onClick = { tourDropdownExpanded = true },
                            modifier = Modifier.testTag("switch_tour_button")
                        ) {
                            Text("Switch Tour", style = MaterialTheme.typography.labelMedium, color = Color.White)
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.White)
                        }

                        DropdownMenu(
                            expanded = tourDropdownExpanded,
                            onDismissRequest = { tourDropdownExpanded = false }
                        ) {
                            allTours.forEach { t ->
                                DropdownMenuItem(
                                    text = { Text(t.title) },
                                    onClick = {
                                        onSelectTour(t.id)
                                        tourDropdownExpanded = false
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Add, contentDescription = null, tint = Color(0xFF818CF8))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("+ Create New Tour", color = Color(0xFF818CF8), fontWeight = FontWeight.Bold)
                                    }
                                },
                                onClick = {
                                    tourDropdownExpanded = false
                                    onOpenAddTour()
                                }
                            )
                        }
                    }
                }
            }
        }

        // Hero Main Financial Summary Card (Total Available Fund)
        item {
            FrostedGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("main_financial_summary_card"),
                cornerRadius = 28.dp,
                backgroundColor = Color(0x331E1B4B),
                borderColor = Color(0x4D818CF8)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Column {
                        Text(
                            text = "TOTAL AVAILABLE TOUR FUND",
                            style = MaterialTheme.typography.labelMedium.copy(
                                letterSpacing = 1.2.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = Color(0xFF94A3B8)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = Formatters.formatCurrency(summary.netAvailable),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 34.sp
                            ),
                            color = if (summary.netAvailable >= 0) Color(0xFF38BDF8) else Color(0xFFF87171)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Inflow vs Outflow pill row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            FrostedGlassCard(
                                modifier = Modifier.weight(1f),
                                cornerRadius = 16.dp,
                                backgroundColor = Color(0x2610B981)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF10B981).copy(alpha = 0.3f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ArrowDownward,
                                            contentDescription = null,
                                            tint = Color(0xFF34D399),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text("Collected", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                                        Text(
                                            Formatters.formatCurrency(summary.totalCollected),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White
                                        )
                                    }
                                }
                            }

                            FrostedGlassCard(
                                modifier = Modifier.weight(1f),
                                cornerRadius = 16.dp,
                                backgroundColor = Color(0x26EF4444)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFEF4444).copy(alpha = 0.3f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ArrowUpward,
                                            contentDescription = null,
                                            tint = Color(0xFFF87171),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text("Total Spent", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                                        Text(
                                            Formatters.formatCurrency(summary.totalSpent),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Cash vs Bank Account Breakdown Cards (Specific User Requirement!)
        item {
            Text(
                text = "FUNDS LOCATION BREAKDOWN",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFFA5B4FC)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Cash Funds Card
                FrostedGlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("cash_balance_card"),
                    cornerRadius = 20.dp,
                    backgroundColor = Color(0x2610B981),
                    borderColor = Color(0x4D34D399),
                    onClick = onNavigateToAccounts
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF34D399).copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Money, contentDescription = null, tint = Color(0xFF34D399))
                            }
                            Text(
                                "CASH",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF34D399)
                            )
                        }
                        Text("Funds in Cash", style = MaterialTheme.typography.bodyMedium, color = Color(0xFFCBD5E1))
                        Text(
                            Formatters.formatCurrency(summary.totalCash),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }

                // Bank Funds Card
                FrostedGlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("bank_balance_card"),
                    cornerRadius = 20.dp,
                    backgroundColor = Color(0x260284C7),
                    borderColor = Color(0x4D38BDF8),
                    onClick = onNavigateToAccounts
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF38BDF8).copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.AccountBalance, contentDescription = null, tint = Color(0xFF38BDF8))
                            }
                            Text(
                                "BANK/UPI",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF38BDF8)
                            )
                        }
                        Text("Funds in Bank", style = MaterialTheme.typography.bodyMedium, color = Color(0xFFCBD5E1))
                        Text(
                            Formatters.formatCurrency(summary.totalBank),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Quick Accountant Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenAddContribution,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("add_contribution_action_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                ) {
                    Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("+ Collect", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onOpenAddExpense,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("add_expense_action_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("+ Expense", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onOpenAddTransfer,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("add_transfer_action_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1))
                ) {
                    Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Transfer", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Expenditure by Category Section
        if (summary.categoryBreakdown.isNotEmpty()) {
            item {
                FrostedGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 20.dp
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Category, contentDescription = null, tint = Color(0xFF818CF8))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Expenses Category Breakdown", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            }
                            Text(
                                "View All",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF818CF8),
                                modifier = Modifier.clickable { onNavigateToExpenses() }
                            )
                        }

                        summary.categoryBreakdown.forEach { (category, amount) ->
                            val percent = if (summary.totalSpent > 0) (amount / summary.totalSpent).toFloat() else 0f
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(category, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = Color.White)
                                    Text("${Formatters.formatCurrency(amount)} (${(percent * 100).toInt()}%)", style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { percent },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = Color(0xFF818CF8),
                                    trackColor = Color(0x33FFFFFF)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent Audit Activity Feed Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "RECENT TRANSACTIONS LOG",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFFA5B4FC)
                )
                Text(
                    "See All Expenses",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF818CF8),
                    modifier = Modifier.clickable { onNavigateToExpenses() }
                )
            }
        }

        // List Expenses preview
        if (expenses.isEmpty() && contributions.isEmpty()) {
            item {
                FrostedGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(40.dp), tint = Color(0xFF94A3B8))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No Transactions Yet", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text("Tap + Collect or + Expense above to start recording tour funds.", style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
                    }
                }
            }
        } else {
            val combinedList = (expenses.take(5)).sortedByDescending { it.date }
            items(combinedList) { expense ->
                val acc = accounts.find { it.id == expense.accountId }
                FrostedGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEF4444).copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Receipt, contentDescription = null, tint = Color(0xFFF87171))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(expense.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = Color.White)
                                Text(
                                    "${expense.category} • ${acc?.accountName ?: "Account"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF94A3B8)
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "- ${Formatters.formatCurrency(expense.amount)}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFF87171)
                            )
                            Text(
                                Formatters.formatDate(expense.date),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

