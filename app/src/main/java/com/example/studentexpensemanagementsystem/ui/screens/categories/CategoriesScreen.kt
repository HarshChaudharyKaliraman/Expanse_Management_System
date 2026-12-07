package com.example.studentexpensemanagementsystem.ui.screens.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.studentexpensemanagementsystem.data.entity.CategoryEntity
import com.example.studentexpensemanagementsystem.data.entity.CategoryType
import com.example.studentexpensemanagementsystem.ui.components.ConfirmActionDialog
import com.example.studentexpensemanagementsystem.ui.components.ScreenTopHeader
import com.example.studentexpensemanagementsystem.ui.components.expenseAccentColor
import com.example.studentexpensemanagementsystem.viewmodel.CategoryUiState

private val categoryColorChoices = listOf(
    0xFFE67E22L, 0xFF2980B9L, 0xFF8E44ADL, 0xFFE91E63L,
    0xFF16A085L, 0xFF16834AL, 0xFFE74C3CL, 0xFF3F51B5L
)

/**
 * Category Management screen allowing users to inspect defaults and add/edit/safely delete custom categories.
 */
@Composable
fun CategoriesScreen(
    uiState: CategoryUiState,
    onBackClick: () -> Unit,
    onAddCategory: (name: String, type: CategoryType, colorHex: Long, onResult: (String?) -> Unit) -> Unit,
    onRenameCategory: (category: CategoryEntity, newName: String, onResult: (String?) -> Unit) -> Unit,
    onDeleteCategory: (category: CategoryEntity) -> Unit,
    onConfirmReassignDelete: () -> Unit,
    onDismissReassignDialog: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(CategoryType.EXPENSE) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }

    val displayedCategories = if (selectedTab == CategoryType.EXPENSE) {
        uiState.expenseCategories
    } else {
        uiState.incomeCategories
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenTopHeader(
                title = "Categories",
                subtitle = "Distinguish and customize transaction categories.",
                onBackClick = onBackClick,
                trailingContent = {
                    Button(onClick = { showAddDialog = true }) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New")
                    }
                }
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = selectedTab == CategoryType.EXPENSE,
                    onClick = { selectedTab = CategoryType.EXPENSE },
                    label = { Text("Expense (${uiState.expenseCategories.size})") }
                )
                FilterChip(
                    selected = selectedTab == CategoryType.INCOME,
                    onClick = { selectedTab = CategoryType.INCOME },
                    label = { Text("Income (${uiState.incomeCategories.size})") }
                )
            }
        }

        items(
            items = displayedCategories,
            key = { it.id }
        ) { category ->
            CategoryRowCard(
                category = category,
                onEditClick = { editingCategory = category },
                onDeleteClick = { onDeleteCategory(category) }
            )
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    if (showAddDialog) {
        CategoryFormDialog(
            title = "Add ${selectedTab.label} Category",
            initialName = "",
            initialColor = categoryColorChoices.first(),
            showColorPicker = true,
            onSave = { name, color, callback ->
                onAddCategory(name, selectedTab, color, callback)
            },
            onDismiss = { showAddDialog = false }
        )
    }

    editingCategory?.let { category ->
        CategoryFormDialog(
            title = "Edit Category",
            initialName = category.name,
            initialColor = category.colorHex,
            showColorPicker = false,
            onSave = { newName, _, callback ->
                onRenameCategory(category, newName, callback)
            },
            onDismiss = { editingCategory = null }
        )
    }

    uiState.categoryPendingReassign?.let { category ->
        ConfirmActionDialog(
            title = "Category In Use",
            message = "\"${category.name}\" is currently used by ${uiState.pendingReassignCount} record(s). To delete it safely, those records can be moved to \"Other\" first.",
            confirmText = "Move to Other & Delete",
            isDestructive = true,
            onConfirm = onConfirmReassignDelete,
            onDismiss = onDismissReassignDialog
        )
    }
}

@Composable
private fun CategoryRowCard(
    category: CategoryEntity,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(Color(category.colorHex))
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${category.type.label} Category",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (category.isDefault) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "Default",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            } else {
                IconButton(onClick = onEditClick) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit Category"
                    )
                }
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete Category",
                        tint = expenseAccentColor()
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryFormDialog(
    title: String,
    initialName: String,
    initialColor: Long,
    showColorPicker: Boolean,
    onSave: (name: String, colorHex: Long, onResult: (String?) -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var selectedColor by remember { mutableLongStateOf(initialColor) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMessage = null
                    },
                    label = { Text("Category Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (showColorPicker) {
                    Text(
                        text = "Color Tag",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        categoryColorChoices.forEach { hex ->
                            val isSelected = selectedColor == hex
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .then(
                                        if (isSelected) {
                                            Modifier.border(
                                                width = 2.5.dp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                shape = CircleShape
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable { selectedColor = hex }
                            )
                        }
                    }
                }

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
                    onSave(name, selectedColor) { err ->
                        if (err != null) {
                            errorMessage = err
                        } else {
                            onDismiss()
                        }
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
