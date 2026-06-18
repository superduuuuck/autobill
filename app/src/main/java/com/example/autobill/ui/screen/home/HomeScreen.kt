package com.example.autobill.ui.screen.home

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.autobill.data.model.Account
import com.example.autobill.data.model.PaymentType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onAddAccount: () -> Unit, viewModel: HomeViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AutoBill 💰") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                actions = {
                    IconButton(onClick = { ctx.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }) {
                        Icon(Icons.Default.Settings, "通知权限")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddAccount) { Icon(Icons.Default.Add, "添加账户") }
        }
    ) { padding ->
        if (state.accounts.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("💸", fontSize = 64.sp)
                    Spacer(Modifier.height(16.dp))
                    Text("还没有账户", style = MaterialTheme.typography.headlineSmall)
                    Text("点击右下角 + 添加微信或支付宝账户", style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("总余额", style = MaterialTheme.typography.labelLarge)
                            Text("¥ %.2f".format(state.totalBalance), fontSize = 36.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                items(state.accounts, key = { it.id }) { account -> AccountCard(account) }
            }
        }
    }
}

@Composable
fun AccountCard(account: Account) {
    val (icon, color) = when (account.paymentType) {
        PaymentType.WECHAT_PAY -> "💬" to Color(0xFF07C160)
        PaymentType.ALIPAY -> "🔵" to Color(0xFF1677FF)
        PaymentType.BANK_CARD -> "🏦" to Color(0xFFF5A623)
    }
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))) {
        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(icon, fontSize = 28.sp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(account.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(account.paymentType.displayName, style = MaterialTheme.typography.bodySmall)
                }
            }
            Text("¥ %.2f".format(account.currentBalance), fontSize = 20.sp, fontWeight = FontWeight.Bold,
                color = if (account.currentBalance >= 0) Color(0xFF2E7D32) else Color(0xFFC62828))
        }
    }
}
