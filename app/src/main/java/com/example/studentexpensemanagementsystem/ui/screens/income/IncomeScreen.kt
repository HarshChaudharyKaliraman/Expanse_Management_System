package com.example.studentexpensemanagementsystem.ui.screens.income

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
import androidx.compose.material.icons.rounded.Savings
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
import com.example.studentexpensemanagementsystem.data.entity.IncomeEntity
import com.example.studentexpensemanagementsystem.domain.TransactionRecord
import com.example.studentexpensemanagementsystem.ui.components.ConfirmActionDialog
import com.example.studentexpensemanagementsystem.ui.components.EmptyStateCard
import com.example.studentexpensemanagementsystem.ui.components.IncomeFormDialog
import com.example.studentexpensemanagementsystem.ui.components.ScreenTopHeader
import com.example.studentexpensemanagementsystem.ui.components.TransactionRecordCard
import com.example.studentexpensemanagementsystem.ui.components.incomeAccentColor
import com.example.studentexpensemanagementsystem.ui.components.incomeContainerColor
import com.example.studentexpensemanagementsystem.util.MoneyUtils
import com.example.studentexpensemanagementsystem.viewmodel.IncomeUiState

/**
 * Income Management screen supporting adding, viewing, editing, and deleting income records.
 */
@Composable
fun IncomeScreen(
    uiState: IncomeUiState,
    onSaveIncome: (
        existingIncome: IncomeEntity?,
        title: String,
        amountText: String,
        category: String,
        dateMillis: Long,
        note: String
    ) -> String?,
    onDeleteIncome: (IncomeEntity) -> Unit,
    onManageCategoriesClick: () -> Unit
) {
    var showFormDialog by remember { mutableStateOf(false) }
    var editingIncome by remember { mutableStateOf<IncomeEntity?>(null) }
    var deletingIncome by remember { mutableStateOf<IncomeEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ScreenTopHeader(
                title = "Income",
                subtitle = "Manage the money you receive.",
                trailingContent = {
                    Button(
                        onClick = {
                            editingIncome = null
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
                colors = CardDefaults.cardColors(containerColor = incomeContainerColor())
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
                            text = "Total Income",
                            style = MaterialTheme.typography.labelLarge,
                            color = incomeAccentColor()
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = MoneyUtils.formatPaise(uiState.totalIncomePaise, uiState.currencySymbol),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = incomeAccentColor()
                        )
                        Text(
                            text = "${uiState.incomes.size} recorded source(s)",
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
                text = "Your Income Records",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        if (uiState.incomes.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No income records added yet",
                    message = "Record your monthly allowance, scholarship, internship stipend, or part-time earnings.",
                    icon = Icons.Rounded.Savings,
                    actionLabel = "Add Income",
                    onActionClick = {
                        editingIncome = null
                        showFormDialog = true
                    }
                )
            }
        } else {
            items(
                items = uiState.incomes,
                key = { it.id }
            ) { income ->
                val record = TransactionRecord(
                    id = income.id,
                    title = income.title,
                    amountPaise = income.amountPaise,
                    category = income.category,
                    dateMillis = income.dateMillis,
                    type = CategoryType.INCOME,
                    note = income.note,
                    isSample = income.isSample,
                    createdAt = income.createdAt
                )
                TransactionRecordCard(
                    record = record,
                    currencySymbol = uiState.currencySymbol,
                    onClick = {
                        editingIncome = income
                        showFormDialog = true
                    },
                    onEditClick = {
                        editingIncome = income
                        showFormDialog = true
                    },
                    onDeleteClick = { deletingIncome = income }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    if (showFormDialog) {
        IncomeFormDialog(
            existingIncome = editingIncome,
            categories = uiState.categories,
            currencySymbol = uiState.currencySymbol,
            onSave = { title, amountText, category, dateMillis, note ->
                onSaveIncome(editingIncome, title, amountText, category, dateMillis, note)
            },
            onDismiss = {
                showFormDialog = false
                editingIncome = null
            }
        )
    }

    deletingIncome?.let { income ->
        ConfirmActionDialog(
            title = "Delete Income",
            message = "Remove \"${income.title}\" (${MoneyUtils.formatPaise(income.amountPaise, uiState.currencySymbol)})? This will update your balance immediately.",
            onConfirm = {
                onDeleteIncome(income)
                deletingIncome = null
            },
            onDismiss = { deletingIncome = null }
        )
    }
}
