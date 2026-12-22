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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.BanglaUtils
import com.example.data.NoticeItem
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.CardSurface
import com.example.ui.theme.Dawn
import com.example.ui.theme.DawnDark
import com.example.ui.theme.DawnLight
import com.example.ui.theme.Hairline
import com.example.ui.theme.Ink
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSubtle
import com.example.ui.theme.Paddy
import com.example.ui.theme.PaddyLight

@Composable
fun NoticesScreen(
    notices: List<NoticeItem>,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                SectionHeader(
                    title = "প্রকাশিত নোটিশ বোর্ড",
                    trailing = {
                        StatusPill(
                            label = "${BanglaUtils.toBanglaNumber(notices.size)} টি নোটিশ",
                            containerColor = PaddyLight,
                            contentColor = Paddy,
                        )
                    }
                )
            }

            if (notices.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "এখনো কোনো নোটিশ প্রকাশিত হয়নি",
                        subtitle = "অ্যাডমিন নতুন ঘোষণা প্রকাশ করলে এখানে দেখা যাবে।",
                        icon = Icons.Rounded.Campaign,
                    )
                }
            } else {
                itemsIndexed(notices, key = { _, item -> item.noticeId }) { index, notice ->
                    NoticeCard(notice = notice, isLatest = index == 0)
                }
            }
        }
    }
}

@Composable
private fun NoticeCard(
    notice: NoticeItem,
    isLatest: Boolean,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = CardSurface,
        border = BorderStroke(
            width = if (isLatest) 1.5.dp else 1.dp,
            color = if (isLatest) Dawn.copy(alpha = 0.7f) else Hairline,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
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
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(if (isLatest) DawnLight else PaddyLight),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Campaign,
                            contentDescription = null,
                            tint = if (isLatest) DawnDark else Paddy,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    if (isLatest) {
                        StatusPill(
                            label = "সর্বশেষ",
                            containerColor = DawnLight,
                            contentColor = DawnDark,
                            borderColor = Dawn.copy(alpha = 0.5f),
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = InkSubtle,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = BanglaUtils.formatDateDisplay(notice.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = notice.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Ink,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = notice.body,
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted,
            )

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Hairline)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.PersonOutline,
                    contentDescription = null,
                    tint = InkSubtle,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = "প্রকাশক: ${notice.authorName.ifBlank { notice.authorId }}",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSubtle,
                )
            }
        }
    }
}
