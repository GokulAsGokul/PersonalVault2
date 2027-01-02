package com.gokul.personalvault.finance

import com.gokul.personalvault.data.model.FinanceCountryV1
import com.gokul.personalvault.data.model.FinancePaymentModeV1
import com.gokul.personalvault.data.model.FinanceTransactionTypeV1
import com.gokul.personalvault.domain.finance.FinanceTransactionDraftV1
import com.gokul.personalvault.domain.finance.FinanceTransactionValidatorV1
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FinanceTransactionValidatorV1Test {
    @Test
    fun rejectsZeroAndNegativeAmounts() {
        listOf("0", "-1").forEach { amount ->
            val errors = FinanceTransactionValidatorV1.validate(validDraft(amount = amount))
            assertTrue(errors.any { it.contains("amount", ignoreCase = true) })
        }
    }

    @Test
    fun enforcesCurrencyDecimalScale() {
        val inr = FinanceTransactionValidatorV1.validate(validDraft(amount = "10.123"))
        val omr = FinanceTransactionValidatorV1.validate(
            validDraft(amount = "10.123", country = FinanceCountryV1.OMAN)
        )
        assertTrue(inr.any { it.contains("decimal places") })
        assertTrue(omr.none { it.contains("decimal places") })
    }

    @Test
    fun creditCardIsExpenseOnlyAndRequiresRegisteredCard() {
        val income = validDraft(
            type = FinanceTransactionTypeV1.INCOME,
            mode = FinancePaymentModeV1.CREDIT_CARD,
            accountId = null,
            creditCardId = "card-1"
        )
        val missingCard = validDraft(
            mode = FinancePaymentModeV1.CREDIT_CARD,
            accountId = null
        )
        assertTrue(FinanceTransactionValidatorV1.validate(income).any { it.contains("income", true) })
        assertTrue(FinanceTransactionValidatorV1.validate(missingCard).any { it.contains("credit card", true) })
    }

    @Test
    fun convertsOmanAmountToInrUsingStoredRate() {
        assertEquals("5625.00", FinanceTransactionValidatorV1.toInrAmount("25.000", "225"))
    }

    private fun validDraft(
        amount: String = "100",
        country: FinanceCountryV1 = FinanceCountryV1.INDIA,
        type: FinanceTransactionTypeV1 = FinanceTransactionTypeV1.EXPENSE,
        mode: FinancePaymentModeV1 = FinancePaymentModeV1.UPI,
        accountId: String? = "account-1",
        creditCardId: String? = null
    ) = FinanceTransactionDraftV1(
        type = type,
        country = country,
        amount = amount,
        paymentMode = mode,
        categoryId = "category-1",
        accountId = accountId,
        creditCardId = creditCardId
    )
}
