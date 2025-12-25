package com.finapp.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finapp.data.Transaction
import com.finapp.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val monthlyIntentRepository: com.finapp.data.repository.MonthlyIntentRepository
) : ViewModel() {
    
    // Only load 50 recent transactions for Home
    val transactions: StateFlow<List<Transaction>> = transactionRepository.getRecentTransactions()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _monthlyIntent = kotlinx.coroutines.flow.MutableStateFlow<com.finapp.data.MonthlyIntent?>(null)
    val monthlyIntent = _monthlyIntent.asStateFlow()

    private val _spentThisMonth = kotlinx.coroutines.flow.MutableStateFlow(0.0)
    val spentThisMonth = _spentThisMonth.asStateFlow()

    // Expose feedback directly from repository
    val feedback = transactionRepository.feedback

    private val _selectedTransaction = kotlinx.coroutines.flow.MutableStateFlow<Transaction?>(null)
    val selectedTransaction = _selectedTransaction.asStateFlow()

    init {
        loadIntent()
        monitorStats()
    }

    private fun loadIntent() {
        viewModelScope.launch {
            _monthlyIntent.value = monthlyIntentRepository.getCurrentIntent()
        }
    }
    
    // Recalculate stats whenever transactions change
    private fun monitorStats() {
        viewModelScope.launch {
            transactions.collect {
                // When transactions change, update the spend stats
                _spentThisMonth.value = transactionRepository.totalSpentThisMonth()
            }
        }
    }

    fun saveIntent(intent: com.finapp.data.MonthlyIntent) {
        viewModelScope.launch {
            monthlyIntentRepository.saveIntent(intent)
            _monthlyIntent.value = intent
        }
    }

    fun onTransactionSelected(transaction: Transaction) {
        _selectedTransaction.value = transaction
    }

    fun dismissSheet() {
        _selectedTransaction.value = null
    }

    fun updateCategory(transaction: Transaction, category: com.finapp.domain.Category) {
        viewModelScope.launch {
            transactionRepository.updateTransactionCategory(transaction.id, category)
            transactionRepository.saveUserOverride(transaction.merchant ?: "", category)
            dismissSheet()
        }
    }
}
