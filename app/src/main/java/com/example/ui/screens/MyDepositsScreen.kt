package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.BanglaUtils
import com.example.data.MonthDepositRecord
import com.example.data.MyDepositsData
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.TwelveMonthStrip
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedBorder
import com.example.ui.theme.AlertRedLight
import com.example.ui.theme.CardSurface
import com.example.ui.theme.Dawn
import com.example.ui.theme.DawnLight
import com.example.ui.theme.Hairline
import com.example.ui.theme.Ink
import com.example.ui.theme.InkDeep
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSoft
import com.example.ui.theme.InkSubtle
import com.example.ui.theme.Paddy
import com.example.ui.theme.PaddyBorder
import com.example.ui.theme.PaddyDark
import com.example.ui.theme.PaddyLight

@Composable
fun MyDepositsScreen(
    deposits: MyDepositsData,
    isAdmin: Boolean,
    modifier: Modifier = Modifier,
) {
    val months = if (deposits.months.size == 12) {
        deposits.months
    } else {
        (1..12).map { m ->
            deposits.months.find { it.month == m } ?: MonthDepositRecord(
                month = m,
                paid = false,
                shares = deposits.shares,
                dueAmount = deposits.shares * deposits.monthlyRate,
            )
        }
    }
    val progress = (deposits.paidMonths.toFloat() / deposits.totalMonths.coerceAtLeast(1).toFloat())
        .coerceIn(0f, 1f)

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Hero Summary Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = Ink,
                    shadowElevation = 4.dp,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(InkDeep, Ink, InkSoft)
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
                                    StatusPill(
                                        label = deposits.memberId,
                                        containerColor = Dawn.copy(alpha = 0.2f),
                                        contentColor = Dawn,
                                        borderColor = Dawn.copy(alpha = 0.4f),
                                    )
                                    if (isAdmin) {
                                        StatusPill(
                                            label = "অ্যাডমিন",
                                            containerColor = Paddy,
                                            contentColor = Color.White,
                                        )
                                    }
                                }
                                StatusPill(
                                    label = "বছর ${BanglaUtils.toBanglaNumber(deposits.year)}",
                                    containerColor = Color.White.copy(alpha = 0.14f),
                                    contentColor = Color.White,
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = deposits.memberName.ifBlank { deposits.memberId },
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White.copy(alpha = 0.9f),
                            )
                            Text(
                                text = "মোট পরিশোধিত জমা",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.65f),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = BanglaUtils.formatTaka(deposits.totalPaid),
                                style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${BanglaUtils.toBanglaNumber(deposits.paidMonths)} / ${BanglaUtils.toBanglaNumber(deposits.totalMonths)} মাস পরিশোধিত",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = DawnLight,
                                )
                                Text(
                                    text = "শেয়ার: ${BanglaUtils.toBanglaNumber(deposits.shares)} · মাসিক ${BanglaUtils.formatTaka(deposits.shares * deposits.monthlyRate)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.78f),
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                color = Dawn,
                                trackColor = Color.White.copy(alpha = 0.18f),
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                            )
                        }
                    }
                }
            }

            // 12-Month Payment Strip Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, Hairline),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SectionHeader(
                            title = "১২ মাসের জমার চিত্র",
                            trailing = {
                                val unpaidCount = (deposits.totalMonths - deposits.paidMonths).coerceAtLeast(0)
                                StatusPill(
                                    label = if (unpaidCount == 0) "সব পরিশোধিত" else "${BanglaUtils.toBanglaNumber(unpaidCount)} মাস বকেয়া",
                                    containerColor = if (unpaidCount == 0) PaddyLight else DawnLight,
                                    contentColor = if (unpaidCount == 0) PaddyDark else Ink,
                                    borderColor = if (unpaidCount == 0) PaddyBorder else Dawn.copy(alpha = 0.5f),
                                )
                            }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        TwelveMonthStrip(statuses = months.map { it.paid })
                    }
                }
            }

            item {
                SectionHeader(
                    title = "মাসভিত্তিক বিস্তারিত হিসাব",
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            items(months, key = { it.month }) { rec ->
                MonthDepositCard(record = rec)
            }
        }
    }
}

@Composable
private fun MonthDepositCard(record: MonthDepositRecord) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, if (record.paid) PaddyBorder else Hairline),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (record.paid) PaddyLight else AlertRedLight),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (record.paid) Icons.Rounded.CheckCircle else Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = if (record.paid) Paddy else AlertRed,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column {
                        Text(
                            text = BanglaUtils.monthName(record.month),
                            style = MaterialTheme.typography.titleMedium,
                            color = Ink,
                        )
                        Text(
                            text = "শেয়ার: ${BanglaUtils.toBanglaNumber(record.shares)} · ধার্য: ${BanglaUtils.formatTaka(record.dueAmount)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkMuted,
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    StatusPill(
                        label = if (record.paid) "পরিশোধিত" else "বকেয়া",
                        containerColor = if (record.paid) PaddyLight else AlertRedLight,
                        contentColor = if (record.paid) PaddyDark else AlertRed,
                        borderColor = if (record.paid) PaddyBorder else AlertRedBorder,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = BanglaUtils.formatTaka(record.paidAmount),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (record.paid) PaddyDark else InkMuted,
                    )
                }
            }

            if (record.paid || record.paymentDate.isNotBlank() || record.receiptRef.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFF6F9F8))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = InkSubtle,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "তারিখ: ${BanglaUtils.formatDateDisplay(record.paymentDate)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkMuted,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = InkSubtle,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "রসিদ: ${record.receiptRef.ifBlank { "—" }}",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkMuted,
                        )
                    }
                }
            }
        }
    }
}
