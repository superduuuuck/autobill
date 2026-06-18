package com.example.autobill.data.repository

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.example.autobill.data.db.DatabaseHelper
import com.example.autobill.data.model.*

class AppRepository(context: Context) {
    private val db: SQLiteDatabase = DatabaseHelper(context).writableDatabase

    // Accounts
    fun getAllAccounts(): List<Account> {
        val list = mutableListOf<Account>()
        db.rawQuery("SELECT * FROM accounts ORDER BY created_at DESC", null).use { cursor ->
            while (cursor.moveToNext()) {
                list.add(Account(
                    id = cursor.getLong(0),
                    name = cursor.getString(1),
                    paymentType = PaymentType.valueOf(cursor.getString(2)),
                    currentBalance = cursor.getDouble(3),
                    createdAt = cursor.getLong(4)
                ))
            }
        }
        return list
    }

    fun insertAccount(name: String, paymentType: PaymentType, balance: Double): Long {
        val cv = ContentValues().apply {
            put("name", name)
            put("payment_type", paymentType.name)
            put("current_balance", balance)
            put("created_at", System.currentTimeMillis())
        }
        return db.insert("accounts", null, cv)
    }

    fun updateBalance(accountId: Long, delta: Double) {
        db.execSQL("UPDATE accounts SET current_balance = current_balance + ? WHERE id = ?",
            arrayOf(delta, accountId))
    }

    fun deleteAccount(id: Long) = db.delete("accounts", "id = ?", arrayOf(id.toString()))

    // Transactions
    fun insertTransaction(tx: Transaction): Long {
        val cv = ContentValues().apply {
            put("account_id", tx.accountId)
            put("type", tx.type.name)
            put("amount", tx.amount)
            put("merchant", tx.merchant)
            put("notification_id", tx.notificationId)
            put("created_at", tx.createdAt)
        }
        return db.insertWithOnConflict("transactions", null, cv, SQLiteDatabase.CONFLICT_IGNORE)
    }

    companion object {
        @Volatile private var instance: AppRepository? = null
        fun getInstance(context: Context): AppRepository {
            return instance ?: synchronized(this) {
                instance ?: AppRepository(context.applicationContext).also { instance = it }
            }
        }
    }
}
