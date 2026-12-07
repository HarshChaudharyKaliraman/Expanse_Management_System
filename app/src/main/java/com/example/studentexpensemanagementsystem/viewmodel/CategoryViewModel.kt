package com.example.studentexpensemanagementsystem.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentexpensemanagementsystem.data.entity.CategoryEntity
import com.example.studentexpensemanagementsystem.data.entity.CategoryType
import com.example.studentexpensemanagementsystem.data.repository.CategoryActionResult
import com.example.studentexpensemanagementsystem.data.repository.FinanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CategoryUiState(
    val incomeCategories: List<CategoryEntity> = emptyList(),
    val expenseCategories: List<CategoryEntity> = emptyList(),
    val feedbackMessage: String? = null,
    val categoryPendingReassign: CategoryEntity? = null,
    val pendingReassignCount: Int = 0
)

/**
 * ViewModel for managing default and custom income/expense categories safely.
 */
class CategoryViewModel(
    private val financeRepository: FinanceRepository
) : ViewModel() {

    private val feedbackFlow = MutableStateFlow<String?>(null)
    private val pendingReassignFlow = MutableStateFlow<Pair<CategoryEntity, Int>?>(null)

    val uiState: StateFlow<CategoryUiState> = combine(
        financeRepository.observeAllCategories(),
        feedbackFlow,
        pendingReassignFlow
    ) { categories, feedback, pendingReassign ->
        CategoryUiState(
            incomeCategories = categories.filter { it.type == CategoryType.INCOME },
            expenseCategories = categories.filter { it.type == CategoryType.EXPENSE },
            feedbackMessage = feedback,
            categoryPendingReassign = pendingReassign?.first,
            pendingReassignCount = pendingReassign?.second ?: 0
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CategoryUiState()
    )

    fun addCategory(name: String, type: CategoryType, colorHex: Long, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            when (val result = financeRepository.addCategory(name, type, colorHex)) {
                CategoryActionResult.Success -> {
                    feedbackFlow.value = "Category \"$name\" added"
                    onResult(null)
                }
                is CategoryActionResult.Error -> onResult(result.message)
                is CategoryActionResult.InUse -> Unit
            }
        }
    }

    fun renameCategory(category: CategoryEntity, newName: String, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            when (val result = financeRepository.renameCategory(category, newName)) {
                CategoryActionResult.Success -> {
                    feedbackFlow.value = "Category updated"
                    onResult(null)
                }
                is CategoryActionResult.Error -> onResult(result.message)
                is CategoryActionResult.InUse -> Unit
            }
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            when (val result = financeRepository.deleteCategory(category)) {
                CategoryActionResult.Success -> {
                    feedbackFlow.value = "Category \"${category.name}\" deleted"
                }
                is CategoryActionResult.InUse -> {
                    pendingReassignFlow.value = category to result.usageCount
                }
                is CategoryActionResult.Error -> {
                    feedbackFlow.value = result.message
                }
            }
        }
    }

    fun confirmReassignAndDelete() {
        val pending = pendingReassignFlow.value ?: return
        pendingReassignFlow.value = null
        viewModelScope.launch {
            financeRepository.reassignAndDeleteCategory(pending.first, "Other")
            feedbackFlow.value = "Moved ${pending.second} record(s) to \"Other\" and deleted \"${pending.first.name}\""
        }
    }

    fun dismissReassignDialog() {
        pendingReassignFlow.value = null
    }

    fun clearFeedback() {
        feedbackFlow.value = null
    }
}
