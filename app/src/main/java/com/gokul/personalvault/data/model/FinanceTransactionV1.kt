package com.gokul.personalvault.data.model

import com.google.firebase.Timestamp

enum class FinanceTransactionTypeV1 { INCOME, EXPENSE }
enum class FinanceCountryV1(val currencyCode: String, val decimalScale: Int) {
    INDIA("INR", 2),
    OMAN("OMR", 3)
}
enum class FinancePaymentModeV1 {
    CASH, BANK_TRANSFER, UPI, DEBIT_CARD, CREDIT_CARD, OTHER
}

/**
 * Finance transaction record contract for Income & Expense V1.
 *
 * Amounts are stored as decimal strings to avoid binary floating-point
 * rounding in financial calculations. The applied exchange rate is retained
 * with the transaction so historical INR reporting never depends on a
 * subsequently changed live rate.
 */
data class FinanceTransactionV1(
    val id: String = "",
    val type: FinanceTransactionTypeV1,
    val country: FinanceCountryV1,
    val amount: String,
    val currencyCode: String = country.currencyCode,
    val exchangeRateToInr: String = "1",
    val inrAmount: String,
    val categoryId: String,
    val subcategoryId: String? = null,
    val paymentMode: FinancePaymentModeV1,
    val accountId: String? = null,
    val creditCardId: String? = null,
    val transactionDate: Timestamp,
    val description: String = "",
    val notes: String = "",
    val originalTransactionId: String? = null,
    val createdByUid: String = "",
    val createdAt: Timestamp? = null,
    val updatedByUid: String = "",
    val updatedAt: Timestamp? = null
) {
    fun toFirestoreMap(): Map<String, Any?> = mapOf(
        "schemaVersion" to 1,
        "type" to type.name,
        "country" to country.name,
        "amount" to amount,
        "currencyCode" to currencyCode,
        "exchangeRateToInr" to exchangeRateToInr,
        "inrAmount" to inrAmount,
        "categoryId" to categoryId,
        "subcategoryId" to subcategoryId,
        "paymentMode" to paymentMode.name,
        "accountId" to accountId,
        "creditCardId" to creditCardId,
        "transactionDate" to transactionDate,
        "description" to description,
        "notes" to notes,
        "originalTransactionId" to originalTransactionId,
        "createdByUid" to createdByUid,
        "createdAt" to createdAt,
        "updatedByUid" to updatedByUid,
        "updatedAt" to updatedAt
    )
}
