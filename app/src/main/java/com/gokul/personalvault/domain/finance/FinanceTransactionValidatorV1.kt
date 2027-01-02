package com.gokul.personalvault.domain.finance

import com.gokul.personalvault.data.model.FinanceCountryV1
import com.gokul.personalvault.data.model.FinancePaymentModeV1
import com.gokul.personalvault.data.model.FinanceTransactionTypeV1
import java.math.BigDecimal
import java.math.RoundingMode

data class FinanceTransactionDraftV1(
    val type: FinanceTransactionTypeV1,
    val country: FinanceCountryV1,
    val amount: String,
    val paymentMode: FinancePaymentModeV1,
    val categoryId: String,
    val accountId: String? = null,
    val creditCardId: String? = null,
    val originalTransactionId: String? = null
)

object FinanceTransactionValidatorV1 {
    fun validate(draft: FinanceTransactionDraftV1): List<String> {
        val errors = mutableListOf<String>()
        val amount = draft.amount.toBigDecimalOrNull()

        if (amount == null || amount <= BigDecimal.ZERO) {
            errors += "Enter an amount greater than zero."
        } else if (amount.scale().coerceAtLeast(0) > draft.country.decimalScale) {
            errors += "The amount supports up to ${draft.country.decimalScale} decimal places."
        }

        if (draft.categoryId.isBlank()) errors += "Select a category."

        val usesCreditCard = draft.paymentMode == FinancePaymentModeV1.CREDIT_CARD
        if (usesCreditCard) {
            if (draft.type != FinanceTransactionTypeV1.EXPENSE) {
                errors += "A credit card cannot be used as an income receiving source."
            }
            if (draft.creditCardId.isNullOrBlank()) {
                errors += "Select a registered credit card."
            }
            if (!draft.accountId.isNullOrBlank()) {
                errors += "A credit-card transaction cannot also select a bank account."
            }
        } else if (draft.accountId.isNullOrBlank()) {
            errors += "Select an eligible account for this payment mode."
        }

        if (usesCreditCard && draft.originalTransactionId != null) {
            errors += "A credit-card purchase cannot be saved as a refund."
        }

        return errors
    }

    fun toInrAmount(amount: String, exchangeRateToInr: String): String {
        val nativeAmount = amount.toBigDecimalOrNull()
            ?: throw IllegalArgumentException("Amount is invalid.")
        val rate = exchangeRateToInr.toBigDecimalOrNull()
            ?: throw IllegalArgumentException("Exchange rate is invalid.")
        require(nativeAmount > BigDecimal.ZERO) { "Amount must be greater than zero." }
        require(rate > BigDecimal.ZERO) { "Exchange rate must be greater than zero." }
        return nativeAmount.multiply(rate).setScale(2, RoundingMode.HALF_UP).toPlainString()
    }
}
