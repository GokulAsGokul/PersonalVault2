package com.gokul.personalvault.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gokul.personalvault.ui.components.VaultCompactHeader

data class FinanceManagerDashboardUiState(
    val netWorth: String = "₹ 0.00",
    val totalAssets: String = "₹ 0.00",
    val totalLiabilities: String = "₹ 0.00",
    val monthlyIncome: String = "₹ 0.00",
    val monthlyExpenses: String = "₹ 0.00",
    val monthlyNetSavings: String = "₹ 0.00",
    val indiaNetWorth: String = "₹ 0.00",
    val omanNetWorth: String = "OMR 0.00",
    val omanNetWorthInInr: String = "₹ 0.00",
    val assets: List<FinanceDashboardBreakdownItem> = listOf(
        FinanceDashboardBreakdownItem("Bank Accounts & Cash", "₹ 0.00", 0f),
        FinanceDashboardBreakdownItem("Fixed Deposits", "₹ 0.00", 0f),
        FinanceDashboardBreakdownItem("Share Investments", "₹ 0.00", 0f),
        FinanceDashboardBreakdownItem("Money Lent", "₹ 0.00", 0f)
    ),
    val liabilities: List<FinanceDashboardBreakdownItem> = listOf(
        FinanceDashboardBreakdownItem("Credit Card Outstanding", "₹ 0.00", 0f),
        FinanceDashboardBreakdownItem("Money Borrowed", "₹ 0.00", 0f)
    )
)

data class FinanceDashboardBreakdownItem(val title: String, val amount: String, val progress: Float)
enum class FinanceDashboardCountry { ALL, INDIA, OMAN }

enum class FinanceManagerModule(val title: String, val subtitle: String, val icon: ImageVector) {
    BANK_ACCOUNTS("Bank Accounts & Cash", "Balances & transactions", Icons.Outlined.AccountBalance),
    CREDIT_CARDS("Credit Cards", "Outstanding & due dates", Icons.Outlined.CreditCard),
    FIXED_DEPOSITS("Fixed Deposits", "Deposits & maturity", Icons.Outlined.Savings),
    SHARE_MARKET("Share Market", "Portfolio & investments", Icons.Outlined.ShowChart),
    INCOME_EXPENSE("Income & Expense", "Cash flow management", Icons.Outlined.ReceiptLong),
    LENDING_BORROWING("Lending & Borrowing", "Receivables & payables", Icons.Outlined.People),
    TRANSFERS("Transfers", "Account movements", Icons.Outlined.SwapHoriz),
    REPORTS("Reports", "Financial summaries", Icons.Outlined.Assessment)
}

@Composable
fun FinanceManagerDashboardV1Screen(
    onBack: () -> Unit,
    onOpenModule: (FinanceManagerModule) -> Unit,
    uiState: FinanceManagerDashboardUiState = FinanceManagerDashboardUiState()
) {
    var country by rememberSaveable { mutableStateOf(FinanceDashboardCountry.ALL) }
    var menuExpanded by remember { mutableStateOf(false) }

    val modules = when (country) {
        FinanceDashboardCountry.ALL, FinanceDashboardCountry.INDIA -> FinanceManagerModule.values().toList()
        FinanceDashboardCountry.OMAN -> listOf(
            FinanceManagerModule.BANK_ACCOUNTS,
            FinanceManagerModule.INCOME_EXPENSE,
            FinanceManagerModule.REPORTS
        )
    }
    val isOman = country == FinanceDashboardCountry.OMAN
    val netWorth = when (country) {
        FinanceDashboardCountry.ALL -> uiState.netWorth
        FinanceDashboardCountry.INDIA -> uiState.indiaNetWorth
        FinanceDashboardCountry.OMAN -> uiState.omanNetWorth
    }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.fillMaxSize()) {
            VaultCompactHeader(
                title = "Finance Manager",
                subtitle = null,
                onBack = null,
                titleIcon = Icons.Outlined.AccountBalance
            )
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp).padding(top = 8.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CountrySelector(country) { country = it }
                NetWorthCard(
                    netWorth = netWorth,
                    assets = if (isOman) "OMR 0.00" else uiState.totalAssets,
                    liabilities = if (isOman) "OMR 0.00" else uiState.totalLiabilities,
                    currency = if (isOman) "OMR" else "INR"
                )
                if (country == FinanceDashboardCountry.ALL) CountrySummarySection(uiState)
                CashFlowSection(
                    income = if (isOman) "OMR 0.00" else uiState.monthlyIncome,
                    expenses = if (isOman) "OMR 0.00" else uiState.monthlyExpenses,
                    savings = if (isOman) "OMR 0.00" else uiState.monthlyNetSavings
                )
                AssetsAndLiabilitiesCard(
                    assets = if (isOman) emptyList() else uiState.assets,
                    liabilities = if (isOman) emptyList() else uiState.liabilities
                )
                FinanceModulesSection(modules, onOpenModule)
            }
        }

        Box(
            Modifier.align(Alignment.BottomEnd).padding(end = 20.dp, bottom = 20.dp)
        ) {
            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                DropdownMenuItem(
                    text = { Text("Add Income") },
                    leadingIcon = { Icon(Icons.Outlined.TrendingUp, null) },
                    onClick = { menuExpanded = false; onOpenModule(FinanceManagerModule.INCOME_EXPENSE) }
                )
                DropdownMenuItem(
                    text = { Text("Add Expense") },
                    leadingIcon = { Icon(Icons.Outlined.TrendingDown, null) },
                    onClick = { menuExpanded = false; onOpenModule(FinanceManagerModule.INCOME_EXPENSE) }
                )
                if (country == FinanceDashboardCountry.INDIA) {
                    DropdownMenuItem(
                        text = { Text("Transfer") },
                        leadingIcon = { Icon(Icons.Outlined.SwapHoriz, null) },
                        onClick = { menuExpanded = false; onOpenModule(FinanceManagerModule.TRANSFERS) }
                    )
                }
            }
            FloatingActionButton(
                onClick = { menuExpanded = true },
                modifier = Modifier.size(56.dp),
                shape = RoundedCornerShape(14.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) { Icon(Icons.Outlined.Add, contentDescription = "Quick actions") }
        }
    }
}

@Composable
private fun CountrySelector(selected: FinanceDashboardCountry, onSelect: (FinanceDashboardCountry) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF17121F))
            .border(1.dp, Color(0xFF70409A), RoundedCornerShape(12.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        listOf(
            FinanceDashboardCountry.ALL to "All Countries",
            FinanceDashboardCountry.INDIA to "🇮🇳 India",
            FinanceDashboardCountry.OMAN to "🇴🇲 Oman"
        ).forEach { (value, label) ->
            val isSelected = selected == value
            Row(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (isSelected) Color(0xFF625077) else Color.Transparent)
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null
                    ) { onSelect(value) }
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(label, style = MaterialTheme.typography.titleSmall, color = Color(0xFFF4EDF8), fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun NetWorthCard(netWorth: String, assets: String, liabilities: String, currency: String) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("NET WORTH", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Text(currency, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
            }
            Text(netWorth, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Text("Total Assets − Total Liabilities", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryAmount("Total Assets", assets, Color(0xFF279B78), Modifier.weight(1f))
                SummaryAmount("Total Liabilities", liabilities, MaterialTheme.colorScheme.error, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun CountrySummarySection(state: FinanceManagerDashboardUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Country Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CountrySummaryCard("🇮🇳 India", state.indiaNetWorth, "Net worth · INR", Modifier.weight(1f))
            CountrySummaryCard("🇴🇲 Oman", state.omanNetWorth, "INR equivalent: " + state.omanNetWorthInInr, Modifier.weight(1f))
        }
    }
}

@Composable
private fun CountrySummaryCard(title: String, amount: String, note: String, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            Text(amount, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(note, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SummaryAmount(title: String, amount: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(amount, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun CashFlowSection(income: String, expenses: String, savings: String) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Monthly Cash Flow", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CashFlowAmountCard("Income", income, Color(0xFF279B78), Modifier.weight(1f))
            CashFlowAmountCard("Expenses", expenses, MaterialTheme.colorScheme.error, Modifier.weight(1f))
        }
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Net Savings", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(savings, style = MaterialTheme.typography.titleLarge, color = Color(0xFF279B78), fontWeight = FontWeight.Bold)
                Text("Income minus expenses · This month", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun CashFlowAmountCard(title: String, amount: String, color: Color, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(amount, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
            Text("This month", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AssetsAndLiabilitiesCard(assets: List<FinanceDashboardBreakdownItem>, liabilities: List<FinanceDashboardBreakdownItem>) {
    if (assets.isEmpty() && liabilities.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Assets & Liabilities", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Surface(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                assets.forEach { FinanceBreakdownRow(it) }
                if (assets.isNotEmpty() && liabilities.isNotEmpty()) {
                    Spacer(Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))
                }
                liabilities.forEach { FinanceBreakdownRow(it) }
            }
        }
    }
}

@Composable
private fun FinanceBreakdownRow(item: FinanceDashboardBreakdownItem) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(item.title, style = MaterialTheme.typography.bodyMedium)
            Text(item.amount, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        }
        Box(Modifier.fillMaxWidth().height(8.dp).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(50))) {
            Box(Modifier.fillMaxWidth(item.progress.coerceIn(0f, 1f)).height(8.dp).background(Color(0xFF279B78), RoundedCornerShape(50)))
        }
    }
}

@Composable
private fun FinanceModulesSection(modules: List<FinanceManagerModule>, onOpenModule: (FinanceManagerModule) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Finance Modules", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        modules.chunked(2).forEach { rowModules ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rowModules.forEach { module ->
                    Surface(
                        Modifier.weight(1f).height(112.dp).clickable { onOpenModule(module) },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(Modifier.fillMaxSize().padding(13.dp), verticalArrangement = Arrangement.SpaceBetween) {
                            Icon(module.icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(module.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(module.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                if (rowModules.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}
