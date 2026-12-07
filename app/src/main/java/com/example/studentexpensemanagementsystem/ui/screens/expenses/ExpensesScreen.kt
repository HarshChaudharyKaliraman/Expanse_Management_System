package com.example.studentexpensemanagementsystem.ui.screens.expenses

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.studentexpensemanagementsystem.data.entity.CategoryType
import com.example.studentexpensemanagementsystem.data.entity.ExpenseEntity
import com.example.studentexpensemanagementsystem.domain.TransactionRecord
import com.example.studentexpensemanagementsystem.ui.components.ConfirmActionDialog
import com.example.studentexpensemanagementsystem.ui.components.EmptyStateCard
import com.example.studentexpensemanagementsystem.ui.components.ExpenseFormDialog
import com.example.studentexpensemanagementsystem.ui.components.ScreenTopHeader
import com.example.studentexpensemanagementsystem.ui.components.TransactionRecordCard
import com.example.studentexpensemanagementsystem.ui.components.expenseAccentColor
import com.example.studentexpensemanagementsystem.ui.components.expenseContainerColor
import com.example.studentexpensemanagementsystem.util.MoneyUtils
import com.example.studentexpensemanagementsystem.viewmodel.ExpenseUiState

/**
 * Expense Management screen supporting adding, viewing, editing, and deleting expense records.
 */
@Composable
fun ExpensesScreen(
    uiState: ExpenseUiState,
    onSaveExpense: (
        existingExpense: ExpenseEntity?,
        title: String,
        amountText: String,
        category: String,
        dateMillis: Long,
        paymentMethod: String,
        note: String
    ) -> String?,
    onDeleteExpense: (ExpenseEntity) -> Unit,
    onManageCategoriesClick: () -> Unit
) {
    var showFormDialog by remember { mutableStateOf(false) }
    var editingExpense by remember { mutableStateOf<ExpenseEntity?>(null) }
    var deletingExpense by remember { mutableStateOf<ExpenseEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ScreenTopHeader(
                title = "Expenses",
                subtitle = "Track where your money goes.",
                trailingContent = {
                    Button(
                        onClick = {
                            editingExpense = null
                            showFormDialog = true
                        }
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add")
                    }
                }
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = expenseContainerColor())
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Total Expenses",
                            style = MaterialTheme.typography.labelLarge,
                            color = expenseAccentColor()
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = MoneyUtils.formatPaise(uiState.totalExpensePaise, uiState.currencySymbol),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = expenseAccentColor()
                        )
                        Text(
                            text = "${uiState.expenses.size} recorded expense(s)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(onClick = onManageCategoriesClick) {
                        Icon(Icons.Rounded.Category, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Categories")
                    }
                }
            }
        }

        item {
            Text(
                text = "Your Expense Records",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        if (uiState.expenses.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No expense records added yet",
                    message = "Log your food, transport, textbooks, hostel fees, and daily spending to stay within budget.",
                    icon = Icons.Rounded.ShoppingBag,
                    actionLabel = "Add Expense",
                    onActionClick = {
                        editingExpense = null
                        showFormDialog = true
                    }
                )
            }
        } else {
            items(
                items = uiState.expenses,
                key = { it.id }
            ) { expense ->
                val record = TransactionRecord(
                    id = expense.id,
                    title = expense.title,
                    amountPaise = expense.amountPaise,
                    category = expense.category,
                    dateMillis = expense.dateMillis,
                    type = CategoryType.EXPENSE,
                    paymentMethod = expense.paymentMethod,
                    note = expense.note,
                    isSample = expense.isSample,
                    createdAt = expense.createdAt
                )
                TransactionRecordCard(
                    record = record,
                    currencySymbol = uiState.currencySymbol,
                    onClick = {
                        editingExpense = expense
                        showFormDialog = true
                    },
                    onEditClick = {
                        editingExpense = expense
                        showFormDialog = true
                    },
                    onDeleteClick = { deletingExpense = expense }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    if (showFormDialog) {
        ExpenseFormDialog(
            existingExpense = editingExpense,
            categories = uiState.categories,
            currencySymbol = uiState.currencySymbol,
            onSave = { title, amountText, category, dateMillis, paymentMethod, note ->
                onSaveExpense(editingExpense, title, amountText, category, dateMillis, paymentMethod, note)
            },
            onDismiss = {
                showFormDialog = false
                editingExpense = null
            }
        )
    }

    deletingExpense?.let { expense ->
        ConfirmActionDialog(
            title = "Delete Expense",
            message = "Remove \"${expense.title}\" (${MoneyUtils.formatPaise(expense.amountPaise, uiState.currencySymbol)})? Your balance and budgets will update automatically.",
            onConfirm = {
                onDeleteExpense(expense)
                deletingExpense = null
            },
            onDismiss = { deletingExpense = null }
        )
    }
}
