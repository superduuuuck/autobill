package com.example.autobill.notification

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.example.autobill.data.model.PaymentType
import com.example.autobill.data.model.Transaction
import com.example.autobill.data.model.TransactionType
import com.example.autobill.data.repository.AppRepository
import com.example.autobill.notification.parser.AlipayParser
import com.example.autobill.notification.parser.CompositeNotificationParser
import com.example.autobill.notification.parser.WeChatPayParser
import kotlinx.coroutines.*

class PaymentNotificationService : NotificationListenerService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val parser = CompositeNotificationParser(listOf(WeChatPayParser(), AlipayParser()))
    private lateinit var repo: AppRepository

    override fun onCreate() {
        super.onCreate()
        repo = AppRepository.getInstance(this)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        if (sbn == null || !parser.matches(sbn)) return

        scope.launch {
            try {
                val parsed = parser.parse(sbn) ?: return@launch
                val accounts = repo.getAllAccounts()
                val account = accounts.firstOrNull { it.paymentType == parsed.paymentType } ?: return@launch

                val tx = Transaction(
                    accountId = account.id,
                    type = parsed.transactionType,
                    amount = parsed.amount ?: return@launch,
                    merchant = parsed.merchant,
                    notificationId = parsed.dedupKey
                )

                val result = repo.insertTransaction(tx)
                if (result != -1L) {
                    val delta = when (parsed.transactionType) {
                        TransactionType.EXPENSE -> -parsed.amount!!
                        TransactionType.INCOME -> parsed.amount!!
                    }
                    repo.updateBalance(account.id, delta)
                    Log.d(TAG, "记账成功: ${parsed.paymentType} ¥${parsed.amount}")
                } else {
                    Log.d(TAG, "重复通知,已跳过")
                }
            } catch (e: Exception) {
                Log.e(TAG, "处理通知出错", e)
            }
        }
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        requestRebind(android.content.ComponentName(this, PaymentNotificationService::class.java))
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }

    companion object {
        private const val TAG = "AutoBill"
    }
}
