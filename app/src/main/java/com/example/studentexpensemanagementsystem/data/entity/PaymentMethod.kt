package com.example.studentexpensemanagementsystem.data.entity

/**
 * Supported payment methods for expense transactions.
 */
enum class PaymentMethod(val label: String) {
    CASH("Cash"),
    UPI("UPI"),
    DEBIT_CARD("Debit Card"),
    CREDIT_CARD("Credit Card"),
    BANK_TRANSFER("Bank Transfer"),
    OTHER("Other")
}
