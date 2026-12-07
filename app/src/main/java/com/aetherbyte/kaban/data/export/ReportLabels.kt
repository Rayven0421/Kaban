package com.aetherbyte.kaban.data.export

import com.aetherbyte.kaban.domain.model.TransactionType

object ReportLabels {
    fun typeLabel(type: TransactionType): String = when (type) {
        TransactionType.INCOME -> "Income"
        TransactionType.EXPENSE -> "Expense"
        TransactionType.SAVINGS_DEPOSIT -> "Savings deposit"
        TransactionType.SAVINGS_WITHDRAWAL -> "Savings withdrawal"
    }

    val CSV_HEADERS = listOf("Date", "Type", "Category", "Goal", "Description", "Note", "Amount")

    const val SHEET_SUMMARY = "Summary"
    const val SHEET_BY_CATEGORY = "By category"
    const val SHEET_TRANSACTIONS = "Transactions"

    const val SUMMARY_PERIOD_START = "Period start"
    const val SUMMARY_PERIOD_END = "Period end"
    const val SUMMARY_CURRENCY = "Currency"
    const val SUMMARY_GENERATED_ON = "Generated on"
    const val SUMMARY_INCOME = "Income"
    const val SUMMARY_EXPENSE = "Expense"
    const val SUMMARY_NET_SAVINGS = "Net savings"
    const val SUMMARY_NET_CASH_FLOW = "Net cash flow"
    const val SUMMARY_TRANSACTIONS = "Transactions"

    const val CATEGORY_HEADER_CATEGORY = "Category"
    const val CATEGORY_HEADER_AMOUNT = "Amount"
    const val CATEGORY_HEADER_SHARE = "Share of expenses"

    const val PDF_TITLE = "Kaban report"
    val PDF_HEADERS = listOf("Date", "Type", "Category / Goal", "Description", "Amount")
}
