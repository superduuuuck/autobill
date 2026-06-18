package com.example.autobill.data.model

enum class PaymentType(val displayName: String) {
    WECHAT_PAY("微信支付"),
    ALIPAY("支付宝"),
    BANK_CARD("银行卡")
}

enum class TransactionType {
    EXPENSE, INCOME
}

data class Account(
    val id: Long = 0,
    val name: String,
    val paymentType: PaymentType,
    val currentBalance: Double,
    val createdAt: Long = System.currentTimeMillis()
)

data class Transaction(
    val id: Long = 0,
    val accountId: Long,
    val type: TransactionType,
    val amount: Double,
    val merchant: String? = null,
    val notificationId: String,
    val createdAt: Long = System.currentTimeMillis()
)
