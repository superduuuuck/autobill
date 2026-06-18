package com.example.autobill.ui.screen.addaccount

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.autobill.data.model.PaymentType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAccountScreen(onDone: () -> Unit, viewModel: AddAccountViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.saved) { if (state.saved) onDone() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("添加账户") },
                navigationIcon = { IconButton(onClick = onDone) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            OutlinedTextField(value = state.name, onValueChange = viewModel::updateName, label = { Text("账户名称") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(Modifier.height(16.dp))
            Text("支付类型", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            PaymentType.entries.filter { it != PaymentType.BANK_CARD }.forEach { type ->
                val sel = state.paymentType == type
                Card(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp).selectable(selected = sel, onClick = { viewModel.updateType(type) }, role = Role.RadioButton),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = sel, onClick = null)
                        Spacer(Modifier.width(8.dp))
                        Text("${type.displayName}  ${if (type == PaymentType.WECHAT_PAY) "💬" else "🔵"}", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(value = state.balance, onValueChange = viewModel::updateBalance, label = { Text("当前余额") }, prefix = { Text("¥ ") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(Modifier.height(24.dp))
            Button(onClick = viewModel::save, modifier = Modifier.fillMaxWidth(), enabled = state.name.isNotBlank() && state.balance.toDoubleOrNull() != null, shape = RoundedCornerShape(12.dp)) {
                Text("保存", modifier = Modifier.padding(vertical = 4.dp))
            }
        }
    }
}
