package com.gokul.personalvault.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gokul.personalvault.data.model.FinanceDefaultCategoriesV1
import java.time.LocalDate

private val IeAccent = Color(0xFFB99AD8)
private val IeSurface = Color(0xFF211A29)
private val IeOutline = Color(0xFF5C5663)

@Composable
fun IncomeExpenseV1Screen(onBack: () -> Unit) {
    var isIncome by rememberSaveable { mutableStateOf(true) }
    var country by rememberSaveable { mutableStateOf("India") }
    var amount by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("") }
    var subcategory by rememberSaveable { mutableStateOf("") }
    var paymentMode by rememberSaveable { mutableStateOf("Cash") }
    var source by rememberSaveable { mutableStateOf("Cash in Hand") }
    var date by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    var description by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    var showPreviewNotice by remember { mutableStateOf(false) }
    val categories = if (isIncome) FinanceDefaultCategoriesV1.income else FinanceDefaultCategoriesV1.expense
    val subcategories = categories[category].orEmpty()
    val currency = if (country == "India") "₹" else "OMR"

    LaunchedEffect(isIncome) { category = ""; subcategory = "" }
    LaunchedEffect(country) {
        paymentMode = "Cash"
        source = "Cash in Hand"
    }
    LaunchedEffect(paymentMode) {
        source = when (paymentMode) {
            "Cash" -> "Cash in Hand"
            "Credit Card" -> ""
            else -> ""
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        com.gokul.personalvault.ui.components.VaultCompactHeader(
            title = "Income & Expense",
            subtitle = "Record a transaction",
            onBack = onBack,
            titleIcon = Icons.Outlined.ReceiptLong
        )
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TypeChoice("Income", isIncome, Modifier.weight(1f)) { isIncome = true }
                TypeChoice("Expense", !isIncome, Modifier.weight(1f)) { isIncome = false }
            }
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = IeSurface)
            ) {
                Column(Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
                    Text("AMOUNT", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Text(currency, style = MaterialTheme.typography.headlineMedium, color = IeAccent, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(8.dp))
                        OutlinedTextField(
                            value = amount, onValueChange = { value -> amount = value.filter { it.isDigit() || it == '.' }.take(15) },
                            modifier = Modifier.weight(1f), placeholder = { Text("0.00") },
                            textStyle = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                            singleLine = true, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal),
                            colors = ieFieldColors(), shape = RoundedCornerShape(14.dp)
                        )
                    }
                }
            }
            IeSectionLabel("TRANSACTION DETAILS")
            IeDropdownField("Country", country, listOf("India", "Oman")) {
                country = it
            }
            IeDropdownField("Category", category.ifBlank { "Select category" }, categories.keys.toList()) {
                category = it; subcategory = ""
            }
            IeDropdownField(
                "Subcategory", subcategory.ifBlank { "Optional" },
                if (subcategories.isEmpty()) listOf("Select a category first") else subcategories,
                enabled = subcategories.isNotEmpty()
            ) { if (subcategories.contains(it)) subcategory = it }
            IeDropdownField("Payment mode", paymentMode, listOf("Cash", "Bank Transfer", "UPI", "Debit Card", "Credit Card", "Other")) {
                paymentMode = it
            }
            IeTextField(
                label = if (paymentMode == "Credit Card") "Registered credit card" else "Account / source",
                value = source, onValueChange = { source = it },
                placeholder = if (paymentMode == "Cash") "Cash in Hand" else if (paymentMode == "Credit Card") "Select credit card" else "Select registered account",
                readOnly = paymentMode == "Cash"
            )
            IeTextField("Date", date, { date = it }, placeholder = "YYYY-MM-DD", leadingIcon = true)
            IeTextField("Description", description, { description = it }, placeholder = "Enter a short description")
            IeTextField("Notes", notes, { notes = it }, placeholder = "Additional notes", singleLine = false)
            Text(
                "This is the first UI preview. Account/card selection, validation, exchange rates and transaction saving will be connected in the next implementation stage.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(14.dp)) { Text("Cancel") }
                Button(onClick = { showPreviewNotice = true }, modifier = Modifier.weight(1f).height(50.dp), shape = RoundedCornerShape(14.dp)) { Text("Save") }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
    if (showPreviewNotice) {
        AlertDialog(
            onDismissRequest = { showPreviewNotice = false },
            title = { Text("Preview only") },
            text = { Text("Transaction saving is not connected yet. This screen is ready for UI review.") },
            confirmButton = { TextButton(onClick = { showPreviewNotice = false }) { Text("OK") } }
        )
    }
}

@Composable
private fun TypeChoice(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier.height(46.dp),
        onClick = onClick,
        shape = RoundedCornerShape(13.dp),
        color = if (selected) Color(0xFF625077) else IeSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) IeAccent else IeOutline)
    ) {
        Box(contentAlignment = androidx.compose.ui.Alignment.Center) {
            Text(label, color = Color(0xFFF4EDF8), fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun IeSectionLabel(text: String) {
    Text(text, style = MaterialTheme.typography.labelMedium, color = IeAccent, fontWeight = FontWeight.Bold)
}

@Composable
private fun IeDropdownField(label: String, value: String, options: List<String>, enabled: Boolean = true, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Box {
            OutlinedButton(
                onClick = { expanded = true }, enabled = enabled,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(value)
                    Text("⌄", color = IeAccent)
                }
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.background(IeSurface)) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option, color = if (option == value) IeAccent else MaterialTheme.colorScheme.onSurface) },
                        onClick = { onSelect(option); expanded = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun IeTextField(
    label: String, value: String, onValueChange: (String) -> Unit,
    placeholder: String = "", singleLine: Boolean = true, readOnly: Boolean = false,
    leadingIcon: Boolean = false
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedTextField(
            value = value, onValueChange = onValueChange, modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder) }, singleLine = singleLine, readOnly = readOnly,
            leadingIcon = if (leadingIcon) ({ Icon(Icons.Outlined.CalendarMonth, null) }) else null,
            minLines = if (singleLine) 1 else 3,
            shape = RoundedCornerShape(14.dp), colors = ieFieldColors()
        )
    }
}

@Composable
private fun ieFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = IeAccent,
    unfocusedBorderColor = IeOutline,
    focusedLabelColor = IeAccent,
    cursorColor = IeAccent
)
