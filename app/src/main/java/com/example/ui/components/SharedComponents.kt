package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.BanglaUtils
import com.example.data.MonthlyBarPoint
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedBorder
import com.example.ui.theme.AlertRedLight
import com.example.ui.theme.CardSurface
import com.example.ui.theme.Dawn
import com.example.ui.theme.DawnBorder
import com.example.ui.theme.DawnDark
import com.example.ui.theme.DawnLight
import com.example.ui.theme.Hairline
import com.example.ui.theme.Ink
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSubtle
import com.example.ui.theme.Paddy
import com.example.ui.theme.PaddyBorder
import com.example.ui.theme.PaddyDark
import com.example.ui.theme.PaddyLight

@Composable
fun StatusPill(
    label: String,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color = Color.Transparent,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(999.dp),
        border = if (borderColor != Color.Transparent) BorderStroke(1.dp, borderColor) else null,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun ExpenseStatusPill(status: String, modifier: Modifier = Modifier) {
    when (status.uppercase()) {
        "APPROVED" -> StatusPill(
            label = "অনুমোদিত",
            containerColor = PaddyLight,
            contentColor = PaddyDark,
            borderColor = PaddyBorder,
            modifier = modifier,
        )
        "PENDING" -> StatusPill(
            label = "অপেক্ষমাণ",
            containerColor = DawnLight,
            contentColor = DawnDark,
            borderColor = DawnBorder,
            modifier = modifier,
        )
        "REJECTED" -> StatusPill(
            label = "প্রত্যাখ্যাত",
            containerColor = AlertRedLight,
            contentColor = AlertRed,
            borderColor = AlertRedBorder,
            modifier = modifier,
        )
        else -> StatusPill(
            label = status,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = InkMuted,
            modifier = modifier,
        )
    }
}

@Composable
fun MetricTile(
    label: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    containerTint: Color,
    modifier: Modifier = Modifier,
    sublabel: String? = null,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, Hairline),
        tonalElevation = 0.dp,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(containerTint),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!sublabel.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = sublabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSubtle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun TwelveMonthStrip(
    statuses: List<Boolean>,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val safeStatuses = if (statuses.size == 12) statuses else List(12) { statuses.getOrElse(it) { false } }
    if (compact) {
        // 4 x 3 labeled grid for expanded member card
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            for (rowIdx in 0 until 3) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    for (colIdx in 0 until 4) {
                        val mIdx = rowIdx * 4 + colIdx
                        val paid = safeStatuses[mIdx]
                        val bg = if (paid) PaddyLight else AlertRedLight.copy(alpha = 0.7f)
                        val border = if (paid) PaddyBorder else AlertRedBorder
                        val fg = if (paid) PaddyDark else AlertRed
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(bg)
                                .border(1.dp, border, RoundedCornerShape(10.dp))
                                .padding(horizontal = 6.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = if (paid) Icons.Rounded.Check else Icons.Rounded.Close,
                                contentDescription = if (paid) "পরিশোধিত" else "বকেয়া",
                                tint = fg,
                                modifier = Modifier.size(13.dp),
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = BanglaUtils.monthShort(mIdx + 1),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = fg,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    } else {
        // Two sleek 6-month horizontal rows for the home hero strip
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            for (rowIdx in 0 until 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    for (colIdx in 0 until 6) {
                        val mIdx = rowIdx * 6 + colIdx
                        val paid = safeStatuses[mIdx]
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (paid) Paddy else Color(0xFFF3F6F5))
                                .border(
                                    width = 1.dp,
                                    color = if (paid) PaddyDark.copy(alpha = 0.3f) else Hairline,
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .padding(vertical = 8.dp, horizontal = 2.dp)
                                .semantics {
                                    contentDescription =
                                        "${BanglaUtils.monthName(mIdx + 1)}: ${if (paid) "পরিশোধিত" else "বকেয়া"}"
                                },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = BanglaUtils.monthShort(mIdx + 1),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (paid) Color.White else InkMuted,
                                maxLines = 1,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (paid) Color.White.copy(alpha = 0.22f) else DawnLight
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (paid) Icons.Rounded.Check else Icons.Rounded.Close,
                                    contentDescription = null,
                                    tint = if (paid) Color.White else DawnDark,
                                    modifier = Modifier.size(11.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MonthlyDepositBarChart(
    points: List<MonthlyBarPoint>,
    year: Int,
    modifier: Modifier = Modifier,
) {
    val safePoints = if (points.size == 12) {
        points
    } else {
        (1..12).map { m -> points.find { it.month == m } ?: MonthlyBarPoint(m, 0.0) }
    }
    val maxAmount = (safePoints.maxOfOrNull { it.amount } ?: 0.0).coerceAtLeast(1.0)
    var selectedMonth by remember { mutableIntStateOf(safePoints.lastOrNull { it.amount > 0 }?.month ?: 1) }
    val selectedPoint = safePoints.find { it.month == selectedMonth } ?: MonthlyBarPoint(selectedMonth, 0.0)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, Hairline),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "মাসভিত্তিক জমা",
                        style = MaterialTheme.typography.titleMedium,
                        color = Ink,
                    )
                    Text(
                        text = "বছর ${BanglaUtils.toBanglaNumber(year)} · বার-এ ট্যাপ করুন",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSubtle,
                    )
                }
                StatusPill(
                    label = "${BanglaUtils.monthShort(selectedPoint.month)}: ${BanglaUtils.formatTaka(selectedPoint.amount)}",
                    containerColor = PaddyLight,
                    contentColor = PaddyDark,
                    borderColor = PaddyBorder,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bars with animated heights
            val chartHeight = 148.dp
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(chartHeight),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                safePoints.forEach { pt ->
                    val ratio by animateFloatAsState(
                        targetValue = (pt.amount / maxAmount).toFloat().coerceIn(0f, 1f),
                        animationSpec = tween(durationMillis = 450),
                        label = "bar_height_${pt.month}",
                    )
                    val isSelected = pt.month == selectedMonth
                    val barBrush = when {
                        isSelected -> Brush.verticalGradient(listOf(Dawn, Color(0xFFD68D24)))
                        pt.amount > 0 -> Brush.verticalGradient(listOf(Paddy, PaddyDark))
                        else -> Brush.verticalGradient(listOf(Hairline, Hairline))
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(chartHeight)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { selectedMonth = pt.month },
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier.padding(horizontal = 1.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(
                                        if (pt.amount > 0) (112f * ratio).coerceAtLeast(10f).dp
                                        else 6.dp
                                    )
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                                    .background(barBrush)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = BanglaUtils.monthShort(pt.month).take(3),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (isSelected) Ink else InkSubtle,
                                maxLines = 1,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            // Subtle baseline indicator
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
            ) {
                drawLine(
                    color = Hairline,
                    start = Offset(0f, size.height / 2f),
                    end = Offset(size.width, size.height / 2f),
                    strokeWidth = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f),
                )
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Ink,
        )
        trailing?.invoke()
    }
}

@Composable
fun EmptyStateCard(
    title: String,
    subtitle: String,
    icon: ImageVector = Icons.Rounded.Inbox,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(28.dp),
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, Hairline),
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(PaddyLight),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Paddy,
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Ink,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}
