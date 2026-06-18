package com.example.autobill.ui.screen.addaccount

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.autobill.data.model.PaymentType
import com.example.autobill.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AddAccountUiState(
    val name: String = "",
    val paymentType: PaymentType = PaymentType.WECHAT_PAY,
    val balance: String = "",
    val saved: Boolean = false
)

class AddAccountViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = AppRepository.getInstance(app)
    private val _state = MutableStateFlow(AddAccountUiState())
    val state: StateFlow<AddAccountUiState> = _state.asStateFlow()

    fun updateName(n: String) { _state.value = _state.value.copy(name = n) }
    fun updateType(t: PaymentType) { _state.value = _state.value.copy(paymentType = t) }
    fun updateBalance(b: String) { _state.value = _state.value.copy(balance = b) }

    fun save() {
        val s = _state.value
        if (s.name.isBlank()) return
        val bal = s.balance.toDoubleOrNull() ?: 0.0
        viewModelScope.launch {
            repo.insertAccount(s.name.trim(), s.paymentType, bal)
            _state.value = _state.value.copy(saved = true)
        }
    }
}
