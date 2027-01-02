package com.gokul.personalvault.ui.screens

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import com.caverock.androidsvg.SVG
import android.graphics.RectF

import android.os.Vibrator

import android.os.VibrationEffect

import android.os.Build

import android.content.Context

import androidx.compose.foundation.BorderStroke
import kotlinx.coroutines.launch
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.Canvas
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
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
import androidx.compose.ui.graphics.asImageBitmap
import java.util.UUID
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
private fun BcBankLogo(bank: String, country: BcCountry, modifier: Modifier = Modifier) {
    val fileName = when (bank) {
        "Axis Bank" -> "axis_bank.svg"
        "Bank of Baroda" -> "bank_of_baroda.svg"
        "Bank of India" -> "bank_of_india.png"
        "Canara Bank" -> "canara_bank.png"
        "City Union Bank" -> "city_union_bank.png"
        "DBS Bank" -> "dbs_bank.svg"
        "Federal Bank" -> "federal_bank.svg"
        "HDFC Bank" -> "hdfc_bank.svg"
        "ICICI Bank" -> "icici_bank.svg"
        "IDFC FIRST Bank" -> "idfc_first_bank.png"
        "Indian Bank" -> "indian_bank.svg"
        "Indian Overseas Bank" -> "indian_overseas_bank.svg"
        "IndusInd Bank Ltd", "IndusInd Bank" -> "indusind_bank.png"
        "Karur Vysya Bank" -> "karur_vysya_bank.svg"
        "Punjab National Bank" -> "punjab_national_bank.png"
        "South Indian Bank" -> "south_indian_bank.svg"
        "State Bank of India" -> "state_bank_of_india.svg"
        "Union Bank of India" -> "union_bank_of_india.png"
        "YES Bank", "Yes Bank" -> "yes_bank.svg"
        "Ahli Bank" -> "ahli_bank.svg"
        "Bank Dhofar" -> "bank_dhofar.svg"
        "Bank Muscat" -> "bank_muscat.svg"
        "National Bank of Oman" -> "national_bank_of_oman.svg"
        "Sohar International" -> "sohar_international.svg"
        else -> null
    }
    val assetFolder = if (country == BcCountry.OMAN) "oman_bank_logos" else "india_bank_logos"
    val context = LocalContext.current
    val isPng = fileName?.endsWith(".png", ignoreCase = true) == true
    val bitmap = remember(context, assetFolder, fileName) {
        if (isPng && fileName != null) runCatching {
            context.assets.open("$assetFolder/small/$fileName").use { android.graphics.BitmapFactory.decodeStream(it).asImageBitmap() }
        }.getOrNull() else null
    }
    val svg = remember(context, assetFolder, fileName) {
        if (!isPng && fileName != null) runCatching {
            SVG.getFromAsset(context.assets, "$assetFolder/small/$fileName").apply {
                setDocumentWidth("100%")
                setDocumentHeight("100%")
            }
        }.getOrNull() else null
    }
    Box(modifier.clip(RoundedCornerShape(6.dp)).background(Color.White).padding(4.dp), contentAlignment = Alignment.Center) {
        when {
            bitmap != null -> androidx.compose.foundation.Image(bitmap = bitmap, contentDescription = "$bank logo", contentScale = androidx.compose.ui.layout.ContentScale.Fit, modifier = Modifier.fillMaxSize())
            svg != null -> Canvas(Modifier.fillMaxSize()) {
                drawIntoCanvas { canvas -> svg.renderToCanvas(canvas.nativeCanvas, RectF(0f, 0f, size.width, size.height)) }
            }
            else -> Text(bank, color = Color(0xFF32223D), fontWeight = FontWeight.SemiBold)
        }
    }
}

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
    var showAddOptions by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val owner = vaultId == memberUid
    val account = accounts.firstOrNull { it.id == accountId }
    val transaction = transactions.firstOrNull { it.id == transactionId }

    fun format(value: Double, c: BcCountry): String =
        (if (c == BcCountry.INDIA) "₹" else "ر.ع.") + "%,.2f".format(value)

    Column(
        Modifier.fillMaxSize().pointerInput(showAddOptions) {
            if (showAddOptions) detectTapGestures { showAddOptions = false }
        }
    ) {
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
                Column(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp).padding(top = 8.dp)) {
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
                    Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Accounts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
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

                    // Documents Manager-style expandable add actions, anchored at the lower-right.
                    Box(
                        Modifier.fillMaxWidth().weight(1f),
                        contentAlignment = Alignment.BottomEnd
                    ) {
                        if (showAddOptions) {
                            Column(
                                modifier = Modifier.padding(end = 4.dp, bottom = 64.dp),
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                @Composable
                                fun AccountAddAction(
                                    label: String,
                                    tint: Color,
                                    icon: androidx.compose.ui.graphics.vector.ImageVector,
                                    enabled: Boolean = true,
                                    onClick: () -> Unit
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(26.dp))
                                            .clickable(enabled = enabled, onClick = onClick),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = Color(0xFF30243D),
                                            border = BorderStroke(1.dp, Color(0xFFD3A0FF))
                                        ) {
                                            Text(
                                                label,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                                color = Color(0xFFF7F0FF),
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                        }
                                        Surface(
                                            modifier = Modifier.size(52.dp),
                                            shape = androidx.compose.foundation.shape.CircleShape,
                                            color = tint,
                                            shadowElevation = 5.dp
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(26.dp))
                                            }
                                        }
                                    }
                                }

                                AccountAddAction(
                                    "Bank Account",
                                    Color(0xFF9B45D5),
                                    Icons.Outlined.AccountBalance
                                ) {
                                    showAddOptions = false
                                    page = BcPage.ADD_BANK
                                }
                                AccountAddAction(
                                    if (accounts.any { it.country == country && it.cash }) "Cash Account Added" else "Cash Account",
                                    Color(0xFF3478D4),
                                    Icons.Outlined.AccountBalanceWallet,
                                    enabled = accounts.none { it.country == country && it.cash }
                                ) {
                                    showAddOptions = false
                                    page = BcPage.ADD_CASH
                                }
                            }
                            FloatingActionButton(
                                onClick = { showAddOptions = false },
                                modifier = Modifier.padding(end = 4.dp, bottom = 4.dp).size(60.dp),
                                containerColor = Color(0xFFB66BE0),
                                contentColor = Color(0xFF24142F),
                                shape = androidx.compose.foundation.shape.CircleShape
                            ) {
                                Icon(Icons.Outlined.Close, contentDescription = "Close add actions")
                            }
                        } else {
                            FloatingActionButton(
                                onClick = { showAddOptions = true },
                                modifier = Modifier.padding(end = 4.dp, bottom = 4.dp).size(60.dp),
                                containerColor = Color(0xFFB66BE0),
                                contentColor = Color(0xFF24142F),
                                shape = androidx.compose.foundation.shape.CircleShape
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = "Add account")
                            }
                        }
                    }
                }
            }
            BcPage.ADD_BANK, BcPage.ADD_CASH -> {
                BcAccountForm(
                    country = country,
                    cash = page == BcPage.ADD_CASH,
                    onCountryChange = {
                        if (country != it) {
                            country = it
                            bank = ""
                            bankError = ""
                        }
                    },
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
                            if (!account.cash) {
                                BcBankLogo(account.name, Modifier.size(width = 148.dp, height = 58.dp))
                            }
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
    var bankError by remember { mutableStateOf("") }
    var numberError by remember { mutableStateOf("") }
    var branchError by remember { mutableStateOf("") }
    var openingError by remember { mutableStateOf("") }
    var dateError by remember { mutableStateOf("") }
    var typeMenu by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val fieldShape = RoundedCornerShape(16.dp)
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val bankShake = remember { Animatable(0f) }
    val numberShake = remember { Animatable(0f) }
    val branchShake = remember { Animatable(0f) }
    val openingShake = remember { Animatable(0f) }
    val dateShake = remember { Animatable(0f) }
    val decimalPlaces = if (country == BcCountry.OMAN) 3 else 2
    val utc = TimeZone.getTimeZone("UTC")
    val todayUtcMillis = remember {
        Calendar.getInstance(utc).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    var selectedDateMillis by remember { mutableStateOf<Long?>(todayUtcMillis) }
    var displayedMonth by remember {
        mutableStateOf(Calendar.getInstance(utc).apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        })
    }

    suspend fun shake(field: Animatable<Float, AnimationVector1D>) {
        repeat(2) {
            field.animateTo(8f, tween(35))
            field.animateTo(-8f, tween(35))
        }
        field.animateTo(0f, tween(35))
    }

    fun validateAndSave() {
        bankError = if (!cash && bank.isBlank()) "Bank name is required." else ""
        numberError = if (!cash && number.isBlank()) "Account number is required." else ""
        branchError = if (!cash && branch.isBlank()) "Branch is required." else ""
        val amountRegex = Regex("^\\d{1,9}(\\.\\d{1,$decimalPlaces})?$")
        openingError = when {
            opening.isBlank() -> "Opening balance is required."
            !amountRegex.matches(opening) -> "Enter up to 9 digits and $decimalPlaces decimal places."
            opening.toDoubleOrNull() == null -> "Enter a valid opening balance."
            else -> ""
        }
        dateError = if (date.isBlank()) "Opening balance date is required." else ""

        if (bankError.isNotEmpty() || numberError.isNotEmpty() || branchError.isNotEmpty() ||
            openingError.isNotEmpty() || dateError.isNotEmpty()
        ) {
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(90L, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(90L)
                }
            }
            if (bankError.isNotEmpty()) scope.launch { shake(bankShake) }
            if (numberError.isNotEmpty()) scope.launch { shake(numberShake) }
            if (branchError.isNotEmpty()) scope.launch { shake(branchShake) }
            if (openingError.isNotEmpty()) scope.launch { shake(openingShake) }
            if (dateError.isNotEmpty()) scope.launch { shake(dateShake) }
            return
        }

        val amount = opening.toDouble()
        onSave(
            BcAccount(
                country = country,
                name = if (cash) "Cash in Hand" else bank.trim(),
                number = number.trim(),
                branch = branch.trim(),
                type = type,
                cash = cash,
                opening = amount,
                openingDate = date
            )
        )
    }

    val openingAmountValid = Regex("^\\d{1,9}(\\.\\d{1,$decimalPlaces})?$").matches(opening) &&
        opening.toDoubleOrNull() != null
    val canSave = openingAmountValid && date.isNotBlank() &&
        (cash || (bank.isNotBlank() && number.isNotBlank() && branch.isNotBlank()))

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            
                val selectorShape = fieldShape
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .height(52.dp)
                        .clip(selectorShape)
                        .background(Color(0xFF17121F))
                        .border(1.dp, Color(0xFF70409A), selectorShape)
                        .padding(4.dp)
                ) {
                    BoxWithConstraints(Modifier.fillMaxSize()) {
                        val itemWidth = maxWidth / 2
                        val selectorIndicatorOffset by animateDpAsState(
                            targetValue = if (country == BcCountry.OMAN) itemWidth else 0.dp,
                            animationSpec = tween(durationMillis = 320),
                            label = "countrySelectorSlide"
                        )
                        Box(
                            Modifier
                                .offset(x = selectorIndicatorOffset)
                                .width(itemWidth)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF625077))
                        )
                        Row(Modifier.fillMaxSize()) {
                            BcCountry.values().forEach { selectedCountry ->
                                val selected = country == selectedCountry
                                Row(
                                    Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(
                                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                            indication = null
                                        ) { onCountryChange(selectedCountry) },
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        if (selectedCountry == BcCountry.INDIA) "🇮🇳" else "🇴🇲",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Spacer(Modifier.width(7.dp))
                                    Text(
                                        selectedCountry.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color(0xFFF4EDF8),
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            
            if (cash) {
                
                    OutlinedTextField(
                        value = "Cash in Hand",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Cash Account") },
                        shape = fieldShape,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                    )
                
            } else {
                
                    Column(Modifier.offset(x = bankShake.value.dp)) {
                        val bankOptions = if (country == BcCountry.INDIA) listOf(
                            "Axis Bank", "Bank of Baroda", "Bank of India", "Canara Bank",
                            "City Union Bank", "DBS Bank", "Federal Bank", "HDFC Bank",
                            "ICICI Bank", "IDFC FIRST Bank", "Indian Bank", "Indian Overseas Bank",
                            "IndusInd Bank Ltd", "Karur Vysya Bank", "Punjab National Bank",
                            "South Indian Bank", "State Bank of India", "Union Bank of India", "YES Bank"
                        ) else listOf(
                            "Ahli Bank", "Bank Dhofar", "Bank Muscat",
                            "National Bank of Oman", "Sohar International"
                        )
                        var bankMenu by remember(country) { mutableStateOf(false) }
                        BoxWithConstraints(Modifier.fillMaxWidth()) {
                            val bankShape = if (bankMenu) RoundedCornerShape(
                                topStart = 16.dp, topEnd = 16.dp, bottomStart = 0.dp, bottomEnd = 0.dp
                            ) else fieldShape
                            OutlinedTextField(
                                value = bank,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Bank Name *") },
                                singleLine = true,
                                isError = bankError.isNotEmpty(),
                                leadingIcon = if (bank.isNotBlank()) {
                                    { BcBankLogo(bank, country, Modifier.padding(start = 8.dp).size(width = 44.dp, height = 28.dp)) }
                                } else null,
                                trailingIcon = {
                                    Icon(
                                        Icons.Outlined.ArrowDropDown,
                                        contentDescription = "Select bank",
                                        modifier = Modifier.rotate(if (bankMenu) 180f else 0f)
                                    )
                                },
                                shape = bankShape,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                            )
                            Box(
                                Modifier.matchParentSize().clip(bankShape).clickable(
                                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                    indication = null
                                ) { bankMenu = !bankMenu }
                            )
                            DropdownMenu(
                                expanded = bankMenu,
                                onDismissRequest = { bankMenu = false },
                                modifier = Modifier.width(maxWidth).heightIn(max = 260.dp)
                                    .border(1.dp, Color(0xFF76509A), RoundedCornerShape(10.dp)),
                                shape = RoundedCornerShape(10.dp),
                                containerColor = Color(0xFF211829),
                                tonalElevation = 0.dp,
                                shadowElevation = 8.dp
                            ) {
                                bankOptions.forEach { option ->
                                    val selected = option == bank
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                                    .background(if (selected) Color(0xFF7040A0) else Color.Transparent)
                                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                BcBankLogo(option, country, Modifier.size(36.dp))
                                                Spacer(Modifier.width(12.dp))
                                                Text(
                                                    option,
                                                    modifier = Modifier.weight(1f),
                                                    color = if (selected) Color.White else Color(0xFFE7DDEC),
                                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                                )
                                                if (selected) Text("✓", color = Color.White, fontWeight = FontWeight.Bold)
                                            }
                                        },
                                        onClick = {
                                            bank = option
                                            bankError = ""
                                            bankMenu = false
                                            focusManager.moveFocus(FocusDirection.Down)
                                        },
                                        contentPadding = PaddingValues(horizontal = 7.dp, vertical = 2.dp),
                                        modifier = Modifier.heightIn(min = 52.dp)
                                    )
                                }
                            }
                        }
                        if (bankError.isNotEmpty()) Text(bankError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 12.dp, top = 4.dp))
                    }
                
                
                    Column(Modifier.offset(x = numberShake.value.dp)) {
                        OutlinedTextField(
                            value = number,
                            onValueChange = {
                                number = it.filter(Char::isDigit).take(25)
                                if (number.isNotBlank()) numberError = ""
                            },
                            label = { Text("Account Number *") },
                            singleLine = true,
                            isError = numberError.isNotEmpty(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                            supportingText = { Text("${number.length}/25") },
                            shape = fieldShape,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                        )
                        if (numberError.isNotEmpty()) Text(numberError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 12.dp, top = 4.dp))
                    }
                
                
                    Column(Modifier.offset(x = branchShake.value.dp)) {
                        OutlinedTextField(
                            value = branch,
                            onValueChange = {
                                branch = it.take(25)
                                if (branch.isNotBlank()) branchError = ""
                            },
                            label = { Text("Branch *") },
                            singleLine = true,
                            isError = branchError.isNotEmpty(),
                            supportingText = { Text("${branch.length}/25") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                            shape = fieldShape,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                        )
                        if (branchError.isNotEmpty()) Text(branchError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 12.dp, top = 4.dp))
                    }
                
                
                    Column(Modifier.fillMaxWidth()) {
                        Box(Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = type,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Account Type *") },
                                supportingText = if (typeMenu) null else {
                                    { Text(" ", modifier = Modifier.alpha(0f)) }
                                },
                                trailingIcon = {
                                    Icon(
                                        Icons.Outlined.ArrowDropDown,
                                        contentDescription = "Select account type",
                                        modifier = Modifier.rotate(if (typeMenu) 180f else 0f)
                                    )
                                },
                                shape = if (typeMenu) RoundedCornerShape(
                                    topStart = 18.dp,
                                    topEnd = 18.dp,
                                    bottomStart = 0.dp,
                                    bottomEnd = 0.dp
                                ) else fieldShape,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Box(
                                Modifier.matchParentSize()
                                    .clip(
                                        if (typeMenu) RoundedCornerShape(
                                            topStart = 18.dp,
                                            topEnd = 18.dp,
                                            bottomStart = 0.dp,
                                            bottomEnd = 0.dp
                                        ) else fieldShape
                                    )
                                    .clickable(
                                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                        indication = null
                                    ) { typeMenu = !typeMenu }
                            )
                        }
                        if (typeMenu) {
                            val menuShape = RoundedCornerShape(
                                topStart = 0.dp,
                                topEnd = 0.dp,
                                bottomStart = 18.dp,
                                bottomEnd = 18.dp
                            )
                            Box(
                                Modifier.fillMaxWidth()
                                    .clip(menuShape)
                                    .background(Color(0xFF211829))
                                    .border(1.dp, Color(0xFF76509A), menuShape)
                            ) {
                                Column(
                                    Modifier.fillMaxWidth().padding(horizontal = 7.dp, vertical = 5.dp)
                                ) {
                                    listOf("Savings", "Current", "Salary").forEach { choice ->
                                        val selected = type == choice
                                        Row(
                                            Modifier.fillMaxWidth()
                                                .padding(vertical = 2.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(if (selected) Color(0xFF7040A0) else Color.Transparent)
                                                .clickable {
                                                    type = choice
                                                    typeMenu = false
                                                }
                                                .padding(horizontal = 18.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                choice,
                                                modifier = Modifier.weight(1f),
                                                color = if (selected) Color.White else Color(0xFFE7DDEC),
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                            )
                                            if (selected) {
                                                Text(
                                                    "✓",
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    style = MaterialTheme.typography.titleMedium
                                                )
                                            }
                                        }
                                    }
                                }
                                Box(
                                    Modifier.align(Alignment.TopCenter).fillMaxWidth()
                                        .height(1.dp).background(Color(0xFF211829))
                                )
                            }
                        }
                    }
                
            }
            
                Column(Modifier.offset(x = openingShake.value.dp)) {
                    OutlinedTextField(
                        value = opening,
                        onValueChange = { input ->
                            val filtered = input.filter { it.isDigit() || it == '.' }
                            val hasSingleDot = filtered.count { it == '.' } <= 1
                            val parts = filtered.split('.')
                            val valid = hasSingleDot && parts[0].length <= 9 &&
                                (parts.size == 1 || parts[1].length <= decimalPlaces)
                            if (valid) opening = filtered
                            if (opening.isNotBlank()) openingError = ""
                        },
                        label = { Text("Opening Balance *") },
                        singleLine = true,
                        isError = openingError.isNotEmpty(),
                        supportingText = { Text("${opening.length}/${9 + decimalPlaces + 1}") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = {
                            focusManager.clearFocus()
                        }),
                        shape = fieldShape,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                    )
                    if (openingError.isNotEmpty()) Text(openingError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 12.dp, top = 4.dp))
                }
            
            
                Column(Modifier.offset(x = dateShake.value.dp)) {
                    Box(Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = date,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Opening Balance Date *") },
                            trailingIcon = { Icon(Icons.Outlined.CalendarMonth, contentDescription = "Choose opening balance date") },
                            singleLine = true,
                            isError = dateError.isNotEmpty(),
                            shape = fieldShape,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                        )
                        Box(
                            Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(56.dp)
                                .clip(fieldShape)
                                .clickable(
                                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                    indication = ripple(bounded = true)
                                ) {
                                    selectedDateMillis = todayUtcMillis
                                    showDatePicker = true
                                }
                        )
                    }
                    if (dateError.isNotEmpty()) Text(dateError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 12.dp, top = 4.dp))
                }
            
        }

        Row(
            Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 8.dp),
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
            ) { Text("Cancel", fontWeight = FontWeight.Medium) }
            Button(
                onClick = {
                    focusManager.clearFocus()
                    validateAndSave()
                },
                enabled = canSave,
                modifier = Modifier.weight(1f).height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF70409A),
                    contentColor = Color.White,
                    disabledContainerColor = Color(0xFF4C285D),
                    disabledContentColor = Color(0xFFC7B3D1)
                )
            ) { Text("Save", fontWeight = FontWeight.Bold) }
        }
    }

    if (showDatePicker) {
        Dialog(
            onDismissRequest = { showDatePicker = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).widthIn(max = 440.dp).heightIn(max = 560.dp),
                shape = RoundedCornerShape(26.dp),
                color = Color(0xFF1B1423),
                border = BorderStroke(1.dp, Color(0xFF76509A)),
                tonalElevation = 8.dp
            ) {
                Column {
                    Box(
                        Modifier.fillMaxWidth().height(64.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF332044), Color(0xFF70409A), Color(0xFF38204F))
                                )
                            )
                    ) {
                        Canvas(Modifier.fillMaxSize()) {
                            val wave = Path().apply {
                                moveTo(0f, size.height * 0.68f)
                                cubicTo(size.width * 0.25f, size.height * 0.95f, size.width * 0.48f, size.height * 0.52f, size.width * 0.68f, size.height * 0.70f)
                                cubicTo(size.width * 0.84f, size.height * 0.86f, size.width * 0.93f, size.height * 0.40f, size.width, size.height * 0.34f)
                                lineTo(size.width, size.height)
                                lineTo(0f, size.height)
                                close()
                            }
                            drawPath(wave, Color(0xFF24172F).copy(alpha = 0.55f))
                        }
                        Row(
                            Modifier.fillMaxSize().padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                Icons.Outlined.CalendarMonth,
                                contentDescription = null,
                                tint = Color(0xFFE8C8FF),
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                "Select Date",
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    val currentMonth = Calendar.getInstance(utc).apply { set(Calendar.DAY_OF_MONTH, 1) }
                    val canMoveForward = displayedMonth.get(Calendar.YEAR) < currentMonth.get(Calendar.YEAR) ||
                        (displayedMonth.get(Calendar.YEAR) == currentMonth.get(Calendar.YEAR) &&
                            displayedMonth.get(Calendar.MONTH) < currentMonth.get(Calendar.MONTH))
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF2C2037))
                            .border(1.dp, Color(0xFF684982), RoundedCornerShape(18.dp))
                            .padding(horizontal = 8.dp, vertical = 1.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(
                            onClick = {
                                displayedMonth = (displayedMonth.clone() as Calendar).apply {
                                    add(Calendar.MONTH, -1)
                                }
                            },
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.size(36.dp),
                            colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFE2C5F8))
                        ) { Text("‹", style = MaterialTheme.typography.headlineMedium) }

                        Text(
                            SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(displayedMonth.time),
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        TextButton(
                            onClick = {
                                displayedMonth = (displayedMonth.clone() as Calendar).apply {
                                    add(Calendar.MONTH, 1)
                                }
                            },
                            enabled = canMoveForward,
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.size(36.dp),
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = Color(0xFFE2C5F8),
                                disabledContentColor = Color(0xFF62566A)
                            )
                        ) { Text("›", style = MaterialTheme.typography.headlineMedium) }
                    }

                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 14.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF342342))
                            .padding(vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { day ->
                            Text(
                                day,
                                color = if (day == "Sat" || day == "Sun") Color(0xFFD7A5F5) else Color(0xFFE9DDF1),
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    val year = displayedMonth.get(Calendar.YEAR)
                    val month = displayedMonth.get(Calendar.MONTH)
                    val firstDay = (displayedMonth.get(Calendar.DAY_OF_WEEK) + 5) % 7
                    val daysInMonth = displayedMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
                    val weekCount = (firstDay + daysInMonth + 6) / 7
                    Column(
                        Modifier.fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 5.dp)
                            .pointerInput(displayedMonth, canMoveForward) {
                                var totalDrag = 0f
                                detectHorizontalDragGestures(
                                    onHorizontalDrag = { _, dragAmount ->
                                        totalDrag += dragAmount
                                    },
                                    onDragEnd = {
                                        if (totalDrag <= -60f && canMoveForward) {
                                            displayedMonth = (displayedMonth.clone() as Calendar).apply {
                                                add(Calendar.MONTH, 1)
                                            }
                                        } else if (totalDrag >= 60f) {
                                            displayedMonth = (displayedMonth.clone() as Calendar).apply {
                                                add(Calendar.MONTH, -1)
                                            }
                                        }
                                        totalDrag = 0f
                                    }
                                )
                            }
                    ) {
                        repeat(weekCount) { week ->
                            Row(Modifier.fillMaxWidth()) {
                                repeat(7) { dayColumn ->
                                    val dayNumber = week * 7 + dayColumn - firstDay + 1
                                    val validDay = dayNumber in 1..daysInMonth
                                    val dayMillis = if (validDay) {
                                        Calendar.getInstance(utc).apply {
                                            set(Calendar.YEAR, year)
                                            set(Calendar.MONTH, month)
                                            set(Calendar.DAY_OF_MONTH, dayNumber)
                                            set(Calendar.HOUR_OF_DAY, 0)
                                            set(Calendar.MINUTE, 0)
                                            set(Calendar.SECOND, 0)
                                            set(Calendar.MILLISECOND, 0)
                                        }.timeInMillis
                                    } else null
                                    val isFuture = dayMillis == null || dayMillis > todayUtcMillis
                                    val isSelected = dayMillis != null && dayMillis == selectedDateMillis
                                    Box(
                                        Modifier.weight(1f).height(38.dp).padding(1.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (isSelected) Color(0xFF70409A) else Color.Transparent)
                                            .then(
                                                if (validDay && !isFuture) Modifier.clickable {
                                                    selectedDateMillis = dayMillis
                                                } else Modifier
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (validDay) {
                                            Text(
                                                dayNumber.toString(),
                                                color = when {
                                                    isSelected -> Color.White
                                                    isFuture -> Color(0xFF62586C)
                                                    else -> Color(0xFFF2EAF7)
                                                },
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { showDatePicker = false },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(42.dp),
                            border = BorderStroke(1.dp, Color(0xFFD8B5E9)),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFD8B5E9),
                                contentColor = Color(0xFF2A1935)
                            )
                        ) { Text("Cancel", fontWeight = FontWeight.Medium) }
                        Spacer(Modifier.width(12.dp))
                        Button(
                            onClick = {
                                selectedDateMillis?.let { selectedMillis ->
                                    date = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
                                        timeZone = utc
                                    }.format(Date(selectedMillis))
                                    dateError = ""
                                }
                                showDatePicker = false
                            },
                            enabled = selectedDateMillis != null,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(42.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF70409A),
                                contentColor = Color.White,
                                disabledContainerColor = Color(0xFF4B3A53),
                                disabledContentColor = Color(0xFF887A91)
                            )
                        ) { Text("Select", fontWeight = FontWeight.SemiBold) }
                    }
                }
            }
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
