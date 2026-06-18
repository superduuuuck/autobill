package com.example.autobill.notification.parser

import android.service.notification.StatusBarNotification

interface NotificationParser {
    fun matches(sbn: StatusBarNotification): Boolean
    fun parse(sbn: StatusBarNotification): PaymentNotification?
}

class CompositeNotificationParser(private val parsers: List<NotificationParser>) : NotificationParser {
    override fun matches(sbn: StatusBarNotification) = parsers.any { it.matches(sbn) }
    override fun parse(sbn: StatusBarNotification): PaymentNotification? {
        for (p in parsers) if (p.matches(sbn)) return p.parse(sbn)
        return null
    }
}
