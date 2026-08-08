package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Money
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.entities.Account
import com.example.data.entities.Transfer
import com.example.ui.components.FrostedGlassCard
import com.example.ui.utils.Formatters
import com.example.ui.viewmodel.AccountBalanceInfo

@Composable
fun AccountsScreen(
    accountBalances: List<AccountBalanceInfo>,
    transfers: List<Transfer>,
    accounts: List<Account>,
    onOpenAddAccount: () -> Unit,
    onOpenAddTransfer: () -> Unit,
    onDeleteAccount: (Account) -> Unit
) {
    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onOpenAddAccount,
                containerColor = Color(0xFF6366F1),
                contentColor = Color.White,
                modifier = Modifier.testTag("fab_add_account")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Account")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }

            // Action Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onOpenAddAccount,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("create_account_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1))
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Account")
                    }

                    OutlinedButton(
                        onClick = onOpenAddTransfer,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("transfer_cash_bank_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Transfer Funds", color = Color.White)
                    }
                }
            }

            item {
                Text(
                    "CASH & BANK ACCOUNTS",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFFA5B4FC)
                )
            }

            if (accountBalances.isEmpty()) {
                item {
                    FrostedGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 16.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("No accounts created yet", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        }
                    }
                }
            } else {
                items(accountBalances) { balanceInfo ->
                    val acc = balanceInfo.account
                    val isCash = acc.accountType == "CASH"

                    FrostedGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 20.dp,
                        backgroundColor = if (isCash) Color(0x2610B981) else Color(0x263B82F6),
                        borderColor = if (isCash) Color(0x4D34D399) else Color(0x4D60A5FA)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isCash) Color(0xFF10B981).copy(alpha = 0.3f)
                                                else Color(0xFF3B82F6).copy(alpha = 0.3f)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isCash) Icons.Default.Money else Icons.Default.AccountBalance,
                                            contentDescription = null,
                                            tint = if (isCash) Color(0xFF34D399) else Color(0xFF60A5FA)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(acc.accountName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                                        Text(
                                            if (isCash) "Cash Wallet" else "Bank Account / UPI",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isCash) Color(0xFF34D399) else Color(0xFF60A5FA)
                                        )
                                    }
                                }

                                IconButton(onClick = { onDeleteAccount(acc) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFF87171).copy(alpha = 0.8f))
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0x1F2A3858), RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Current Balance", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                                    Text(
                                        Formatters.formatCurrency(balanceInfo.currentBalance),
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = if (balanceInfo.currentBalance >= 0) Color(0xFF34D399) else Color(0xFFF87171)
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Inflow: ${Formatters.formatCurrency(balanceInfo.totalInflow)}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF34D399))
                                    Text("Outflow: ${Formatters.formatCurrency(balanceInfo.totalOutflow)}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFF87171))
                                }
                            }
                        }
                    }
                }
            }

            // Transfers History Section
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "CASH <-> BANK TRANSFERS LOG",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFFA5B4FC)
                )
            }

            if (transfers.isEmpty()) {
                item {
                    Text("No internal cash/bank transfers recorded.", style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
                }
            } else {
                items(transfers) { transfer ->
                    val fromAcc = accounts.find { it.id == transfer.fromAccountId }
                    val toAcc = accounts.find { it.id == transfer.toAccountId }

                    FrostedGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 14.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = Color(0xFFA5B4FC))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        "${fromAcc?.accountName ?: "Account"} ➔ ${toAcc?.accountName ?: "Account"}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = Color.White
                                    )
                                    if (transfer.note.isNotBlank()) {
                                        Text(transfer.note, style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
                                    }
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    Formatters.formatCurrency(transfer.amount),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFFA5B4FC)
                                )
                                Text(
                                    Formatters.formatDate(transfer.date),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF94A3B8)
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(70.dp)) }
        }
    }
}

