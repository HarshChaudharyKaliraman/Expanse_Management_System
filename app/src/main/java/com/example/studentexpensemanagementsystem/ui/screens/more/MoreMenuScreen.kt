package com.example.studentexpensemanagementsystem.ui.screens.more

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.studentexpensemanagementsystem.ui.components.ScreenTopHeader
import com.example.studentexpensemanagementsystem.ui.components.incomeAccentColor

/**
 * Hub menu providing access to Budgets, Analytics, Reports, Settings, and Category Management.
 */
@Composable
fun MoreMenuScreen(
    onOpenBudgets: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCategories: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenTopHeader(
                title = "More",
                subtitle = "Planning, insights, reports, and preferences."
            )
        }

        item {
            MoreMenuCard(
                title = "Budgets",
                description = "Create monthly overall and category-wise spending limits.",
                icon = Icons.Rounded.AccountBalanceWallet,
                iconTint = MaterialTheme.colorScheme.primary,
                onClick = onOpenBudgets
            )
        }

        item {
            MoreMenuCard(
                title = "Analytics",
                description = "Visualize spending charts, trends, and category insights.",
                icon = Icons.Rounded.BarChart,
                iconTint = incomeAccentColor(),
                onClick = onOpenAnalytics
            )
        }

        item {
            MoreMenuCard(
                title = "Reports",
                description = "Generate monthly & yearly summaries and export PDF reports.",
                icon = Icons.Rounded.Assessment,
                iconTint = Color(0xFF7C3AED),
                onClick = onOpenReports
            )
        }

        item {
            MoreMenuCard(
                title = "Categories",
                description = "Customize income and expense categories.",
                icon = Icons.Rounded.Category,
                iconTint = Color(0xFFE67E22),
                onClick = onOpenCategories
            )
        }

        item {
            MoreMenuCard(
                title = "Settings",
                description = "App theme, currency, demo data, and data reset.",
                icon = Icons.Rounded.Settings,
                iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                onClick = onOpenSettings
            )
        }
    }
}

@Composable
private fun MoreMenuCard(
    title: String,
    description: String,
    icon: ImageVector,
    iconTint: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconTint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
