package com.example.pbd.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pbd.data.model.Transaction
import com.example.pbd.data.model.TransactionCategory
import com.example.pbd.data.model.TransactionType
import com.example.pbd.data.repository.FinanceRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

data class SubCategoryBreakdown(
    val subCategoryName: String,
    val totalAmount: Double,
    val percentageOfGroup: Int,
    val transactions: List<Transaction>
)

data class SpendingBreakdownUiState(
    val isLoading: Boolean = true,
    val totalExpenses: Double = 0.0,
    val fixedTotal: Double = 0.0,
    val variableTotal: Double = 0.0,
    val fixedPercent: Int = 0,
    val variablePercent: Int = 0,
    val fixedSubCategories: List<SubCategoryBreakdown> = emptyList(),
    val variableSubCategories: List<SubCategoryBreakdown> = emptyList(),
    val error: String? = null
)

class SpendingBreakdownViewModel(
    private val financeRepository: FinanceRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(SpendingBreakdownUiState())
    val uiState: StateFlow<SpendingBreakdownUiState> = _uiState.asStateFlow()

    init {
        loadBreakdown()
    }

    private fun loadBreakdown() {
        viewModelScope.launch {
            val currentUserId = auth.currentUser?.uid ?: ""
            if (currentUserId.isEmpty()) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = "User not authenticated")
                return@launch
            }

            financeRepository.allTransactions.collect { allTransactions ->
                val expenseTransactions = allTransactions.filter { 
                    it.userId == currentUserId && it.type == TransactionType.EXPENSE 
                }

                val totalExpenses = expenseTransactions.sumOf { it.baseAmountLKR }

                // Group transactions into fixed (committed) and variable (discretionary)
                val fixedTxs = expenseTransactions.filter {
                    it.category == TransactionCategory.COMMITTED ||
                    it.subCategory.lowercase(Locale.getDefault()) in setOf("home", "bills", "health")
                }
                val variableTxs = expenseTransactions.filter {
                    it !in fixedTxs
                }

                val fixedTotal = fixedTxs.sumOf { it.baseAmountLKR }
                val variableTotal = variableTxs.sumOf { it.baseAmountLKR }

                val fixedPercent = if (totalExpenses > 0) (fixedTotal / totalExpenses * 100).toInt() else 50
                val variablePercent = if (totalExpenses > 0) 100 - fixedPercent else 50

                // Generate subcategory breakdown for Fixed
                val fixedBreakdown = fixedTxs
                    .groupBy { it.subCategory.ifEmpty { "Other" } }
                    .map { (subCat, txs) ->
                        val subTotal = txs.sumOf { it.baseAmountLKR }
                        val pct = if (fixedTotal > 0) (subTotal / fixedTotal * 100).toInt() else 0
                        SubCategoryBreakdown(
                            subCategoryName = subCat,
                            totalAmount = subTotal,
                            percentageOfGroup = pct,
                            transactions = txs.sortedByDescending { it.timestamp }
                        )
                    }
                    .sortedByDescending { it.totalAmount }

                // Generate subcategory breakdown for Variable
                val variableBreakdown = variableTxs
                    .groupBy { it.subCategory.ifEmpty { "Other" } }
                    .map { (subCat, txs) ->
                        val subTotal = txs.sumOf { it.baseAmountLKR }
                        val pct = if (variableTotal > 0) (subTotal / variableTotal * 100).toInt() else 0
                        SubCategoryBreakdown(
                            subCategoryName = subCat,
                            totalAmount = subTotal,
                            percentageOfGroup = pct,
                            transactions = txs.sortedByDescending { it.timestamp }
                        )
                    }
                    .sortedByDescending { it.totalAmount }

                _uiState.value = SpendingBreakdownUiState(
                    isLoading = false,
                    totalExpenses = totalExpenses,
                    fixedTotal = fixedTotal,
                    variableTotal = variableTotal,
                    fixedPercent = fixedPercent,
                    variablePercent = variablePercent,
                    fixedSubCategories = fixedBreakdown,
                    variableSubCategories = variableBreakdown,
                    error = null
                )
            }
        }
    }
}
