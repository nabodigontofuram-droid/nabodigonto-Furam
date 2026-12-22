package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.BanglaUtils
import com.example.data.MemberItem
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.components.TwelveMonthStrip
import com.example.ui.theme.CardSurface
import com.example.ui.theme.Dawn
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
fun MembersScreen(
    members: List<MemberItem>,
    isAdmin: Boolean,
    year: Int,
    modifier: Modifier = Modifier,
) {
    var searchQuery by remember { mutableStateOf("") }
    var expandedMemberId by remember { mutableStateOf<String?>(null) }

    val filteredMembers = remember(members, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) members
        else members.filter {
            it.name.lowercase().contains(q) || it.memberId.lowercase().contains(q)
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("নাম বা সদস্য আইডি দিয়ে খুঁজুন...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Paddy) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "মুছে ফেলুন", tint = InkMuted)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Paddy,
                        unfocusedBorderColor = Hairline,
                        focusedContainerColor = CardSurface,
                        unfocusedContainerColor = CardSurface,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("member_search_input"),
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "মোট সদস্য: ${BanglaUtils.toBanglaNumber(filteredMembers.size)} জন",
                        style = MaterialTheme.typography.titleSmall,
                        color = Ink,
                    )
                    StatusPill(
                        label = "বছর ${BanglaUtils.toBanglaNumber(year)}",
                        containerColor = PaddyLight,
                        contentColor = PaddyDark,
                        borderColor = PaddyBorder,
                    )
                }
            }

            if (filteredMembers.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "কোনো সদস্য পাওয়া যায়নি",
                        subtitle = "সঠিক নাম বা সদস্য আইডি (যেমন: NF-001) লিখে আবার খুঁজুন।",
                        icon = Icons.Rounded.Group,
                    )
                }
            } else {
                items(filteredMembers, key = { it.memberId }) { member ->
                    val isExpanded = expandedMemberId == member.memberId
                    ExpandableMemberCard(
                        member = member,
                        isAdmin = isAdmin,
                        isExpanded = isExpanded,
                        onToggle = {
                            expandedMemberId = if (isExpanded) null else member.memberId
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpandableMemberCard(
    member: MemberItem,
    isAdmin: Boolean,
    isExpanded: Boolean,
    onToggle: () -> Unit,
) {
    val context = LocalContext.current
    val safeFormUrl = member.formUrl?.takeIf { isAdmin && BanglaUtils.isSafeDriveOrDocsUrl(it) }
    val adminPhone = member.phone?.takeIf { isAdmin && it.isNotBlank() }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("member_card_${member.memberId}"),
        shape = RoundedCornerShape(18.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, if (isExpanded) PaddyBorder else Hairline),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (isExpanded) Paddy else Ink),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = member.memberId.takeLast(3),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = member.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${member.memberId} · শেয়ার: ${BanglaUtils.toBanglaNumber(member.shares)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted,
                    )
                }

                StatusPill(
                    label = "${BanglaUtils.toBanglaNumber(member.paidCount)}/১২",
                    containerColor = if (member.unpaidCount == 0) PaddyLight else DawnLight,
                    contentColor = if (member.unpaidCount == 0) PaddyDark else Ink,
                    borderColor = if (member.unpaidCount == 0) PaddyBorder else Dawn.copy(alpha = 0.5f),
                )

                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (isExpanded) "সংকুচিত করুন" else "বিস্তারিত দেখুন",
                    tint = InkMuted,
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    HorizontalDivider(color = Hairline)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = null,
                            tint = Paddy,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "যোগদানের তারিখ: ${BanglaUtils.formatDateDisplay(member.joinDate)}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = Ink,
                        )
                    }

                    Text(
                        text = "১২ মাসের জমার অবস্থা",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkMuted,
                    )
                    TwelveMonthStrip(statuses = member.monthStatuses, compact = true)

                    // Admin-only Contact & Safe Google Drive Form Link
                    if (isAdmin && (adminPhone != null || safeFormUrl != null)) {
                        HorizontalDivider(color = Hairline)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            if (adminPhone != null) {
                                OutlinedButton(
                                    onClick = {
                                        val cleanTel = adminPhone.filter { it.isDigit() || it == '+' }
                                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanTel"))
                                        runCatching { context.startActivity(intent) }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, PaddyBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("call_member_${member.memberId}"),
                                ) {
                                    Icon(
                                        Icons.Rounded.Call,
                                        contentDescription = null,
                                        tint = Paddy,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = adminPhone,
                                        color = PaddyDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                }
                            }
                            if (safeFormUrl != null) {
                                OutlinedButton(
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeFormUrl))
                                        runCatching { context.startActivity(intent) }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Dawn.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("form_link_${member.memberId}"),
                                ) {
                                    Icon(
                                        Icons.Rounded.Description,
                                        contentDescription = null,
                                        tint = Dawn,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "আবেদন ফর্ম",
                                        color = Ink,
                                        maxLines = 1,
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        Icons.Rounded.OpenInNew,
                                        contentDescription = null,
                                        tint = InkSubtle,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
