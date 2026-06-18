package com.example.autobill.notification.parser

import android.service.notification.StatusBarNotification
import com.example.autobill.data.model.PaymentType
import com.example.autobill.data.model.TransactionType

class AlipayParser : NotificationParser {

    override fun matches(sbn: StatusBarNotification): Boolean {
        if (sbn.packageName != ALIPAY_PACKAGE) return false
        return (sbn.notification.extras.getCharSequence("android.title")?.toString() ?: "").contains("支付宝")
    }

    override fun parse(sbn: StatusBarNotification): PaymentNotification? {
        val extras = sbn.notification.extras
        val fullText = listOf(
            extras.getCharSequence("android.title"),
            extras.getCharSequence("android.text"),
            extras.getCharSequence("android.bigText")
        ).filterNotNull().joinToString(" ") { it.toString() }

        if (fullText.isBlank()) return null

        val amount = AMOUNT_REGEX.find(fullText)?.groupValues?.get(1)?.toDoubleOrNull() ?: return null

        val isIncome = INCOME_KEYWORDS.any { fullText.contains(it) }
        val transactionType = if (isIncome) TransactionType.INCOME else TransactionType.EXPENSE

        val merchant = MERCHANT_REGEX.find(fullText)?.groupValues?.get(1)?.trim()
        val dedupKey = "${sbn.packageName}_${sbn.postTime}_${amount}_${merchant ?: ""}"

        return PaymentNotification(sbn.packageName, PaymentType.ALIPAY, transactionType, amount, merchant, dedupKey)
    }

    companion object {
        private const val ALIPAY_PACKAGE = "com.eg.android.AlipayGphone"
        private val AMOUNT_REGEX = Regex("[¥￥]\\s*(\\d+(?:\\.\\d{1,2})?)")
        private val EXPENSE_KEYWORDS = listOf("支付", "付款成功", "消费", "扣除")
        private val INCOME_KEYWORDS = listOf("收款", "到账")
        private val MERCHANT_REGEX = Regex("(?:交易商户[：:]|商户[：:])\\s*(\\S+)")
    }
}
