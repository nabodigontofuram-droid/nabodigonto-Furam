package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CardMembership
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.BanglaUtils
import com.example.data.ExpenseItem
import com.example.data.FundData
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ExpenseStatusPill
import com.example.ui.components.MetricTile
import com.example.ui.components.MonthlyDepositBarChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedLight
import com.example.ui.theme.CardSurface
import com.example.ui.theme.Dawn
import com.example.ui.theme.DawnDark
import com.example.ui.theme.DawnLight
import com.example.ui.theme.Hairline
import com.example.ui.theme.Ink
import com.example.ui.theme.InkDeep
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSubtle
import com.example.ui.theme.Paddy
import com.example.ui.theme.PaddyDark
import com.example.ui.theme.PaddyLight

@Composable
fun FundScreen(
    fund: FundData,
    modifier: Modifier = Modifier,
) {
    var selectedFilter by remember { mutableStateOf("ALL") }

    val filteredExpenses = remember(fund.expenses, selectedFilter) {
        if (selectedFilter == "ALL") fund.expenses
        else fund.expenses.filter { it.status.equals(selectedFilter, ignoreCase = true) }
    }

    val pendingCount = remember(fund.expenses) {
        fund.expenses.count { it.status.equals("PENDING", ignoreCase = true) }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Balance Hero Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = Paddy,
                    shadowElevation = 4.dp,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(PaddyDark, Paddy, Color(0xFF397E60))
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.White.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AccountBalanceWallet,
                                            contentDescription = null,
                                            tint = Dawn,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                    Text(
                                        text = "বর্তমান ফান্ড ব্যালেন্স",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White.copy(alpha = 0.92f),
                                    )
                                }
                                StatusPill(
                                    label = "বছর ${BanglaUtils.toBanglaNumber(fund.year)}",
                                    containerColor = Color.White.copy(alpha = 0.18f),
                                    contentColor = Color.White,
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = BanglaUtils.formatTaka(fund.currentBalance),
                                style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "মোট জমা + ভর্তি ফি − অনুমোদিত খরচ",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.72f),
                            )
                        }
                    }
                }
            }

            // 3 Metric Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MetricTile(
                        label = "মোট জমা",
                        value = BanglaUtils.formatTaka(fund.totalDeposits),
                        icon = Icons.AutoMirrored.Rounded.TrendingUp,
                        tint = PaddyDark,
                        containerTint = PaddyLight,
                        modifier = Modifier.weight(1f),
                    )
                    MetricTile(
                        label = "মোট খরচ",
                        value = BanglaUtils.formatTaka(fund.totalExpenses),
                        icon = Icons.AutoMirrored.Rounded.TrendingDown,
                        tint = AlertRed,
                        containerTint = AlertRedLight,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            item {
                MetricTile(
                    label = "ভর্তি ফি (সকল সদস্য)",
                    value = BanglaUtils.formatTaka(fund.admissionFees),
                    icon = Icons.Rounded.CardMembership,
                    tint = DawnDark,
                    containerTint = DawnLight,
                    sublabel = if (pendingCount > 0) "অপেক্ষমাণ খরচ: ${BanglaUtils.toBanglaNumber(pendingCount)} টি" else "কোনো অপেক্ষমাণ খরচ নেই",
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Monthly Bar Chart
            item {
                MonthlyDepositBarChart(
                    points = fund.monthlyDeposits,
                    year = fund.year,
                )
            }

            // Expense Section Header + Filter Chips
            item {
                SectionHeader(
                    title = "খরচের তালিকা",
                    trailing = {
                        Text(
                            text = "${BanglaUtils.toBanglaNumber(filteredExpenses.size)} টি রেকর্ড",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkMuted,
                        )
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val filters = listOf(
                        "ALL" to "সব",
                        "APPROVED" to "অনুমোদিত",
                        "PENDING" to "অপেক্ষমাণ",
                        "REJECTED" to "প্রত্যাখ্যাত",
                    )
                    filters.forEach { (key, label) ->
                        val selected = selectedFilter == key
                        FilterChip(
                            selected = selected,
                            onClick = { selectedFilter = key },
                            label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Ink,
                                selectedLabelColor = Color.White,
                                containerColor = CardSurface,
                                labelColor = InkMuted,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = Hairline,
                                selectedBorderColor = Ink,
                            ),
                            modifier = Modifier.testTag("expense_filter_$key"),
                        )
                    }
                }
            }

            if (filteredExpenses.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "কোনো খরচ পাওয়া যায়নি",
                        subtitle = "এই ফিল্টারে এখনো কোনো খরচের হিসাব নথিভুক্ত নেই।",
                        icon = Icons.Rounded.ReceiptLong,
                    )
                }
            } else {
                items(filteredExpenses, key = { it.expenseId }) { expense ->
                    ExpenseRowCard(expense = expense)
                }
            }
        }
    }
}

@Composable
private fun ExpenseRowCard(expense: ExpenseItem) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, Hairline),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(
                        text = expense.description,
                        style = MaterialTheme.typography.titleMedium,
                        color = Ink,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "${expense.type} · ${BanglaUtils.formatDateDisplay(expense.date)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = BanglaUtils.formatTaka(expense.amount),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = InkDeep,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    ExpenseStatusPill(status = expense.status)
                }
            }
            if (expense.reviewNote.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "নোট: ${expense.reviewNote}",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSubtle,
                )
            }
        }
    }
}
