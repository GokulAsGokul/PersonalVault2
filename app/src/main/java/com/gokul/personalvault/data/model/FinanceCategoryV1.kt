package com.gokul.personalvault.data.model

import com.google.firebase.Timestamp

enum class FinanceCategoryTypeV1 { INCOME, EXPENSE }

data class FinanceCategoryV1(
    val id: String = "",
    val type: FinanceCategoryTypeV1,
    val name: String,
    val nameLower: String = name.trim().lowercase(),
    val isSystem: Boolean = false,
    val isActive: Boolean = true,
    val createdByUid: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

data class FinanceSubcategoryV1(
    val id: String = "",
    val categoryId: String,
    val name: String,
    val nameLower: String = name.trim().lowercase(),
    val isSystem: Boolean = false,
    val isActive: Boolean = true,
    val createdByUid: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

/** Initial built-in catalogue. Custom categories are stored separately per vault. */
object FinanceDefaultCategoriesV1 {
    val income: Map<String, List<String>> = linkedMapOf(
        "Salary" to listOf("Monthly salary", "Bonus", "Allowance"),
        "Business Income" to listOf("Business receipts", "Freelance"),
        "Interest" to listOf("Savings interest", "Deposit interest"),
        "Rental Income" to listOf("House rent", "Commercial rent"),
        "Investment Income" to listOf("Dividend", "Other returns"),
        "Refund" to listOf("Purchase refund", "Other refund"),
        "Other Income" to listOf("Miscellaneous")
    )

    val expense: Map<String, List<String>> = linkedMapOf(
        "Food & Dining" to listOf("Groceries", "Restaurants"),
        "Transportation" to listOf("Fuel", "Taxi", "Public transport"),
        "Shopping" to listOf("Clothing", "Electronics"),
        "Housing" to listOf("Rent", "Maintenance"),
        "Utilities" to listOf("Electricity", "Water", "Internet"),
        "Healthcare" to listOf("Medical", "Pharmacy"),
        "Travel" to listOf("Flights", "Hotels"),
        "Education" to listOf("Fees", "Books"),
        "Entertainment" to listOf("Movies", "Subscriptions"),
        "Family" to listOf("Household", "Personal"),
        "Vehicle" to listOf("Fuel", "Insurance", "Service"),
        "Financial Charges" to listOf("Bank charges", "Other fees"),
        "Other Expense" to listOf("Miscellaneous")
    )
}
