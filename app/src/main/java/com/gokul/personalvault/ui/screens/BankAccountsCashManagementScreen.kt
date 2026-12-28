package com.gokul.personalvault.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import java.util.UUID
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private enum class BcPage { OVERVIEW, DETAILS, ADD_BANK, ADD_CASH, ENTRY, HISTORY, TX_DETAILS }
private enum class BcCountry(val label: String, val currency: String) { INDIA("India", "INR"), OMAN("Oman", "OMR") }
private enum class BcStatus { ACTIVE, CLOSED }
private enum class BcType { INCOME, EXPENSE }
private data class BcAccount(
    val id: String = UUID.randomUUID().toString(),
    val country: BcCountry,
    val name: String,
    val number: String = "",
    val branch: String = "",
    val type: String = "Savings",
    val cash: Boolean = false,
    val opening: Double,
    val openingDate: String,
    val balance: Double = opening,
    val status: BcStatus = BcStatus.ACTIVE
)
private data class BcTransaction(
    val id: String = UUID.randomUUID().toString(),
    val accountId: String,
    val type: BcType,
    val amount: Double,
    val category: String,
    val date: String,
    val mode: String,
    val notes: String,
    val before: Double,
    val after: Double
)

@Composable
fun BankAccountsCashManagementScreen(onBack: () -> Unit, vaultId: String, memberUid: String) {
    val accounts = remember { mutableStateListOf<BcAccount>() }
    val transactions = remember { mutableStateListOf<BcTransaction>() }
    var country by remember { mutableStateOf(BcCountry.INDIA) }
    var page by remember { mutableStateOf(BcPage.OVERVIEW) }
    var accountId by remember { mutableStateOf<String?>(null) }
    var transactionId by remember { mutableStateOf<String?>(null) }
    var reveal by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val owner = vaultId == memberUid
    val account = accounts.firstOrNull { it.id == accountId }
    val transaction = transactions.firstOrNull { it.id == transactionId }

    fun format(value: Double, c: BcCountry): String =
        (if (c == BcCountry.INDIA) "₹" else "ر.ع.") + "%,.2f".format(value)

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(start = 0.dp, end = 14.dp, top = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {
                when (page) {
                    BcPage.OVERVIEW -> onBack()
                    BcPage.DETAILS -> page = BcPage.OVERVIEW
                    BcPage.HISTORY -> page = if (accountId == null) BcPage.OVERVIEW else BcPage.DETAILS
                    BcPage.TX_DETAILS -> page = BcPage.HISTORY
                    else -> page = if (accountId == null) BcPage.OVERVIEW else BcPage.DETAILS
                }
            }) { Icon(Icons.Outlined.ArrowBack, "Back") }
            Text(
                when (page) {
                    BcPage.OVERVIEW -> "Bank Accounts & Cash"
                    BcPage.DETAILS -> account?.name ?: "Account Details"
                    BcPage.ADD_BANK -> "Add Bank Account"
                    BcPage.ADD_CASH -> "Add Cash Account"
                    BcPage.ENTRY -> "Add Transaction"
                    BcPage.HISTORY -> "Transaction History"
                    BcPage.TX_DETAILS -> "Transaction Details"
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        when (page) {
            BcPage.OVERVIEW -> {
                Column(Modifier.fillMaxSize().padding(horizontal = 16.dp).padding(top = 8.dp)) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        BcCountry.values().forEach { c ->
                            val selected = country == c
                            Row(
                                Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.42f) else androidx.compose.ui.graphics.Color.Transparent)
                                    .clickable { country = c }
                                    .padding(horizontal = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(if (c == BcCountry.INDIA) "🇮🇳" else "🇴🇲")
                                Spacer(Modifier.width(6.dp))
                                Text(c.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                    val visible = accounts.filter { it.country == country }
                    Card(Modifier.fillMaxWidth().padding(top = 16.dp)) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Total balance · " + country.currency, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(format(visible.sumOf { it.balance }, country), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                            Text(visible.count { !it.cash }.toString() + " Bank · " + visible.count { it.cash } + " Cash Accounts")
                        }
                    }
                    Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Accounts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Box {
                            FilledTonalButton(
                                onClick = { menu = true },
                                enabled = owner,
                                shape = RoundedCornerShape(12.dp)
                            ) { Icon(Icons.Outlined.Add, null); Text("Add") }
                            DropdownMenu(menu, { menu = false }) {
                                DropdownMenuItem(text = { Text("Bank Account") }, onClick = { menu = false; page = BcPage.ADD_BANK })
                                DropdownMenuItem(text = { Text(if (accounts.any { it.country == country && it.cash }) "Cash in Hand (already added)" else "Cash Account") }, enabled = accounts.none { it.country == country && it.cash }, onClick = { menu = false; page = BcPage.ADD_CASH })
                            }
                        }
                    }
                    if (visible.isEmpty()) {
                        Card(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                            Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Outlined.AccountBalance, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
                                Text("No accounts added yet", fontWeight = FontWeight.SemiBold)
                                Text("Add a bank account or Cash in Hand.", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    } else {
                        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(visible, key = { it.id }) { item ->
                                Card(Modifier.fillMaxWidth().clickable { accountId = item.id; country = item.country; page = BcPage.DETAILS }, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(if (item.cash) Icons.Outlined.AccountBalanceWallet else Icons.Outlined.AccountBalance, null, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(Modifier.width(10.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(item.name, fontWeight = FontWeight.SemiBold)
                                            Text(if (item.cash) "Cash" else item.type + " · •••• " + item.number.takeLast(4), style = MaterialTheme.typography.bodySmall)
                                            Text(item.status.name, style = MaterialTheme.typography.labelSmall)
                                        }
                                        Text(format(item.balance, country), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = { accountId = null; page = BcPage.HISTORY },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Outlined.History, null); Spacer(Modifier.width(8.dp)); Text("All Account Transactions")
                    }
                }
            }
            BcPage.ADD_BANK, BcPage.ADD_CASH -> {
                BcAccountForm(
                    country = country,
                    cash = page == BcPage.ADD_CASH,
                    onCountryChange = { country = it },
                    onCancel = { page = BcPage.OVERVIEW }
                ) { newAccount ->
                    accounts.add(newAccount); accountId = newAccount.id; page = BcPage.DETAILS
                }
            }
            BcPage.DETAILS -> {
                if (account == null) Text("Account not found.", Modifier.padding(20.dp))
                else Column(Modifier.fillMaxSize().padding(16.dp)) {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(account.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                AssistChip(onClick = {}, label = { Text(account.status.name) })
                            }
                            Text(format(account.balance, account.country), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                            Text("Current balance")
                            HorizontalDivider()
                            Text("Opening balance: " + format(account.opening, account.country))
                            Text("Opening balance date: " + account.openingDate)
                            if (!account.cash) {
                                Text("Branch: " + account.branch)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(if (reveal) account.number else "Account number: •••• " + account.number.takeLast(4), Modifier.weight(1f))
                                    IconButton(onClick = { reveal = !reveal }) { Icon(if (reveal) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, "Reveal or hide account number") }
                                }
                                Text("Account type: " + account.type)
                            }
                            if (owner) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { val index = accounts.indexOfFirst { it.id == account.id }; if (index >= 0) accounts[index] = account.copy(status = if (account.status == BcStatus.ACTIVE) BcStatus.CLOSED else BcStatus.ACTIVE) },
                                        enabled = account.balance == 0.0 || account.status == BcStatus.CLOSED
                                    ) { Text(if (account.status == BcStatus.ACTIVE) "Close Account" else "Mark Active") }
                                    Button(onClick = { error = ""; page = BcPage.ENTRY }, enabled = account.status == BcStatus.ACTIVE) { Text("Add Transaction") }
                                }
                                if (account.status == BcStatus.ACTIVE && account.balance != 0.0) Text("An account can be closed only when its balance is zero.", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    OutlinedButton(onClick = { page = BcPage.HISTORY }, modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) { Text("View Account Transactions") }
                }
            }
            BcPage.ENTRY -> {
                BcTransactionForm(country, onCountryChange = { country = it; accountId = null }, eligible = accounts.filter { it.country == country && it.status == BcStatus.ACTIVE }, initialId = accountId, error = error,
                    onCancel = { page = if (accountId == null) BcPage.OVERVIEW else BcPage.DETAILS },
                    onSave = { tx ->
                        val selected = accounts.firstOrNull { it.id == tx.accountId }
                        if (selected == null || selected.status != BcStatus.ACTIVE) error = "Select an active account in the selected country."
                        else if (tx.type == BcType.EXPENSE && tx.amount > selected.balance) error = "Insufficient balance. Negative balances are not allowed."
                        else {
                            val before = selected.balance
                            val after = if (tx.type == BcType.INCOME) before + tx.amount else before - tx.amount
                            val accountIndex = accounts.indexOfFirst { it.id == selected.id }
                            if (accountIndex >= 0) accounts[accountIndex] = selected.copy(balance = after)
                            transactions.add(tx.copy(before = before, after = after))
                            transactionId = tx.id; accountId = selected.id; page = BcPage.TX_DETAILS; error = ""
                        }
                    })
            }
            BcPage.HISTORY -> {
                val history = transactions.filter { tx ->
                    val linked = accounts.firstOrNull { it.id == tx.accountId }
                    linked != null && linked.country == country && (accountId == null || tx.accountId == accountId)
                }.sortedByDescending { it.date }
                Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                    Text(if (accountId == null) "All Accounts · " + country.label else account?.name ?: "Account", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (history.isEmpty()) Text("No transactions found.", Modifier.padding(top = 20.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyColumn(contentPadding = PaddingValues(vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(history, key = { it.id }) { tx ->
                            Card(Modifier.fillMaxWidth().clickable { transactionId = tx.id; page = BcPage.TX_DETAILS }) {
                                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(tx.category, fontWeight = FontWeight.SemiBold)
                                        Text(tx.date + " · " + tx.mode + " · " + tx.type.name, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Text((if (tx.type == BcType.INCOME) "+" else "−") + format(tx.amount, country), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
            BcPage.TX_DETAILS -> {
                if (transaction == null) Text("Transaction not found.", Modifier.padding(20.dp))
                else {
                    val linked = accounts.firstOrNull { it.id == transaction.accountId }
                    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(transaction.category, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text((if (transaction.type == BcType.INCOME) "+" else "−") + format(transaction.amount, linked?.country ?: country), style = MaterialTheme.typography.headlineMedium)
                                Text("Date: " + transaction.date)
                                Text("Account: " + (linked?.name ?: "Unavailable"))
                                Text("Payment mode: " + transaction.mode)
                                Text("Balance before: " + format(transaction.before, linked?.country ?: country))
                                Text("Balance after: " + format(transaction.after, linked?.country ?: country))
                                if (transaction.notes.isNotBlank()) Text("Notes: " + transaction.notes)
                            }
                        }
                        Text(
                            if (linked?.status == BcStatus.CLOSED) "Historical view only. Closed-account transactions cannot be edited or deleted."
                            else "Persistent edit/delete actions will be connected with the secured transaction repository.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BcAccountForm(country: BcCountry, cash: Boolean, onCountryChange: (BcCountry) -> Unit, onCancel: () -> Unit, onSave: (BcAccount) -> Unit) {
    var bank by remember { mutableStateOf("") }
    var number by remember { mutableStateOf("") }
    var branch by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Savings") }
    var opening by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var typeMenu by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val fieldShape = RoundedCornerShape(16.dp)
    val utc = TimeZone.getTimeZone("UTC")
    val todayUtcMillis = remember {
        Calendar.getInstance(utc).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val datePickerState = rememberDatePickerState(
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis <= todayUtcMillis
            override fun isSelectableYear(year: Int): Boolean =
                year <= Calendar.getInstance().get(Calendar.YEAR)
        }
    )

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        LazyColumn(
            Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            item {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    BcCountry.values().forEach { selectedCountry ->
                        val selected = country == selectedCountry
                        Row(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(13.dp))
                                .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.38f) else Color.Transparent)
                                .clickable { onCountryChange(selectedCountry) },
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(if (selectedCountry == BcCountry.INDIA) "🇮🇳" else "🇴🇲")
                            Spacer(Modifier.width(6.dp))
                            Text(selectedCountry.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
            if (cash) {
                item {
                    OutlinedTextField(
                        value = "Cash in Hand",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Cash Account") },
                        shape = fieldShape,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                    )
                }
            } else {
                item {
                    OutlinedTextField(
                        value = bank,
                        onValueChange = { bank = it },
                        label = { Text("Bank Name *") },
                        singleLine = true,
                        shape = fieldShape,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                    )
                }
                item {
                    OutlinedTextField(
                        value = number,
                        onValueChange = { number = it },
                        label = { Text("Account Number *") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        shape = fieldShape,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                    )
                }
                item {
                    OutlinedTextField(
                        value = branch,
                        onValueChange = { branch = it },
                        label = { Text("Branch *") },
                        singleLine = true,
                        shape = fieldShape,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                    )
                }
                item {
                    Box(Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = type,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Account Type") },
                            trailingIcon = { Icon(Icons.Outlined.ArrowDropDown, contentDescription = "Select account type") },
                            shape = fieldShape,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                        )
                        Box(Modifier.matchParentSize().clickable { typeMenu = true })
                        DropdownMenu(expanded = typeMenu, onDismissRequest = { typeMenu = false }) {
                            listOf("Savings", "Current", "Salary").forEach { choice ->
                                DropdownMenuItem(
                                    text = { Text(choice) },
                                    onClick = { type = choice; typeMenu = false }
                                )
                            }
                        }
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = opening,
                    onValueChange = { opening = it },
                    label = { Text("Opening Balance *") },
                    singleLine = true,
                    shape = fieldShape,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                )
            }
            item {
                Box(Modifier.fillMaxWidth().clickable { showDatePicker = true }) {
                    OutlinedTextField(
                        value = date,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Opening Balance Date *") },
                        trailingIcon = { Icon(Icons.Outlined.CalendarMonth, contentDescription = "Choose opening balance date") },
                        singleLine = true,
                        shape = fieldShape,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                    )
                    Box(Modifier.matchParentSize().clickable { showDatePicker = true })
                }
            }
            if (error.isNotBlank()) item {
                Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onCancel,
                modifier = Modifier.weight(1f).height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFD8B5E9),
                    contentColor = Color(0xFF2A1935),
                    disabledContainerColor = Color(0xFF4B3A53),
                    disabledContentColor = Color(0xFFBDAFC4)
                )
            ) {
                Text("Cancel", fontWeight = FontWeight.Medium)
            }
            Button(
                onClick = {
                    val amount = opening.toDoubleOrNull()
                    error = when {
                        !cash && bank.isBlank() -> "Enter the bank name."
                        !cash && number.isBlank() -> "Enter the account number."
                        !cash && branch.isBlank() -> "Enter the branch."
                        amount == null || amount < 0 -> "Enter a valid non-negative opening balance."
                        date.isBlank() -> "Select the opening balance date."
                        else -> ""
                    }
                    if (error.isBlank()) {
                        onSave(
                            BcAccount(
                                country = country,
                                name = if (cash) "Cash in Hand" else bank.trim(),
                                number = number.trim(),
                                branch = branch.trim(),
                                type = type,
                                cash = cash,
                                opening = amount!!,
                                openingDate = date
                            )
                        )
                    }
                },
                modifier = Modifier.weight(1f).height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF8D2BD0),
                    contentColor = Color.White,
                    disabledContainerColor = Color(0xFF4C285D),
                    disabledContentColor = Color(0xFFC7B3D1)
                )
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { selectedMillis ->
                            date = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
                                timeZone = utc
                            }.format(Date(selectedMillis))
                        }
                        showDatePicker = false
                    },
                    enabled = datePickerState.selectedDateMillis != null
                ) { Text("Select") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(
                state = datePickerState,
                showModeToggle = false,
                title = { Text("Opening Balance Date") }
            )
        }
    }
}

@Composable
private fun BcTransactionForm(country: BcCountry, onCountryChange: (BcCountry) -> Unit, eligible: List<BcAccount>, initialId: String?, error: String, onCancel: () -> Unit, onSave: (BcTransaction) -> Unit) {
    var type by remember { mutableStateOf(BcType.INCOME) }
    var amountText by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf("Bank Transfer") }
    var notes by remember { mutableStateOf("") }
    var accountId by remember { mutableStateOf(initialId ?: eligible.firstOrNull()?.id.orEmpty()) }
    var accountMenu by remember { mutableStateOf(false) }
    var categoryMenu by remember { mutableStateOf(false) }
    var modeMenu by remember { mutableStateOf(false) }
    val account = eligible.firstOrNull { it.id == accountId }
    val amount = amountText.toDoubleOrNull() ?: 0.0
    val after = if (type == BcType.INCOME) (account?.balance ?: 0.0) + amount else (account?.balance ?: 0.0) - amount
    val categories = if (type == BcType.INCOME) listOf("Salary", "Business", "Interest", "Refund", "Other") else listOf("Food & Dining", "Shopping", "Bills & Utilities", "Transport", "Healthcare", "Education", "Entertainment", "Other")
    val modes = listOf("GPay", "PhonePe", "Paytm", "CRED", "Tata Neu", "ATM", "Cheque", "Cash", "Bank Transfer", "Other")
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BcType.values().forEach { item -> FilterChip(type == item, { type = item; category = "" }, label = { Text(item.name) }, modifier = Modifier.weight(1f)) }
        }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 8.dp)) {
            item { Text("Country: " + country.label + " · " + country.currency) }
            item { OutlinedTextField(amountText, { amountText = it }, label = { Text("Amount *") }, modifier = Modifier.fillMaxWidth()) }
            item {
                Box {
                    OutlinedButton(onClick = { categoryMenu = true }, modifier = Modifier.fillMaxWidth()) { Text(if (category.isBlank()) "Select Category *" else category) }
                    DropdownMenu(categoryMenu, { categoryMenu = false }) { categories.forEach { choice -> DropdownMenuItem(text = { Text(choice) }, onClick = { category = choice; categoryMenu = false }) } }
                }
            }
            item { OutlinedTextField(date, { date = it }, label = { Text("Transaction Date *") }, modifier = Modifier.fillMaxWidth()) }
            item {
                Box {
                    OutlinedButton(onClick = { modeMenu = true }, modifier = Modifier.fillMaxWidth()) { Text("Payment Mode: " + mode) }
                    DropdownMenu(modeMenu, { modeMenu = false }) { modes.forEach { choice -> DropdownMenuItem(text = { Text(choice) }, onClick = { mode = choice; modeMenu = false }) } }
                }
            }
            item {
                Box {
                    OutlinedButton(onClick = { accountMenu = true }, enabled = eligible.isNotEmpty(), modifier = Modifier.fillMaxWidth()) { Text(account?.let { if (it.cash) it.name else it.name + " •••• " + it.number.takeLast(4) } ?: "Select Payment Account *") }
                    DropdownMenu(accountMenu, { accountMenu = false }) {
                        eligible.forEach { item ->
                            DropdownMenuItem(text = { Text((if (item.cash) item.name else item.name + " •••• " + item.number.takeLast(4)) + "  ·  " + (if (item.cash) "Cash" else item.type)) }, onClick = { accountId = item.id; accountMenu = false })
                        }
                    }
                }
            }
            item {
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Account Balance", fontWeight = FontWeight.SemiBold)
                        Text((if (account?.country == BcCountry.OMAN) "ر.ع." else "₹") + "%,.2f".format(account?.balance ?: 0.0), fontWeight = FontWeight.Bold)
                    }
                }
            }
            if (type == BcType.EXPENSE) item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Balance After Transaction", fontWeight = FontWeight.SemiBold)
                        Text((if (account?.country == BcCountry.OMAN) "ر.ع." else "₹") + "%,.2f".format(after), style = MaterialTheme.typography.titleLarge, color = if (after < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                        Text(if (after < 0) "Insufficient balance. Saving is blocked." else "Sufficient balance available.")
                    }
                }
            }
            item { OutlinedTextField(notes, { if (it.length <= 200) notes = it }, label = { Text("Notes (optional)") }, modifier = Modifier.fillMaxWidth(), minLines = 2) }
            if (eligible.isEmpty()) item { Text("No Active accounts are available in this country.", color = MaterialTheme.colorScheme.error) }
            if (error.isNotBlank()) item { Text(error, color = MaterialTheme.colorScheme.error) }
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) { Text("Cancel") }
            Button(onClick = {
                if (account != null && amount > 0 && category.isNotBlank() && date.isNotBlank() && (type == BcType.INCOME || after >= 0)) {
                    onSave(BcTransaction(accountId = account.id, type = type, amount = amount, category = category, date = date, mode = mode, notes = notes, before = account.balance, after = after))
                }
            }, enabled = account != null && amount > 0 && category.isNotBlank() && date.isNotBlank() && (type == BcType.INCOME || after >= 0)) { Text("Save Transaction") }
        }
    }
}
