package com.example.autobill.notification.parser

import android.service.notification.StatusBarNotification
import com.example.autobill.data.model.PaymentType
import com.example.autobill.data.model.TransactionType

class WeChatPayParser : NotificationParser {

    override fun matches(sbn: StatusBarNotification): Boolean {
        if (sbn.packageName != WECHAT_PACKAGE) return false
        return (sbn.notification.extras.getCharSequence("android.title")?.toString() ?: "").contains("微信支付")
    }

    override fun parse(sbn: StatusBarNotification): PaymentNotification? {
        val extras = sbn.notification.extras
        val fullText = listOf(
            extras.getCharSequence("android.title"),
            extras.getCharSequence("android.text"),
            extras.getCharSequence("android.bigText"),
            extras.getCharSequence("android.summaryText")
        ).filterNotNull().joinToString(" ") { it.toString() }

        if (fullText.isBlank()) return null

        val amount = AMOUNT_REGEX.find(fullText)?.groupValues?.get(1)?.toDoubleOrNull() ?: return null

        val isIncome = INCOME_KEYWORDS.any { fullText.contains(it) }
        val transactionType = if (isIncome) TransactionType.INCOME else TransactionType.EXPENSE

        val merchant = MERCHANT_REGEX.find(fullText)?.groupValues?.get(1)?.trim()
        val dedupKey = "${sbn.packageName}_${sbn.postTime}_${amount}_${merchant ?: ""}"

        return PaymentNotification(sbn.packageName, PaymentType.WECHAT_PAY, transactionType, amount, merchant, dedupKey)
    }

    companion object {
        private const val WECHAT_PACKAGE = "com.tencent.mm"
        private val AMOUNT_REGEX = Regex("[¥￥]\\s*(\\d+(?:\\.\\d{1,2})?)")
        private val EXPENSE_KEYWORDS = listOf("支付", "消费", "付款")
        private val INCOME_KEYWORDS = listOf("收款", "到账", "入账", "转账")
        private val MERCHANT_REGEX = Regex("(?:商户[：:]|在|付款给)\\s*(\\S+)")
    }
}
