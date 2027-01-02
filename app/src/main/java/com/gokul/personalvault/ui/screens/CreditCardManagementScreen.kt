package com.gokul.personalvault.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import com.caverock.androidsvg.SVG
import android.graphics.RectF
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import java.util.Calendar
import java.util.Locale
import java.text.SimpleDateFormat
import java.util.Date
import java.util.UUID
import com.caverock.androidsvg.PreserveAspectRatio

private val CcBg = Color(0xFF120E18)
private val CcSurface = Color(0xFF211A2B)
private val CcSurface2 = Color(0xFF2A2235)
private val CcMutedPurple = Color(0xFF70409A)
private val CcAccent = Color(0xFFD8B5E9)
private val CcText = Color(0xFFF4EFF8)
private val CcMuted = Color(0xFFB9AFC3)
private val CcGreen = Color(0xFF42C98A)
private val CcRed = Color(0xFFE8799B)
private val CcAmber = Color(0xFFE6B35B)

private enum class CcPage {
    OVERVIEW, ADD_CARD, CARD_DETAILS, EDIT_CARD, STATEMENTS, ADD_STATEMENT,
    STATEMENT_DETAILS, RECORD_PAYMENT, TRANSACTIONS, FILTERS, REPORTS
}
private enum class CcCountry(val label: String, val currency: String, val flag: String) {
    INDIA("India", "INR", "🇮🇳"), OMAN("Oman", "OMR", "🇴🇲")
}
private enum class CcCardStatus { ACTIVE, INACTIVE, CLOSED }
private enum class CcStatementStatus { UNPAID, PARTIALLY_PAID, PAID }

private data class CcCard(
    val id: String = UUID.randomUUID().toString(),
    val issuer: String,
    val variant: String,
    val lastFour: String,
    val expiry: String,
    val limit: Double,
    val statementDay: Int,
    val dueDay: Int,
    val country: CcCountry,
    val network: String,
    val status: CcCardStatus = CcCardStatus.ACTIVE,
    val outstanding: Double = 0.0
) {
    val available: Double get() = (limit - outstanding).coerceAtLeast(0.0)
}

private data class CcStatement(
    val id: String = UUID.randomUUID().toString(),
    val cardId: String,
    val period: String,
    val amount: Double,
    val minimumDue: Double,
    val dueDate: String,
    val paid: Double = 0.0
) {
    val remaining: Double get() = (amount - paid).coerceAtLeast(0.0)
    val status: CcStatementStatus get() = when {
        remaining <= 0.0 -> CcStatementStatus.PAID
        paid > 0.0 -> CcStatementStatus.PARTIALLY_PAID
        else -> CcStatementStatus.UNPAID
    }
    val minimumDuePaid: Boolean get() = paid >= minimumDue
}

/**
 * Credit Card Management UI prototype.
 *
 * This screen currently keeps draft/demo state in Compose memory only.
 * It deliberately does not persist card details, statement data or payments.
 * Production encryption, verification, Firestore persistence and atomic bank/card
 * posting must be implemented in the data/security layer before real use.
 */
@Composable
fun CreditCardManagementScreen(
    onBack: () -> Unit,
    vaultId: String,
    memberUid: String
) {
    var page by rememberSaveable { mutableStateOf(CcPage.OVERVIEW) }
    var cards by remember { mutableStateOf(listOf<CcCard>()) }
    var statements by remember { mutableStateOf(listOf<CcStatement>()) }
    var selectedCardId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedStatementId by rememberSaveable { mutableStateOf<String?>(null) }
    var editing by rememberSaveable { mutableStateOf(false) }
    var notice by remember { mutableStateOf<String?>(null) }

    val selectedCard = cards.firstOrNull { it.id == selectedCardId }
    val selectedStatement = statements.firstOrNull { it.id == selectedStatementId }
    val cardStatements = statements.filter { it.cardId == selectedCardId }

    fun goCard(card: CcCard) {
        selectedCardId = card.id
        page = CcPage.CARD_DETAILS
    }

    Column(Modifier.fillMaxSize().background(CcBg)) {
        when (page) {
            CcPage.OVERVIEW -> CcOverview(
                cards = cards,
                onBack = onBack,
                onAdd = { editing = false; page = CcPage.ADD_CARD },
                onOpen = ::goCard,
                onReports = { page = CcPage.REPORTS },
                onFilters = { page = CcPage.FILTERS }
            )
            CcPage.ADD_CARD, CcPage.EDIT_CARD -> CcCardForm(
                card = if (editing) selectedCard else null,
                onBack = { page = if (editing) CcPage.CARD_DETAILS else CcPage.OVERVIEW },
                onSave = { issuer, variant, number, expiry, limit, statementDay, dueDay, country, network ->
                    val lastFour = if (editing && number.isBlank()) selectedCard?.lastFour.orEmpty() else number.filter(Char::isDigit).takeLast(4)
                    if (editing && selectedCard != null) {
                        cards = cards.map {
                            if (it.id == selectedCard.id) it.copy(
                                issuer = issuer, variant = variant, lastFour = lastFour,
                                expiry = expiry, limit = limit, statementDay = statementDay,
                                dueDay = dueDay, country = country, network = network
                            ) else it
                        }
                        page = CcPage.CARD_DETAILS
                    } else {
                        val duplicate = cards.any { it.lastFour == lastFour && it.issuer == issuer }
                        if (duplicate) {
                            notice = "A card with this issuer and last four digits already exists."
                        } else {
                            val newCard = CcCard(
                                issuer = issuer, variant = variant, lastFour = lastFour,
                                expiry = expiry, limit = limit, statementDay = statementDay,
                                dueDay = dueDay, country = country, network = network
                            )
                            cards = cards + newCard
                            selectedCardId = newCard.id
                            page = CcPage.CARD_DETAILS
                        }
                    }
                }
            )
            CcPage.CARD_DETAILS -> selectedCard?.let { card ->
                CcCardDetails(
                    card = card,
                    statementCount = cardStatements.size,
                    onBack = { page = CcPage.OVERVIEW },
                    onEdit = { editing = true; page = CcPage.EDIT_CARD },
                    onStatements = { page = CcPage.STATEMENTS },
                    onTransactions = { page = CcPage.TRANSACTIONS },
                    onClose = {
                        cards = cards.map { if (it.id == card.id) it.copy(status = CcCardStatus.CLOSED) else it }
                        notice = "Card marked as Closed."
                    }
                )
            } ?: CcEmptyFallback { page = CcPage.OVERVIEW }
            CcPage.STATEMENTS -> selectedCard?.let { card ->
                CcStatements(
                    card = card,
                    statements = cardStatements,
                    onBack = { page = CcPage.CARD_DETAILS },
                    onAdd = { page = CcPage.ADD_STATEMENT },
                    onOpen = { selectedStatementId = it.id; page = CcPage.STATEMENT_DETAILS }
                )
            } ?: CcEmptyFallback { page = CcPage.OVERVIEW }
            CcPage.ADD_STATEMENT -> selectedCard?.let { card ->
                CcStatementForm(
                    card = card,
                    onBack = { page = CcPage.STATEMENTS },
                    onSave = { period, amount, minimum, due ->
                        val statement = CcStatement(
                            cardId = card.id, period = period, amount = amount,
                            minimumDue = minimum, dueDate = due
                        )
                        statements = statements + statement
                        selectedStatementId = statement.id
                        page = CcPage.STATEMENT_DETAILS
                    }
                )
            } ?: CcEmptyFallback { page = CcPage.OVERVIEW }
            CcPage.STATEMENT_DETAILS -> selectedStatement?.let { statement ->
                CcStatementDetails(
                    card = selectedCard,
                    statement = statement,
                    onBack = { page = CcPage.STATEMENTS },
                    onPay = { page = CcPage.RECORD_PAYMENT }
                )
            } ?: CcEmptyFallback { page = CcPage.STATEMENTS }
            CcPage.RECORD_PAYMENT -> selectedStatement?.let { statement ->
                CcPaymentForm(
                    card = selectedCard,
                    statement = statement,
                    onBack = { page = CcPage.STATEMENT_DETAILS },
                    onSave = { amount ->
                        if (amount <= 0.0 || amount > statement.remaining) {
                            notice = "Enter an amount up to the remaining statement balance."
                        } else {
                            statements = statements.map {
                                if (it.id == statement.id) it.copy(paid = it.paid + amount) else it
                            }
                            cards = cards.map {
                                if (it.id == statement.cardId) it.copy(outstanding = (it.outstanding - amount).coerceAtLeast(0.0)) else it
                            }
                            page = CcPage.STATEMENT_DETAILS
                        }
                    }
                )
            } ?: CcEmptyFallback { page = CcPage.STATEMENTS }
            CcPage.TRANSACTIONS -> CcTransactions(
                card = selectedCard,
                onBack = { page = CcPage.CARD_DETAILS },
                onFilter = { page = CcPage.FILTERS }
            )
            CcPage.FILTERS -> CcFilters(
                onBack = { page = if (selectedCardId == null) CcPage.OVERVIEW else CcPage.TRANSACTIONS },
                onApply = { page = if (selectedCardId == null) CcPage.OVERVIEW else CcPage.TRANSACTIONS }
            )
            CcPage.REPORTS -> CcReports(onBack = { page = CcPage.OVERVIEW })
        }
    }

    notice?.let { message ->
        AlertDialog(
            onDismissRequest = { notice = null },
            title = { Text("Credit Cards") },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = { notice = null }) { Text("OK") } },
            containerColor = CcSurface,
            titleContentColor = CcText,
            textContentColor = CcMuted
        )
    }
}

@Composable
private fun CcHeader(title: String, onBack: () -> Unit, trailing: (@Composable RowScope.() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().height(58.dp).padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, null, tint = CcText) }
        Text(title, color = CcText, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        if (trailing != null) Row(content = trailing)
    }
}

@Composable
private fun CcOverview(
    cards: List<CcCard>, onBack: () -> Unit, onAdd: () -> Unit,
    onOpen: (CcCard) -> Unit, onReports: () -> Unit, onFilters: () -> Unit
) {
    val active = cards.filter { it.status == CcCardStatus.ACTIVE }
    val totalLimit = active.sumOf { it.limit }
    val outstanding = active.sumOf { it.outstanding }
    Column(Modifier.fillMaxSize()) {
        CcHeader("Credit Cards", onBack) {
            IconButton(onClick = onFilters) { Icon(Icons.Outlined.Search, null, tint = CcText) }
            IconButton(onClick = onReports) { Icon(Icons.Outlined.Assessment, null, tint = CcText) }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
            CcHero("Credit Cards Overview", "${cards.size} Cards  •  Total Limit ${CcMoney(totalLimit, CcCountry.INDIA)}", Icons.Outlined.CreditCard)
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CcMetric("Total Credit Limit", CcMoney(totalLimit, CcCountry.INDIA), Icons.Outlined.CreditCard, Modifier.weight(1f))
                CcMetric("Outstanding", CcMoney(outstanding, CcCountry.INDIA), Icons.Outlined.AccountBalanceWallet, Modifier.weight(1f), CcRed)
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CcMetric("Available Credit", CcMoney((totalLimit - outstanding).coerceAtLeast(0.0), CcCountry.INDIA), Icons.Outlined.CheckCircle, Modifier.weight(1f), CcGreen)
                CcMetric("Billed Outstanding", CcMoney(0.0, CcCountry.INDIA), Icons.Outlined.ReceiptLong, Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CcMetric("Unbilled Outstanding", CcMoney(outstanding, CcCountry.INDIA), Icons.Outlined.HourglassBottom, Modifier.weight(1f), CcAmber)
                CcMetric("Overdue Amount", CcMoney(0.0, CcCountry.INDIA), Icons.Outlined.EventBusy, Modifier.weight(1f), CcAmber)
            }
            Spacer(Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("My Credit Cards (${cards.size})", color = CcText, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                CcSmallButton("＋ Add Card", onAdd)
            }
            Spacer(Modifier.height(10.dp))
            if (cards.isEmpty()) {
                CcEmptyCard("No credit cards added yet", "Add a credit card to track limits, statements and payments.", Icons.Outlined.CreditCard)
            } else {
                cards.forEach { card -> CcCardRow(card, Modifier.fillMaxWidth()) { onOpen(card) } }
            }
            Spacer(Modifier.height(20.dp))
            CcOutlineButton("Credit Card Reports", onReports)
        }
    }
}

@Composable
private fun CcCardForm(
    card: CcCard?, onBack: () -> Unit,
    onSave: (String, String, String, String, Double, Int, Int, CcCountry, String) -> Unit
) {
    var issuer by remember(card?.id) { mutableStateOf(card?.issuer.orEmpty()) }
    var variant by remember(card?.id) { mutableStateOf(card?.variant.orEmpty()) }
    var number by remember(card?.id) { mutableStateOf("") }
    var expiry by remember(card?.id) { mutableStateOf(card?.expiry.orEmpty()) }
    var limit by remember(card?.id) { mutableStateOf(card?.limit?.toLong()?.toString().orEmpty()) }
    var statementDay by remember(card?.id) { mutableStateOf(card?.statementDay?.toString().orEmpty()) }
    var dueDay by remember(card?.id) { mutableStateOf(card?.dueDay?.toString().orEmpty()) }
    var country by remember(card?.id) { mutableStateOf(card?.country ?: CcCountry.INDIA) }
    var network by remember(card?.id) { mutableStateOf(card?.network ?: "") }
    var showExpiryPicker by remember { mutableStateOf(false) }

    val valid = issuer.isNotBlank() && variant.isNotBlank() &&
        (card != null || number.filter(Char::isDigit).length in 13..19) &&
        CcIsFutureExpiry(expiry) &&
        (limit.toDoubleOrNull() ?: 0.0) > 0 &&
        (statementDay.toIntOrNull() ?: 0) in 1..31 &&
        (dueDay.toIntOrNull() ?: 0) in 1..31 &&
        network.isNotBlank()

    Column(Modifier.fillMaxSize()) {
        CcHeader(if (card == null) "Add Credit Card" else "Edit Credit Card", onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)) {
            CcDropdown(
                label = "Country *",
                value = country.label,
                options = CcCountry.values().map { it.label },
                onSelect = { selected ->
                    val newCountry = CcCountry.values().first { it.label == selected }
                    if (newCountry != country) {
                        country = newCountry
                        issuer = ""
                    }
                },
                countryFlag = true,
                compactOptions = true
            )
            CcDropdown(
                label = "Card Issuer *",
                value = issuer,
                options = if (country == CcCountry.INDIA) listOf(
                    "Axis Bank", "Bank of Baroda", "Bank of India", "Canara Bank",
                    "City Union Bank", "DBS Bank", "Federal Bank", "HDFC Bank",
                    "ICICI Bank", "IDFC FIRST Bank", "Indian Bank", "Indian Overseas Bank",
                    "IndusInd Bank Ltd", "Karur Vysya Bank",
                    "Punjab National Bank", "South Indian Bank", "State Bank of India",
                    "Union Bank of India", "YES Bank"
                ) else listOf(
                    "Ahli Bank", "Bank Dhofar", "Bank Muscat",
                    "National Bank of Oman", "Sohar International"
                ),
                onSelect = { issuer = it },
                bankLogo = true,
                compactOptions = true
            )
            CcField("Card Variant / Name *", variant, { variant = it }, "e.g. Millennia")
            CcField(
                "Card Number *", number,
                { number = it.filter(Char::isDigit).take(19) },
                "Enter 16-digit card number", keyboard = KeyboardType.Number,
                visual = if (card == null) VisualTransformation.None else PasswordVisualTransformation()
            )
            CcDateField(
                label = "Expiry (MM/YYYY) *",
                value = expiry,
                onClick = { showExpiryPicker = true }
            )
            CcField("Credit Limit *", limit, { limit = it.filter { ch -> ch.isDigit() || ch == '.' }.take(15) }, "e.g. 130000", keyboard = KeyboardType.Decimal)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                CcDropdown(
                    label = "Statement Day *",
                    value = statementDay,
                    options = (1..31).map { it.toString() },
                    onSelect = { statementDay = it },
                    modifier = Modifier.weight(1f),
                    compactOptions = true,
                    denseOptions = true
                )
                CcDropdown(
                    label = "Pay Due Day *",
                    value = dueDay,
                    options = (1..31).map(Int::toString),
                    onSelect = { dueDay = it },
                    modifier = Modifier.weight(1f),
                    compactOptions = true,
                    denseOptions = true
                )
            }
            CcDropdown(
                label = "Card Network *",
                value = network,
                options = listOf("American Express", "Mastercard", "RuPay", "Visa"),
                onSelect = { network = it },
                networkLogo = true
            )
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CcButton("Cancel", onBack, Modifier.weight(1f), secondary = true)
                CcButton(
                    "Save",
                    {
                        if (valid) onSave(
                            issuer.trim(), variant.trim(), number, expiry,
                            limit.toDoubleOrNull() ?: 0.0,
                            statementDay.toInt(), dueDay.toInt(), country, network
                        )
                    },
                    Modifier.weight(1f),
                    enabled = valid
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showExpiryPicker) {
        CcMonthYearPicker(
            initialValue = expiry,
            onDismiss = { showExpiryPicker = false },
            onSelect = {
                expiry = it
                showExpiryPicker = false
            }
        )
    }
}

private fun CcIsFutureExpiry(value: String): Boolean {
    val match = Regex("^(0[1-9]|1[0-2])/(\\d{4})$").matchEntire(value) ?: return false
    val month = match.groupValues[1].toInt()
    val year = match.groupValues[2].toInt()
    val now = Calendar.getInstance()
    val currentYear = now.get(Calendar.YEAR)
    val currentMonth = now.get(Calendar.MONTH) + 1
    return year > currentYear || (year == currentYear && month >= currentMonth)
}

@Composable
private fun CcDateField(label: String, value: String, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
        Box {
            OutlinedTextField(
                value = value,
                onValueChange = {},
                readOnly = true,
                label = { Text(label, color = CcMuted, maxLines = 1) },
                placeholder = { Text("MM/YYYY", color = CcMuted.copy(alpha = 0.65f)) },
                trailingIcon = { Icon(Icons.Outlined.CalendarMonth, null, tint = CcMuted) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CcAccent, unfocusedBorderColor = Color(0xFF5C5663),
                    focusedTextColor = CcText, unfocusedTextColor = CcText,
                    focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent
                )
            )
            Box(
                Modifier.matchParentSize().clip(RoundedCornerShape(16.dp))
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null,
                        onClick = onClick
                    )
            )
        }
    }
}

@Composable
private fun CcMonthYearPicker(
    initialValue: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    val now = Calendar.getInstance()
    val minYear = now.get(Calendar.YEAR)
    val parsed = Regex("^(\\d{2})/(\\d{4})$").matchEntire(initialValue)
    var selectedMonth by remember { mutableIntStateOf(parsed?.groupValues?.get(1)?.toIntOrNull() ?: (now.get(Calendar.MONTH) + 1)) }
    var selectedYear by remember { mutableIntStateOf(parsed?.groupValues?.get(2)?.toIntOrNull()?.coerceAtLeast(minYear) ?: minYear) }
    val months = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(Color(0xFF1B1423))
                .border(1.dp, Color(0xFF76509A), RoundedCornerShape(26.dp))
        ) {
            Box(
                Modifier.fillMaxWidth().height(64.dp)
                    .background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color(0xFF332044), Color(0xFF70409A), Color(0xFF38204F)))),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(Modifier.padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.CalendarMonth, null, tint = Color(0xFFE8C8FF))
                    Spacer(Modifier.width(12.dp))
                    Text("Select Expiry", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CcPickerColumn(
                    title = "Month",
                    modifier = Modifier.weight(1f),
                    options = months.mapIndexed { index, month -> (index + 1) to month },
                    selected = selectedMonth,
                    onSelect = { selectedMonth = it }
                )
                CcPickerColumn(
                    title = "Year",
                    modifier = Modifier.weight(1f),
                    options = (minYear..(minYear + 25)).map { it to it.toString() },
                    selected = selectedYear,
                    onSelect = { selectedYear = it }
                )
            }
            Row(Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, bottom = 16.dp), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss, colors = ButtonDefaults.textButtonColors(contentColor = CcAccent)) { Text("Cancel") }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = { onSelect("%02d/%04d".format(Locale.US, selectedMonth, selectedYear)) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CcMutedPurple, contentColor = Color.White)
                ) { Text("Select") }
            }
        }
    }
}

@Composable
private fun CcPickerColumn(
    title: String,
    modifier: Modifier,
    options: List<Pair<Int, String>>,
    selected: Int,
    onSelect: (Int) -> Unit
) {
    Column(modifier) {
        Text(title, color = CcMuted, fontSize = 12.sp, modifier = Modifier.padding(bottom = 6.dp))
        Column(
            Modifier.fillMaxWidth().height(270.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(CcSurface)
                .border(1.dp, CcMutedPurple, RoundedCornerShape(14.dp))
                .verticalScroll(rememberScrollState())
                .padding(5.dp)
        ) {
            options.forEach { (value, label) ->
                Box(
                    Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(10.dp))
                        .background(if (selected == value) CcMutedPurple else Color.Transparent)
                        .clickable { onSelect(value) }
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        label,
                        color = CcText,
                        modifier = Modifier.fillMaxWidth(),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                    if (selected == value) {
                        Text(
                            "✓",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.CenterEnd)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CcCardDetails(
    card: CcCard, statementCount: Int, onBack: () -> Unit, onEdit: () -> Unit,
    onStatements: () -> Unit, onTransactions: () -> Unit, onClose: () -> Unit
) {
    var tab by rememberSaveable { mutableStateOf(0) }
    var showMenu by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        CcHeader("Card Details", onBack) {
            Box {
                IconButton(onClick = { showMenu = true }) { Icon(Icons.Outlined.MoreVert, null, tint = CcText) }
                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                    DropdownMenuItem(text = { Text("Edit Card") }, onClick = { showMenu = false; onEdit() })
                    DropdownMenuItem(text = { Text("Close Card") }, onClick = { showMenu = false; onClose() })
                }
            }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
            CcHero(card.issuer, "${card.variant}  •  •••• ${card.lastFour}", Icons.Outlined.CreditCard)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth().background(CcSurface, RoundedCornerShape(14.dp)).padding(4.dp)) {
                listOf("Overview", "Transactions", "Statements").forEachIndexed { index, label ->
                    Box(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(if (tab == index) CcMutedPurple else Color.Transparent).clickable { tab = index }.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                        Text(label, color = CcText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            when (tab) {
                0 -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CcMetric("Outstanding", CcMoney(card.outstanding, card.country), Icons.Outlined.AccountBalanceWallet, Modifier.weight(1f), CcRed)
                        CcMetric("Credit Limit", CcMoney(card.limit, card.country), Icons.Outlined.CreditCard, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                    CcMetric("Available Credit", CcMoney(card.available, card.country), Icons.Outlined.CheckCircle, Modifier.fillMaxWidth(), CcGreen)
                    Spacer(Modifier.height(10.dp))
                    CcInfoRow("Expiry", "••/••")
                    CcInfoRow("Statement Generation Day", "Day ${card.statementDay}")
                    CcInfoRow("Payment Due Day", "Day ${card.dueDay}")
                    CcInfoRow("Statements", statementCount.toString())
                    CcInfoRow("Card Network", card.network)
                    CcInfoRow("Country / Currency", "${card.country.label} / ${card.country.currency}")
                    CcInfoRow("Status", card.status.name.lowercase().replaceFirstChar(Char::uppercase))
                }
                1 -> {
                    CcEmptyCard("No card transactions yet", "Purchases and refunds will be linked from Income & Expense.", Icons.Outlined.ReceiptLong)
                    CcOutlineButton("View Filters", onTransactions)
                }
                else -> {
                    CcEmptyCard(if (statementCount == 0) "No statements yet" else "Statements available", "Create a manual statement to track billed amounts and due dates.", Icons.Outlined.Description)
                    CcOutlineButton("Open Statements", onStatements)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
        if (tab == 1) CcBottomAction("Filter Transactions", onTransactions)
        if (tab == 2) CcBottomAction("Manage Statements", onStatements)
    }
}

@Composable
private fun CcStatements(card: CcCard, statements: List<CcStatement>, onBack: () -> Unit, onAdd: () -> Unit, onOpen: (CcStatement) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        CcHeader("Statements", onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(18.dp)) {
            CcHero(card.issuer, "${card.variant}  •••• ${card.lastFour}", Icons.Outlined.Description)
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Statement History", color = CcText, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                CcSmallButton("＋ Add Statement", onAdd)
            }
            Spacer(Modifier.height(10.dp))
            if (statements.isEmpty()) CcEmptyCard("No statements recorded", "Add your statement details manually.", Icons.Outlined.ReceiptLong)
            statements.forEach { statement ->
                CcStatementRow(statement, card.country, Modifier.fillMaxWidth()) { onOpen(statement) }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun CcStatementForm(card: CcCard, onBack: () -> Unit, onSave: (String, Double, Double, String) -> Unit) {
    var period by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var minimum by remember { mutableStateOf("") }
    var due by remember { mutableStateOf("") }
    val valid = period.isNotBlank() && (amount.toDoubleOrNull() ?: 0.0) > 0 &&
        (minimum.toDoubleOrNull() ?: -1.0) >= 0 && (minimum.toDoubleOrNull() ?: 0.0) <= (amount.toDoubleOrNull() ?: 0.0) && due.isNotBlank()
    Column(Modifier.fillMaxSize()) {
        CcHeader("Add Statement", onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(22.dp)) {
            CcHero("Add Card Statement", "${card.issuer} •••• ${card.lastFour}", Icons.Outlined.Description)
            Spacer(Modifier.height(16.dp))
            CcField("Statement Period *", period, { period = it }, "e.g. 25 Dec 2026 – 24 Jan 2027")
            CcField("Statement Amount *", amount, { amount = it }, "0.00", keyboard = KeyboardType.Decimal)
            CcField("Minimum Due *", minimum, { minimum = it }, "0.00", keyboard = KeyboardType.Decimal)
            CcField("Payment Due Date *", due, { due = it }, "DD/MM/YYYY")
            CcField("Remarks (Optional)", "", {}, "Optional note")
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CcButton("Cancel", onBack, Modifier.weight(1f), true)
                CcButton("Save", { if (valid) onSave(period, amount.toDouble(), minimum.toDouble(), due) }, Modifier.weight(1f), enabled = valid)
            }
        }
    }
}

@Composable
private fun CcStatementDetails(card: CcCard?, statement: CcStatement, onBack: () -> Unit, onPay: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        CcHeader("Statement Details", onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(18.dp)) {
            CcHero(card?.issuer ?: "Credit Card", "Statement • ${statement.period}", Icons.Outlined.Description)
            Spacer(Modifier.height(14.dp))
            CcMetric("Statement Amount", CcMoney(statement.amount, card?.country ?: CcCountry.INDIA), Icons.Outlined.ReceiptLong, Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
            CcInfoRow("Minimum Due", CcMoney(statement.minimumDue, card?.country ?: CcCountry.INDIA))
            CcInfoRow("Paid", CcMoney(statement.paid, card?.country ?: CcCountry.INDIA))
            CcInfoRow("Remaining", CcMoney(statement.remaining, card?.country ?: CcCountry.INDIA))
            CcInfoRow("Due Date", statement.dueDate)
            CcInfoRow("Minimum Due Status", if (statement.minimumDuePaid) "Paid" else "Pending")
            CcInfoRow("Statement Status", statement.status.name.replace('_', ' ').lowercase().replaceFirstChar(Char::uppercase))
            Spacer(Modifier.height(18.dp))
            CcEmptyCard("Payment history", "Recorded payments will appear here.", Icons.Outlined.Payments)
        }
        if (statement.remaining > 0) CcBottomAction("Record Payment", onPay)
    }
}

@Composable
private fun CcPaymentForm(card: CcCard?, statement: CcStatement, onBack: () -> Unit, onSave: (Double) -> Unit) {
    var amount by remember { mutableStateOf("") }
    var paymentType by remember { mutableStateOf("Partial Payment") }
    var source by remember { mutableStateOf("") }
    val valid = (amount.toDoubleOrNull() ?: 0.0) > 0 && (amount.toDoubleOrNull() ?: 0.0) <= statement.remaining
    Column(Modifier.fillMaxSize()) {
        CcHeader("Record Payment", onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(22.dp)) {
            CcHero("Record Card Payment", "Add payment to this statement", Icons.Outlined.Payments)
            Spacer(Modifier.height(14.dp))
            CcInfoRow("Card", "${card?.issuer ?: "Credit Card"} •••• ${card?.lastFour.orEmpty()}")
            CcInfoRow("Statement Remaining", CcMoney(statement.remaining, card?.country ?: CcCountry.INDIA))
            Text("Payment Type", color = CcMuted, fontSize = 12.sp)
            listOf("Full Payment", "Minimum Due", "Partial Payment").forEach { option ->
                Row(Modifier.fillMaxWidth().clickable { paymentType = option }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = paymentType == option, onClick = { paymentType = option }, colors = RadioButtonDefaults.colors(selectedColor = CcAccent))
                    Text(option, color = CcText)
                }
            }
            CcField("Payment Amount *", amount, { amount = it }, "0.00", keyboard = KeyboardType.Decimal)
            CcField("Payment Date *", "Today", {}, placeholder = "DD/MM/YYYY", enabled = false)
            CcField("Paid From Bank Account *", source, { source = it }, "Select active bank account")
            CcField("Reference / Notes (Optional)", "", {}, "Optional")
            Spacer(Modifier.height(14.dp))
            CcButton("Save Payment", { if (valid) onSave(amount.toDouble()) }, Modifier.fillMaxWidth(), enabled = valid && source.isNotBlank())
            Text("Payment must reduce both the bank balance and card liability atomically. This prototype does not post to bank accounts.", color = CcAmber, fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp))
        }
    }
}

@Composable
private fun CcTransactions(card: CcCard?, onBack: () -> Unit, onFilter: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        CcHeader("Card Transactions", onBack) {
            IconButton(onClick = onFilter) { Icon(Icons.Outlined.FilterList, null, tint = CcText) }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(18.dp)) {
            CcHero(card?.issuer ?: "All Cards", "Purchases • Refunds • Fees • Interest", Icons.Outlined.ReceiptLong)
            Spacer(Modifier.height(14.dp))
            CcEmptyCard("No transactions available", "Card purchases and refunds are linked from Income & Expense. Fees and interest can be recorded in the card workflow.", Icons.Outlined.ReceiptLong)
            CcOutlineButton("Filter Transactions", onFilter)
        }
    }
}

@Composable
private fun CcFilters(onBack: () -> Unit, onApply: () -> Unit) {
    var type by remember { mutableStateOf("All") }
    var category by remember { mutableStateOf("All Categories") }
    Column(Modifier.fillMaxSize()) {
        CcHeader("Filter Transactions", onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(22.dp)) {
            CcHero("Search & Filters", "Narrow down card transactions", Icons.Outlined.FilterList)
            Spacer(Modifier.height(16.dp))
            CcDropdown("Card", "All Cards", listOf("All Cards"), {}, enabled = true)
            CcField("From Date", "", {}, "DD/MM/YYYY")
            CcField("To Date", "", {}, "DD/MM/YYYY")
            Text("Transaction Type", color = CcMuted, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("All", "Purchase", "Refund", "Fee", "Interest", "Payment").forEach { item ->
                    FilterChip(selected = type == item, onClick = { type = item }, label = { Text(item, fontSize = 10.sp) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CcMutedPurple, selectedLabelColor = CcText))
                }
            }
            CcDropdown("Category", category, listOf("All Categories", "Fuel", "Groceries", "Shopping", "Travel", "Dining", "Other"), { category = it })
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CcField("Minimum Amount", "", {}, "0.00", Modifier.weight(1f), KeyboardType.Decimal)
                CcField("Maximum Amount", "", {}, "0.00", Modifier.weight(1f), KeyboardType.Decimal)
            }
            CcField("Keyword", "", {}, "Issuer, last four digits, description or reference")
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CcButton("Reset", onBack, Modifier.weight(1f), true)
                CcButton("Apply", onApply, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun CcReports(onBack: () -> Unit) {
    val reports = listOf(
        "Card-wise Transaction History", "Monthly Spending by Card",
        "Category-wise Card Spending", "Statement-wise Payment History",
        "Outstanding & Available Credit Summary", "Fees, Interest & Other Charges",
        "Monthly & Yearly Spending Comparison"
    )
    Column(Modifier.fillMaxSize()) {
        CcHeader("Credit Card Reports", onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(18.dp)) {
            CcHero("Credit Card Reports", "Analyze and export your card activity", Icons.Outlined.Assessment)
            Spacer(Modifier.height(14.dp))
            reports.forEachIndexed { index, title ->
                Row(
                    Modifier.fillMaxWidth().padding(bottom = 8.dp).background(CcSurface, RoundedCornerShape(14.dp))
                        .clickable { }.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.InsertChart, null, tint = CcAccent)
                    Spacer(Modifier.width(12.dp))
                    Text(title, color = CcText, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                    Icon(Icons.Outlined.ChevronRight, null, tint = CcMuted)
                }
            }
            Text("All seven reports support Excel and PDF export in the production implementation.", color = CcMuted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun CcHero(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        Modifier.fillMaxWidth().background(
            brush = androidx.compose.ui.graphics.Brush.linearGradient(listOf(Color(0xFF3A2050), Color(0xFF21152D))),
            shape = RoundedCornerShape(18.dp)
        ).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(54.dp).background(CcMutedPurple, RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = CcAccent, modifier = Modifier.size(30.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = CcText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = CcMuted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun CcMetric(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier, valueColor: Color = CcText) {
    Column(modifier.background(CcSurface, RoundedCornerShape(16.dp)).padding(13.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = CcAccent, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(title, color = CcMuted, fontSize = 11.sp, maxLines = 2)
        }
        Spacer(Modifier.height(7.dp))
        Text(value, color = valueColor, fontSize = 17.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun CcCardRow(card: CcCard, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(modifier.padding(bottom = 10.dp).background(CcSurface, RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(42.dp).background(CcMutedPurple, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.CreditCard, null, tint = CcAccent)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(card.issuer, color = CcText, fontWeight = FontWeight.Bold)
            Text(card.variant, color = CcMuted, fontSize = 12.sp)
            Text("•••• ${card.lastFour}", color = CcMuted, fontSize = 12.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(card.status.name.lowercase().replaceFirstChar(Char::uppercase), color = if (card.status == CcCardStatus.ACTIVE) CcGreen else CcMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(CcMoney(card.outstanding, card.country), color = CcText, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Text("Outstanding", color = CcMuted, fontSize = 10.sp)
        }
        Icon(Icons.Outlined.ChevronRight, null, tint = CcMuted)
    }
}

@Composable
private fun CcStatementRow(statement: CcStatement, country: CcCountry, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(modifier.background(CcSurface, RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Outlined.Description, null, tint = CcAccent)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(statement.period, color = CcText, fontWeight = FontWeight.SemiBold)
            Text("Due ${statement.dueDate}", color = CcMuted, fontSize = 11.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(CcMoney(statement.remaining, country), color = CcText, fontWeight = FontWeight.Bold)
            Text(statement.status.name.replace('_', ' '), color = when (statement.status) { CcStatementStatus.PAID -> CcGreen; CcStatementStatus.PARTIALLY_PAID -> CcAmber; else -> CcRed }, fontSize = 10.sp)
        }
    }
}

@Composable
private fun CcInfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = CcMuted, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text(value, color = CcText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End)
    }
    HorizontalDivider(color = CcSurface2)
}

@Composable
private fun CcEmptyCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Column(Modifier.fillMaxWidth().background(CcSurface, RoundedCornerShape(16.dp)).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = CcAccent, modifier = Modifier.size(34.dp))
        Spacer(Modifier.height(10.dp))
        Text(title, color = CcText, fontWeight = FontWeight.SemiBold)
        Text(subtitle, color = CcMuted, fontSize = 12.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun CcEmptyFallback(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        CcEmptyCard("Nothing selected", "Return to Credit Cards.", Icons.Outlined.CreditCard)
        CcSmallButton("Back", onBack)
    }
}

@Composable
private fun CcField(
    label: String, value: String, onValueChange: (String) -> Unit, placeholder: String,
    modifier: Modifier = Modifier, keyboard: KeyboardType = KeyboardType.Text,
    enabled: Boolean = true, visual: VisualTransformation = VisualTransformation.None
) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange, enabled = enabled,
        label = { Text(label, color = CcMuted) },
        placeholder = { Text(placeholder, color = CcMuted.copy(alpha = 0.65f), fontSize = 13.sp) },
        modifier = modifier.fillMaxWidth().padding(bottom = 10.dp),
        singleLine = true,
        visualTransformation = visual,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CcAccent, unfocusedBorderColor = Color(0xFF5C5663),
            focusedTextColor = CcText, unfocusedTextColor = CcText,
            focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
            cursorColor = CcAccent
        )
    )
}

@Composable
private fun CcNetworkLogo(network: String, modifier: Modifier = Modifier) {
    val assetName = when (network) {
        "American Express" -> "American Express.svg"
        "Mastercard" -> "Master Card.svg"
        "RuPay" -> "Rupay Logo.svg"
        "Visa" -> "Visa.svg"
        else -> null
    }
    val context = LocalContext.current
    val logoSvg = remember(context, assetName) {
        assetName?.let { name ->
            runCatching {
                SVG.getFromAsset(context.assets, "card_logos/$name").apply {
                    setDocumentWidth("100%")
                    setDocumentHeight("100%")
                    if (network == "American Express") {
                        setDocumentPreserveAspectRatio(PreserveAspectRatio.FULLSCREEN)
                    }
                }
            }.getOrNull()
        }
    }

    Box(
        modifier.clip(RoundedCornerShape(6.dp)).background(
            if (network == "American Express") Color(0xFF006FCF) else Color.White
        ),
        contentAlignment = Alignment.Center
    ) {
        if (logoSvg != null) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val targetWidth = when (network) {
                    "American Express", "Visa" -> 46.dp.toPx()
                    "Mastercard", "RuPay" -> 44.dp.toPx()
                    else -> size.width
                }
                val targetHeight = 27.dp.toPx()
                val logoWidth = minOf(targetWidth, (size.width - 6.dp.toPx()).coerceAtLeast(0f))
                val logoHeight = minOf(targetHeight, (size.height - 4.dp.toPx()).coerceAtLeast(0f))
                val left = (size.width - logoWidth) / 2f
                val top = (size.height - logoHeight) / 2f

                drawIntoCanvas { canvas ->
                    logoSvg.renderToCanvas(
                        canvas.nativeCanvas,
                        RectF(left, top, left + logoWidth, top + logoHeight)
                    )
                }
            }
        } else {
            Text(network.take(5), color = Color.DarkGray, fontSize = 8.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun CcCountryFlag(country: String, modifier: Modifier = Modifier) {
    val assetName = when (country) {
        "India" -> "Flag_of_India.svg"
        "Oman" -> "Flag_of_Oman.svg"
        else -> null
    }
    val context = LocalContext.current
    val flagSvg = remember(context, assetName) {
        assetName?.let { name ->
            runCatching {
                SVG.getFromAsset(context.assets, "country_flags/$name").apply {
                    setDocumentWidth("100%")
                    setDocumentHeight("100%")
                    setDocumentPreserveAspectRatio(PreserveAspectRatio.LETTERBOX)
                }
            }.getOrNull()
        }
    }

    Box(
        modifier = modifier.clip(RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (flagSvg != null) {
            Canvas(Modifier.fillMaxSize()) {
                drawIntoCanvas { canvas ->
                    val horizontalInset = 3.dp.toPx()
                    val verticalInset = 2.dp.toPx()
                    flagSvg.renderToCanvas(
                        canvas.nativeCanvas,
                        RectF(
                            horizontalInset,
                            verticalInset,
                            size.width - horizontalInset,
                            size.height - verticalInset
                        )
                    )
                }
            }
        } else {
            Text(country.take(2).uppercase(), color = CcText, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun CcBankLogo(bank: String, modifier: Modifier = Modifier) {
    val indiaFileName = when (bank) {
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
        else -> null
    }
    val omanFileName = when (bank) {
        "Ahli Bank" -> "ahli_bank.svg"
        "Bank Dhofar" -> "bank_dhofar.svg"
        "Bank Muscat" -> "bank_muscat.svg"
        "National Bank of Oman" -> "national_bank_of_oman.svg"
        "Sohar International" -> "sohar_international.svg"
        else -> null
    }
    val assetFolder = if (omanFileName != null) "oman_bank_logos" else "india_bank_logos"
    val fileName = omanFileName ?: indiaFileName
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
    Box(modifier.clip(RoundedCornerShape(10.dp)).background(Color.White), contentAlignment = Alignment.Center) {
        when {
            bitmap != null -> androidx.compose.foundation.Image(bitmap = bitmap, contentDescription = "$bank logo", contentScale = androidx.compose.ui.layout.ContentScale.Fit, modifier = Modifier.fillMaxSize().padding(4.dp))
            svg != null -> androidx.compose.foundation.Canvas(Modifier.fillMaxSize().padding(4.dp)) {
                drawIntoCanvas { canvas -> svg.renderToCanvas(canvas.nativeCanvas, RectF(0f, 0f, size.width, size.height)) }
            }
            else -> Text(bank.take(4).uppercase(), color = Color(0xFF32223D), fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun CcDropdown(
    label: String,
    value: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    logos: Map<String, String> = emptyMap(),
    networkLogo: Boolean = false,
    bankLogo: Boolean = false,
    countryFlag: Boolean = false,
    compactOptions: Boolean = false,
    denseOptions: Boolean = false
) {
    var expanded by remember { mutableStateOf(false) }
    val fieldShape = RoundedCornerShape(16.dp)

    BoxWithConstraints(modifier.fillMaxWidth().padding(bottom = 10.dp)) {
        Box(Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = value,
                onValueChange = {},
                readOnly = true,
                enabled = enabled,
                label = { Text(label, color = CcMuted) },
                leadingIcon = if (
                    value.isNotBlank() && (networkLogo || bankLogo || countryFlag)
                ) {
                    {
                        when {
                            networkLogo ->
                                CcNetworkLogo(value, Modifier.padding(start = 8.dp).size(width = 44.dp, height = 28.dp))
                            bankLogo ->
                                CcBankLogo(value, Modifier.padding(start = 8.dp).size(width = 44.dp, height = 28.dp))
                            countryFlag ->
                                CcCountryFlag(value, Modifier.padding(start = 8.dp).size(width = 44.dp, height = 28.dp))
                        }
                    }
                } else null,
                trailingIcon = {
                    Icon(
                        Icons.Outlined.ArrowDropDown,
                        contentDescription = "Select $label",
                        tint = CcMuted,
                        modifier = Modifier.rotate(if (expanded) 180f else 0f)
                    )
                },
                shape = fieldShape,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CcAccent,
                    unfocusedBorderColor = Color(0xFF5C5663),
                    focusedTextColor = CcText,
                    unfocusedTextColor = CcText,
                    disabledTextColor = CcText,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent
                )
            )
            if (enabled) {
                Box(
                    Modifier.matchParentSize().clip(fieldShape).clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null
                    ) { expanded = !expanded }
                )
            }
        }

        DropdownMenu(
            expanded = expanded && enabled,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .width(maxWidth)
                .heightIn(max = 260.dp)
                .border(1.dp, Color(0xFF76509A), RoundedCornerShape(10.dp)),
            shape = RoundedCornerShape(10.dp),
            containerColor = Color(0xFF211829),
            tonalElevation = 0.dp,
            shadowElevation = 8.dp
        ) {
            options.forEach { option ->
                val selected = option == value
                DropdownMenuItem(
                    text = {
                        Row(
                            Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) Color(0xFF7040A0) else Color.Transparent)
                                .padding(
                                    horizontal = 8.dp,
                                    vertical = if (denseOptions) 10.dp else 4.dp
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            when {
                                networkLogo -> {
                                    CcNetworkLogo(option, Modifier.size(width = 52.dp, height = 32.dp))
                                    Spacer(Modifier.width(12.dp))
                                }
                                bankLogo -> {
                                    CcBankLogo(option, Modifier.size(36.dp))
                                    Spacer(Modifier.width(12.dp))
                                }
                                countryFlag -> {
                                    CcCountryFlag(option, Modifier.size(width = 52.dp, height = 32.dp))
                                    Spacer(Modifier.width(12.dp))
                                }
                                else -> logos[option]?.let { logo ->
                                    Box(
                                        Modifier.size(width = 48.dp, height = 30.dp)
                                            .clip(RoundedCornerShape(7.dp))
                                            .background(Color(0xFFF3EDF7)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(logo, color = Color(0xFF32223D), fontSize = 8.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                }
                            }
                            Text(
                                option,
                                color = if (selected) Color.White else Color(0xFFE7DDEC),
                                modifier = Modifier.weight(1f),
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            )
                            if (selected) Text("✓", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    },
                    contentPadding = PaddingValues(
                        horizontal = 14.dp,
                        vertical = when {
                            denseOptions -> 0.dp
                            compactOptions || networkLogo || bankLogo -> 4.dp
                            else -> 8.dp
                        }
                    ),
                    modifier = Modifier.heightIn(min = when {
                        denseOptions -> 40.dp
                        compactOptions || networkLogo || bankLogo -> 56.dp
                        else -> 76.dp
                    }),
                    colors = MenuDefaults.itemColors(textColor = CcText)
                )
                if (!compactOptions && !networkLogo && !bankLogo && option != options.last()) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 90.dp, end = 14.dp),
                        thickness = 0.6.dp,
                        color = Color(0xFF3B3044)
                    )
                }
            }
        }
    }
}

@Composable
private fun CcButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, secondary: Boolean = false, enabled: Boolean = true) {
    Button(
        onClick = onClick, enabled = enabled, modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (secondary) CcAccent else CcMutedPurple,
            contentColor = if (secondary) Color(0xFF2A1935) else CcText,
            disabledContainerColor = CcSurface2,
            disabledContentColor = CcMuted
        )
    ) { Text(text, fontWeight = FontWeight.SemiBold) }
}

@Composable
private fun CcSmallButton(text: String, onClick: () -> Unit) {
    TextButton(onClick = onClick, colors = ButtonDefaults.textButtonColors(contentColor = CcAccent)) { Text(text, fontWeight = FontWeight.Bold) }
}

@Composable
private fun CcOutlineButton(text: String, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = CcAccent)) {
        Text(text)
    }
}

@Composable
private fun CcBottomAction(text: String, onClick: () -> Unit) {
    Surface(color = CcBg, shadowElevation = 8.dp) {
        CcButton(text, onClick, Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp))
    }
}

private fun CcMoney(amount: Double, country: CcCountry): String {
    val symbol = if (country == CcCountry.INDIA) "₹" else "OMR "
    return symbol + "%,.3f".format(java.util.Locale.US, amount).trimEnd('0').trimEnd('.')
}
