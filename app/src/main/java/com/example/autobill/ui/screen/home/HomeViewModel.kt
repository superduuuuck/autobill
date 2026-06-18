package com.example.autobill.ui.screen.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.autobill.data.model.Account
import com.example.autobill.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(val accounts: List<Account> = emptyList(), val totalBalance: Double = 0.0)

class HomeViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = AppRepository.getInstance(app)
    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            val accounts = repo.getAllAccounts()
            _state.value = HomeUiState(
                accounts = accounts,
                totalBalance = accounts.sumOf { it.currentBalance }
            )
        }
    }
}
