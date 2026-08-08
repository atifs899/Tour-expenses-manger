package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Money
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.entities.Account
import com.example.data.entities.Member

@Composable
fun AddContributionDialog(
    members: List<Member>,
    accounts: List<Account>,
    onDismiss: () -> Unit,
    onSubmit: (memberId: Long, accountId: Long, amount: Double, paymentMode: String, note: String) -> Unit
) {
    var selectedMember by remember { mutableStateOf(members.firstOrNull()) }
    var selectedAccount by remember { mutableStateOf(accounts.firstOrNull()) }
    var amountText by remember { mutableStateOf("") }
    var paymentMode by remember { mutableStateOf("UPI/Bank") }
    var noteText by remember { mutableStateOf("") }

    var memberDropdownExpanded by remember { mutableStateOf(false) }
    var accountDropdownExpanded by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                Text("Record Member Fund Payment", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (members.isEmpty()) {
                    Text("Please add tour members first before recording funds.", color = MaterialTheme.colorScheme.error)
                } else if (accounts.isEmpty()) {
                    Text("Please add at least one account (Cash or Bank).", color = MaterialTheme.colorScheme.error)
                } else {
                    // Member Selector
                    Column {
                        Text("Paid By Member", style = MaterialTheme.typography.labelMedium)
                        OutlinedTextField(
                            value = selectedMember?.name ?: "Select Member",
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { memberDropdownExpanded = true }
                                .testTag("select_member_field"),
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                            enabled = false,
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                disabledBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                        DropdownMenu(
                            expanded = memberDropdownExpanded,
                            onDismissRequest = { memberDropdownExpanded = false }
                        ) {
                            members.forEach { m ->
                                DropdownMenuItem(
                                    text = { Text(m.name) },
                                    onClick = {
                                        selectedMember = m
                                        memberDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Account Selector
                    Column {
                        Text("Deposit Into Account (Cash / Bank)", style = MaterialTheme.typography.labelMedium)
                        OutlinedTextField(
                            value = selectedAccount?.let { "${it.accountName} (${it.accountType})" } ?: "Select Account",
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { accountDropdownExpanded = true }
                                .testTag("select_account_field"),
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
                            leadingIcon = {
                                Icon(
                                    if (selectedAccount?.accountType == "CASH") Icons.Default.Money else Icons.Default.AccountBalance,
                                    contentDescription = null
                                )
                            },
                            enabled = false,
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                disabledBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                        DropdownMenu(
                            expanded = accountDropdownExpanded,
                            onDismissRequest = { accountDropdownExpanded = false }
                        ) {
                            accounts.forEach { acc ->
                                DropdownMenuItem(
                                    text = { Text("${acc.accountName} [${acc.accountType}]") },
                                    onClick = {
                                        selectedAccount = acc
                                        paymentMode = if (acc.accountType == "CASH") "Cash" else "UPI/Bank"
                                        accountDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Amount Input
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("Amount Paid (Rs.)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("contribution_amount_input"),
                        singleLine = true
                    )

                    // Payment Mode Radio Buttons
                    Text("Payment Mode", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { paymentMode = "UPI/Bank" }) {
                            RadioButton(selected = (paymentMode == "UPI/Bank"), onClick = { paymentMode = "UPI/Bank" })
                            Text("UPI / Bank")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { paymentMode = "Cash" }) {
                            RadioButton(selected = (paymentMode == "Cash"), onClick = { paymentMode = "Cash" })
                            Text("Cash")
                        }
                    }

                    // Note
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("Note / Transaction Ref (Optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    if (errorText.isNotEmpty()) {
                        Text(errorText, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull()
                    val m = selectedMember
                    val acc = selectedAccount
                    if (m == null || acc == null) {
                        errorText = "Please select a member and an account"
                    } else if (amount == null || amount <= 0) {
                        errorText = "Please enter a valid amount"
                    } else {
                        onSubmit(m.id, acc.id, amount, paymentMode, noteText)
                    }
                },
                enabled = members.isNotEmpty() && accounts.isNotEmpty(),
                modifier = Modifier.testTag("submit_contribution_button")
            ) {
                Text("Record Payment")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun AddExpenseDialog(
    accounts: List<Account>,
    members: List<Member>,
    onDismiss: () -> Unit,
    onSubmit: (accountId: Long, recordedByMemberId: Long?, title: String, amount: Double, category: String, vendor: String, note: String) -> Unit
) {
    val categories = listOf("Food & Dining", "Transport & Fuel", "Lodging & Stay", "Tickets & Entry", "Shopping", "Emergency", "Other")

    var titleText by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(categories.first()) }
    var selectedAccount by remember { mutableStateOf(accounts.firstOrNull()) }
    var selectedMember by remember { mutableStateOf(members.firstOrNull()) }
    var vendorText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }

    var categoryDropdownExpanded by remember { mutableStateOf(false) }
    var accountDropdownExpanded by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Receipt, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                Text("Record Tour Expense", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (accounts.isEmpty()) {
                    Text("Please create a Cash or Bank account first.", color = MaterialTheme.colorScheme.error)
                } else {
                    OutlinedTextField(
                        value = titleText,
                        onValueChange = { titleText = it },
                        label = { Text("Expense Title (e.g. Taxi Fare, Lunch)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("expense_title_input"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("Amount Spent (Rs.)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("expense_amount_input"),
                        singleLine = true
                    )

                    // Category
                    Column {
                        Text("Expense Category", style = MaterialTheme.typography.labelMedium)
                        OutlinedTextField(
                            value = selectedCategory,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { categoryDropdownExpanded = true }
                                .testTag("select_category_field"),
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
                            leadingIcon = { Icon(Icons.Default.Category, contentDescription = null) },
                            enabled = false,
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                disabledBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                        DropdownMenu(
                            expanded = categoryDropdownExpanded,
                            onDismissRequest = { categoryDropdownExpanded = false }
                        ) {
                            categories.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat) },
                                    onClick = {
                                        selectedCategory = cat
                                        categoryDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Paid From Account (Cash vs Bank)
                    Column {
                        Text("Paid From Account (Fund Source)", style = MaterialTheme.typography.labelMedium)
                        OutlinedTextField(
                            value = selectedAccount?.let { "${it.accountName} [${it.accountType}]" } ?: "Select Account",
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { accountDropdownExpanded = true }
                                .testTag("select_expense_account_field"),
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
                            leadingIcon = {
                                Icon(
                                    if (selectedAccount?.accountType == "CASH") Icons.Default.Money else Icons.Default.AccountBalance,
                                    contentDescription = null
                                )
                            },
                            enabled = false,
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                disabledBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                        DropdownMenu(
                            expanded = accountDropdownExpanded,
                            onDismissRequest = { accountDropdownExpanded = false }
                        ) {
                            accounts.forEach { acc ->
                                DropdownMenuItem(
                                    text = { Text("${acc.accountName} (${acc.accountType})") },
                                    onClick = {
                                        selectedAccount = acc
                                        accountDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = vendorText,
                        onValueChange = { vendorText = it },
                        label = { Text("Vendor / Hotel / Merchant Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("Description / Receipt Note") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (errorText.isNotEmpty()) {
                        Text(errorText, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull()
                    val acc = selectedAccount
                    if (titleText.isBlank()) {
                        errorText = "Please enter an expense title"
                    } else if (amount == null || amount <= 0) {
                        errorText = "Please enter a valid amount"
                    } else if (acc == null) {
                        errorText = "Please select an account"
                    } else {
                        onSubmit(acc.id, selectedMember?.id, titleText.trim(), amount, selectedCategory, vendorText.trim(), noteText.trim())
                    }
                },
                enabled = accounts.isNotEmpty(),
                modifier = Modifier.testTag("submit_expense_button")
            ) {
                Text("Save Expense")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun AddTransferDialog(
    accounts: List<Account>,
    onDismiss: () -> Unit,
    onSubmit: (fromAccountId: Long, toAccountId: Long, amount: Double, note: String) -> Unit
) {
    var fromAccount by remember { mutableStateOf(accounts.firstOrNull()) }
    var toAccount by remember { mutableStateOf(accounts.getOrNull(1) ?: accounts.firstOrNull()) }
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }

    var fromDropdownExpanded by remember { mutableStateOf(false) }
    var toDropdownExpanded by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                Text("Transfer Cash / Bank Funds", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (accounts.size < 2) {
                    Text("Need at least 2 accounts (e.g. Cash Wallet & Bank Account) to transfer funds.", color = MaterialTheme.colorScheme.error)
                } else {
                    // From Account
                    Column {
                        Text("From Account (Debit)", style = MaterialTheme.typography.labelMedium)
                        OutlinedTextField(
                            value = fromAccount?.let { "${it.accountName} [${it.accountType}]" } ?: "Select From",
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { fromDropdownExpanded = true },
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
                            enabled = false,
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                disabledBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                        DropdownMenu(expanded = fromDropdownExpanded, onDismissRequest = { fromDropdownExpanded = false }) {
                            accounts.forEach { acc ->
                                DropdownMenuItem(
                                    text = { Text("${acc.accountName} [${acc.accountType}]") },
                                    onClick = {
                                        fromAccount = acc
                                        fromDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // To Account
                    Column {
                        Text("To Account (Credit)", style = MaterialTheme.typography.labelMedium)
                        OutlinedTextField(
                            value = toAccount?.let { "${it.accountName} [${it.accountType}]" } ?: "Select To",
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { toDropdownExpanded = true },
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
                            enabled = false,
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                disabledBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                        DropdownMenu(expanded = toDropdownExpanded, onDismissRequest = { toDropdownExpanded = false }) {
                            accounts.forEach { acc ->
                                DropdownMenuItem(
                                    text = { Text("${acc.accountName} [${acc.accountType}]") },
                                    onClick = {
                                        toAccount = acc
                                        toDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("Transfer Amount (Rs.)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("transfer_amount_input"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("Transfer Note (e.g. ATM Cash Withdrawal)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    if (errorText.isNotEmpty()) {
                        Text(errorText, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull()
                    val from = fromAccount
                    val to = toAccount
                    if (from == null || to == null) {
                        errorText = "Please select source and destination accounts"
                    } else if (from.id == to.id) {
                        errorText = "Source and Destination accounts cannot be the same"
                    } else if (amount == null || amount <= 0) {
                        errorText = "Please enter a valid transfer amount"
                    } else {
                        onSubmit(from.id, to.id, amount, noteText)
                    }
                },
                enabled = accounts.size >= 2,
                modifier = Modifier.testTag("submit_transfer_button")
            ) {
                Text("Execute Transfer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AddMemberDialog(
    onDismiss: () -> Unit,
    onSubmit: (name: String, phone: String, role: String) -> Unit
) {
    var nameText by remember { mutableStateOf("") }
    var phoneText by remember { mutableStateOf("") }
    var roleText by remember { mutableStateOf("Member") }
    var errorText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Tour Member", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = nameText,
                    onValueChange = { nameText = it },
                    label = { Text("Member Name") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("member_name_input"),
                    singleLine = true
                )
                OutlinedTextField(
                    value = phoneText,
                    onValueChange = { phoneText = it },
                    label = { Text("Phone Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = roleText,
                    onValueChange = { roleText = it },
                    label = { Text("Role (e.g. Member, Co-Leader, Accountant)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                if (errorText.isNotEmpty()) {
                    Text(errorText, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nameText.isBlank()) {
                        errorText = "Please enter member name"
                    } else {
                        onSubmit(nameText.trim(), phoneText.trim(), roleText.trim())
                    }
                },
                modifier = Modifier.testTag("submit_member_button")
            ) {
                Text("Add Member")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AddAccountDialog(
    onDismiss: () -> Unit,
    onSubmit: (accountName: String, accountType: String, initialBalance: Double) -> Unit
) {
    var nameText by remember { mutableStateOf("") }
    var accountType by remember { mutableStateOf("BANK") }
    var balanceText by remember { mutableStateOf("0") }
    var errorText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Cash or Bank Account", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = nameText,
                    onValueChange = { nameText = it },
                    label = { Text("Account Label (e.g. HDFC Bank UPI, Cash Pouch)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("account_name_input"),
                    singleLine = true
                )

                Text("Account Type", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { accountType = "BANK" }) {
                        RadioButton(selected = (accountType == "BANK"), onClick = { accountType = "BANK" })
                        Text("Bank / UPI")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { accountType = "CASH" }) {
                        RadioButton(selected = (accountType == "CASH"), onClick = { accountType = "CASH" })
                        Text("Cash Wallet")
                    }
                }

                OutlinedTextField(
                    value = balanceText,
                    onValueChange = { balanceText = it },
                    label = { Text("Starting / Opening Balance (Rs.)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                if (errorText.isNotEmpty()) {
                    Text(errorText, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val bal = balanceText.toDoubleOrNull() ?: 0.0
                    if (nameText.isBlank()) {
                        errorText = "Please enter account name"
                    } else {
                        onSubmit(nameText.trim(), accountType, bal)
                    }
                },
                modifier = Modifier.testTag("submit_account_button")
            ) {
                Text("Create Account")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AddTourDialog(
    onDismiss: () -> Unit,
    onSubmit: (title: String, destination: String, startDate: Long, endDate: Long, budget: Double) -> Unit
) {
    var titleText by remember { mutableStateOf("") }
    var destText by remember { mutableStateOf("") }
    var budgetText by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create New Tour Trip", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = titleText,
                    onValueChange = { titleText = it },
                    label = { Text("Tour Title (e.g. Goa Trip 2026)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tour_title_input"),
                    singleLine = true
                )
                OutlinedTextField(
                    value = destText,
                    onValueChange = { destText = it },
                    label = { Text("Destination") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = budgetText,
                    onValueChange = { budgetText = it },
                    label = { Text("Estimated Tour Budget (Rs.)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                if (errorText.isNotEmpty()) {
                    Text(errorText, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val budget = budgetText.toDoubleOrNull() ?: 0.0
                    val now = System.currentTimeMillis()
                    if (titleText.isBlank()) {
                        errorText = "Please enter tour title"
                    } else {
                        onSubmit(titleText.trim(), destText.trim(), now, now + 86400000L * 5, budget)
                    }
                },
                modifier = Modifier.testTag("submit_tour_button")
            ) {
                Text("Start Tour")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
