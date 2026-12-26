package com.gokul.personalvault.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gokul.personalvault.ui.components.VaultCompactHeader

/**
 * UI-only dashboard state.
 *
 * Finance repositories and live calculations are intentionally not connected yet.
 * Replace these display values with repository-backed state in the data integration stage.
 */
data class FinanceManagerDashboardUiState(
    val netWorth: String = "₹ 0.00",
    val totalAssets: String = "₹ 0.00",
    val totalLiabilities: String = "₹ 0.00",
    val monthlyIncome: String = "₹ 0.00",
    val monthlyExpenses: String = "₹ 0.00",
    val monthlyNetSavings: String = "₹ 0.00",
    val assets: List<FinanceDashboardBreakdownItem> = listOf(
        FinanceDashboardBreakdownItem("Bank & Cash", "₹ 0.00", 0f),
        FinanceDashboardBreakdownItem("Fixed Deposits", "₹ 0.00", 0f),
        FinanceDashboardBreakdownItem("Share Investments", "₹ 0.00", 0f),
        FinanceDashboardBreakdownItem("Money Lent", "₹ 0.00", 0f)
    ),
    val liabilities: List<FinanceDashboardBreakdownItem> = listOf(
        FinanceDashboardBreakdownItem("Credit Card Outstanding", "₹ 0.00", 0f),
        FinanceDashboardBreakdownItem("Money Borrowed", "₹ 0.00", 0f)
    )
)

data class FinanceDashboardBreakdownItem(
    val title: String,
    val amount: String,
    /** Fraction of the corresponding assets or liabilities total, between 0 and 1. */
    val progress: Float
)

enum class FinanceManagerModule(
    val title: String,
    val subtitle: String,
    val icon: ImageVector
) {
    BANK_ACCOUNTS("Bank Accounts", "Balances & transactions", Icons.Outlined.AccountBalance),
    CREDIT_CARDS("Credit Cards", "Outstanding & due dates", Icons.Outlined.CreditCard),
    FIXED_DEPOSITS("Fixed Deposits", "Deposits & maturity", Icons.Outlined.Savings),
    SHARE_MARKET("Share Market", "Portfolio & investments", Icons.Outlined.ShowChart),
    LENDING_BORROWING("Lending & Borrowing", "Receivables & payables", Icons.Outlined.Handshake),
    TRANSFERS("Transfers", "Account movements", Icons.Outlined.SwapHoriz),
    INCOME_EXPENSE("Income & Expense", "Cash flow management", Icons.Outlined.ReceiptLong),
    REPORTS("Reports", "Financial summaries", Icons.Outlined.Assessment)
}

@Composable
fun FinanceManagerDashboardV1Screen(
    onBack: () -> Unit,
    onOpenModule: (FinanceManagerModule) -> Unit,
    uiState: FinanceManagerDashboardUiState = FinanceManagerDashboardUiState()
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        VaultCompactHeader(
            title = "Finance Manager",
            subtitle = "Personal & Household Finance",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            NetWorthCard(uiState)
            CashFlowSection(uiState)
            AssetsAndLiabilitiesCard(uiState)
            FinanceModulesSection(onOpenModule)
            QuickActionsSection(onOpenModule)
        }
    }
}

@Composable
private fun NetWorthCard(state: FinanceManagerDashboardUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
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
                Text(
                    text = "NET WORTH",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "INR",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = state.netWorth,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Total Assets − Total Liabilities",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryAmount(
                    title = "Total Assets",
                    amount = state.totalAssets,
                    amountColor = Color(0xFF279B78),
                    modifier = Modifier.weight(1f)
                )
                SummaryAmount(
                    title = "Total Liabilities",
                    amount = state.totalLiabilities,
                    amountColor = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SummaryAmount(
    title: String,
    amount: String,
    amountColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = amount,
            style = MaterialTheme.typography.titleMedium,
            color = amountColor,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun CashFlowSection(state: FinanceManagerDashboardUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Monthly Cash Flow",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CashFlowAmountCard(
                title = "Income",
                amount = state.monthlyIncome,
                amountColor = Color(0xFF279B78),
                modifier = Modifier.weight(1f)
            )
            CashFlowAmountCard(
                title = "Expenses",
                amount = state.monthlyExpenses,
                amountColor = MaterialTheme.colorScheme.error,
                modifier = Modifier.weight(1f)
            )
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Net Savings",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = state.monthlyNetSavings,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF279B78),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Income minus expenses · This month",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CashFlowAmountCard(
    title: String,
    amount: String,
    amountColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = amount,
                style = MaterialTheme.typography.titleMedium,
                color = amountColor,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "This month",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AssetsAndLiabilitiesCard(state: FinanceManagerDashboardUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Assets & Liabilities",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                state.assets.forEach { item ->
                    FinanceBreakdownRow(item)
                }
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
                state.liabilities.forEach { item ->
                    FinanceBreakdownRow(item)
                }
            }
        }
    }
}

@Composable
private fun FinanceBreakdownRow(item: FinanceDashboardBreakdownItem) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = item.amount,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .background(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(50)
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(item.progress.coerceIn(0f, 1f))
                    .height(8.dp)
                    .background(
                        color = Color(0xFF279B78),
                        shape = RoundedCornerShape(50)
                    )
            )
        }
    }
}

@Composable
private fun FinanceModulesSection(onOpenModule: (FinanceManagerModule) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Finance Modules",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
        val modules = FinanceManagerModule.values().toList()
        modules.chunked(2).forEach { rowModules ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rowModules.forEach { module ->
                    FinanceModuleTile(
                        module = module,
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenModule(module) }
                    )
                }
                if (rowModules.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun FinanceModuleTile(
    module: FinanceManagerModule,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(112.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(13.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            androidx.compose.material3.Icon(
                imageVector = module.icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = module.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = module.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun QuickActionsSection(onOpenModule: (FinanceManagerModule) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Quick Actions",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
        val actions = listOf(
            FinanceManagerModule.INCOME_EXPENSE,
            FinanceManagerModule.INCOME_EXPENSE,
            FinanceManagerModule.TRANSFERS,
            FinanceManagerModule.REPORTS
        )
        val labels = listOf("Add Income", "Add Expense", "Transfer", "Reports")
        actions.chunked(2).forEachIndexed { rowIndex, rowActions ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rowActions.forEachIndexed { index, module ->
                    val actionIndex = rowIndex * 2 + index
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clickable { onOpenModule(module) },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = labels[actionIndex],
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}
