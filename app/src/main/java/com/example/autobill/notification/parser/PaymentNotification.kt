package com.example.autobill.notification.parser

import com.example.autobill.data.model.PaymentType
import com.example.autobill.data.model.TransactionType

data class PaymentNotification(
    val packageName: String,
    val paymentType: PaymentType,
    val transactionType: TransactionType,
    val amount: Double?,
    val merchant: String?,
    val dedupKey: String
)
