package com.example.studentexpensemanagementsystem.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.studentexpensemanagementsystem.data.entity.CategoryEntity
import com.example.studentexpensemanagementsystem.data.entity.ExpenseEntity
import com.example.studentexpensemanagementsystem.data.entity.IncomeEntity
import com.example.studentexpensemanagementsystem.data.entity.PaymentMethod
import com.example.studentexpensemanagementsystem.util.DateUtils
import com.example.studentexpensemanagementsystem.util.MoneyUtils

/**
 * Modal form dialog for adding or editing an Income record with input validation.
 */
@Composable
fun IncomeFormDialog(
    existingIncome: IncomeEntity?,
    categories: List<CategoryEntity>,
    currencySymbol: String,
    onSave: (title: String, amountText: String, category: String, dateMillis: Long, note: String) -> String?,
    onDismiss: () -> Unit
) {
    val categoryNames = remember(categories) {
        categories.map { it.name }.ifEmpty {
            listOf("Monthly Allowance", "Scholarship", "Part-time Job", "Freelancing", "Internship", "Gift", "Other")
        }
    }

    var title by remember { mutableStateOf(existingIncome?.title ?: "") }
    var amountText by remember {
        mutableStateOf(existingIncome?.let { MoneyUtils.paiseToInputString(it.amountPaise) } ?: "")
    }
    var selectedCategory by remember {
        mutableStateOf(existingIncome?.category ?: categoryNames.first())
    }
    var dateMillis by remember { mutableLongStateOf(existingIncome?.dateMillis ?: DateUtils.todayMillis()) }
    var note by remember { mutableStateOf(existingIncome?.note ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existingIncome == null) "Add Income" else "Edit Income",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        errorMessage = null
                    },
                    label = { Text("Title / Source *") },
                    placeholder = { Text("e.g., Monthly Allowance") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        errorMessage = null
                    },
                    label = { Text("Amount ($currencySymbol) *") },
                    placeholder = { Text("e.g., 5000 or 250.50") },
                    prefix = { Text("$currencySymbol ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                SelectableDropdownField(
                    label = "Category *",
                    selectedOption = selectedCategory,
                    options = categoryNames,
                    onOptionSelected = {
                        selectedCategory = it
                        errorMessage = null
                    }
                )

                DateSelectorField(
                    label = "Date *",
                    dateMillis = dateMillis,
                    onDateSelected = { dateMillis = it }
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (Optional)") },
                    placeholder = { Text("Add any details...") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val validationError = onSave(title, amountText, selectedCategory, dateMillis, note)
                    if (validationError != null) {
                        errorMessage = validationError
                    } else {
                        onDismiss()
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

/**
 * Modal form dialog for adding or editing an Expense record with payment method selection and validation.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExpenseFormDialog(
    existingExpense: ExpenseEntity?,
    categories: List<CategoryEntity>,
    currencySymbol: String,
    onSave: (
        title: String,
        amountText: String,
        category: String,
        dateMillis: Long,
        paymentMethod: String,
        note: String
    ) -> String?,
    onDismiss: () -> Unit
) {
    val categoryNames = remember(categories) {
        categories.map { it.name }.ifEmpty {
            listOf("Food", "Transport", "Education", "Shopping", "Bills", "Entertainment", "Health", "Accommodation", "Other")
        }
    }

    var title by remember { mutableStateOf(existingExpense?.title ?: "") }
    var amountText by remember {
        mutableStateOf(existingExpense?.let { MoneyUtils.paiseToInputString(it.amountPaise) } ?: "")
    }
    var selectedCategory by remember {
        mutableStateOf(existingExpense?.category ?: categoryNames.first())
    }
    var dateMillis by remember { mutableLongStateOf(existingExpense?.dateMillis ?: DateUtils.todayMillis()) }
    var selectedPaymentMethod by remember {
        mutableStateOf(existingExpense?.paymentMethod ?: PaymentMethod.UPI.label)
    }
    var note by remember { mutableStateOf(existingExpense?.note ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existingExpense == null) "Add Expense" else "Edit Expense",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        errorMessage = null
                    },
                    label = { Text("Expense Title *") },
                    placeholder = { Text("e.g., Lunch at Canteen") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        errorMessage = null
                    },
                    label = { Text("Amount ($currencySymbol) *") },
                    placeholder = { Text("e.g., 250 or 99.50") },
                    prefix = { Text("$currencySymbol ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                SelectableDropdownField(
                    label = "Category *",
                    selectedOption = selectedCategory,
                    options = categoryNames,
                    onOptionSelected = {
                        selectedCategory = it
                        errorMessage = null
                    }
                )

                DateSelectorField(
                    label = "Date *",
                    dateMillis = dateMillis,
                    onDateSelected = { dateMillis = it }
                )

                Column {
                    Text(
                        text = "Payment Method *",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        PaymentMethod.entries.forEach { method ->
                            FilterChip(
                                selected = selectedPaymentMethod == method.label,
                                onClick = { selectedPaymentMethod = method.label },
                                label = { Text(method.label) }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (Optional)") },
                    placeholder = { Text("Add any details...") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val validationError = onSave(
                        title,
                        amountText,
                        selectedCategory,
                        dateMillis,
                        selectedPaymentMethod,
                        note
                    )
                    if (validationError != null) {
                        errorMessage = validationError
                    } else {
                        onDismiss()
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
