package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCard
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.BanglaUtils
import com.example.data.BootstrapData
import com.example.data.ExpenseItem
import com.example.data.MemberItem
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MetricTile
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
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
import com.example.ui.theme.Paddy
import com.example.ui.theme.PaddyBorder
import com.example.ui.theme.PaddyDark
import com.example.ui.theme.PaddyLight
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class AdminSection(val label: String, val icon: ImageVector) {
    DEPOSIT("জমা এন্ট্রি", Icons.Rounded.Payments),
    REVIEW("অনুমোদন", Icons.Rounded.FactCheck),
    EXPENSE("নতুন খরচ", Icons.Rounded.AddCard),
    NOTICE("নোটিশ", Icons.Rounded.Campaign),
}

@Composable
fun AdminScreen(
    data: BootstrapData,
    isBusy: Boolean,
    onRecordDeposit: (memberId: String, month: Int, amount: Double?, date: String, ref: String, onSuccess: () -> Unit) -> Unit,
    onAddExpense: (date: String, desc: String, type: String, amount: Double, onSuccess: () -> Unit) -> Unit,
    onReviewExpense: (expenseId: String, decision: String, note: String) -> Unit,
    onPublishNotice: (title: String, body: String, onSuccess: () -> Unit) -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeSection by remember { mutableStateOf(AdminSection.DEPOSIT) }
    val pendingExpenses = remember(data.fund.expenses) {
        data.fund.expenses.filter { it.status.equals("PENDING", ignoreCase = true) }
    }
    val totalUnpaidMonths = remember(data.members) {
        data.members.sumOf { it.unpaidCount }
    }
    val membersWithDue = remember(data.members) {
        data.members.count { it.unpaidCount > 0 }
    }
    val todayIso = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Unpaid Months Summary KPI Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MetricTile(
                        label = "মোট বকেয়া মাস",
                        value = "${BanglaUtils.toBanglaNumber(totalUnpaidMonths)} মাস",
                        sublabel = "${BanglaUtils.toBanglaNumber(membersWithDue)} জন সদস্যের বকেয়া",
                        icon = Icons.Rounded.WarningAmber,
                        tint = DawnDark,
                        containerTint = DawnLight,
                        modifier = Modifier.weight(1f),
                    )
                    MetricTile(
                        label = "অপেক্ষমাণ খরচ",
                        value = "${BanglaUtils.toBanglaNumber(pendingExpenses.size)} টি",
                        sublabel = if (pendingExpenses.isEmpty()) "সব রিভিউ সম্পন্ন" else "সিদ্ধান্ত প্রয়োজন",
                        icon = Icons.Rounded.FactCheck,
                        tint = if (pendingExpenses.isEmpty()) PaddyDark else AlertRed,
                        containerTint = if (pendingExpenses.isEmpty()) PaddyLight else AlertRedLight,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Section Selector Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AdminSection.entries.forEach { section ->
                        val selected = activeSection == section
                        val badge = if (section == AdminSection.REVIEW && pendingExpenses.isNotEmpty()) {
                            " (${BanglaUtils.toBanglaNumber(pendingExpenses.size)})"
                        } else ""
                        FilterChip(
                            selected = selected,
                            onClick = { activeSection = section },
                            leadingIcon = {
                                Icon(
                                    imageVector = section.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp),
                                )
                            },
                            label = {
                                Text(
                                    text = "${section.label}$badge",
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Ink,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Dawn,
                                containerColor = CardSurface,
                                labelColor = Ink,
                                iconColor = Paddy,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = Hairline,
                                selectedBorderColor = Ink,
                            ),
                            modifier = Modifier.testTag("admin_section_${section.name.lowercase()}"),
                        )
                    }
                }
            }

            when (activeSection) {
                AdminSection.DEPOSIT -> item {
                    RecordDepositCard(
                        members = data.members,
                        monthlyRate = data.settings.monthlyRate,
                        year = data.settings.year,
                        defaultDate = todayIso,
                        isBusy = isBusy,
                        onSubmit = onRecordDeposit,
                    )
                }

                AdminSection.REVIEW -> item {
                    PendingExpensesQueue(
                        pending = pendingExpenses,
                        isBusy = isBusy,
                        onReview = onReviewExpense,
                    )
                }

                AdminSection.EXPENSE -> item {
                    AddExpenseCard(
                        defaultDate = todayIso,
                        isBusy = isBusy,
                        onSubmit = onAddExpense,
                    )
                }

                AdminSection.NOTICE -> item {
                    PublishNoticeCard(
                        isBusy = isBusy,
                        onSubmit = onPublishNotice,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun RecordDepositCard(
    members: List<MemberItem>,
    monthlyRate: Double,
    year: Int,
    defaultDate: String,
    isBusy: Boolean,
    onSubmit: (memberId: String, month: Int, amount: Double?, date: String, ref: String, onSuccess: () -> Unit) -> Unit,
) {
    var memberDropdownExpanded by remember { mutableStateOf(false) }
    var selectedMemberId by remember(members) { mutableStateOf(members.firstOrNull()?.memberId.orEmpty()) }
    val selectedMember = members.find { it.memberId == selectedMemberId } ?: members.firstOrNull()
    val unpaidMonths = selectedMember?.unpaidMonths.orEmpty()

    var selectedMonth by remember(selectedMemberId) {
        mutableIntStateOf(unpaidMonths.firstOrNull() ?: 1)
    }
    var customAmount by remember { mutableStateOf("") }
    var paymentDate by remember { mutableStateOf(defaultDate) }
    var receiptRef by remember { mutableStateOf("") }

    LaunchedEffect(selectedMember?.memberId) {
        val nextDue = selectedMember?.unpaidMonths?.firstOrNull()
        if (nextDue != null) selectedMonth = nextDue
    }

    val expectedDue = (selectedMember?.shares ?: 1) * monthlyRate

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, Hairline),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SectionHeader(
                title = "মাসিক জমা রেকর্ড করুন",
                trailing = {
                    StatusPill(
                        label = "বছর ${BanglaUtils.toBanglaNumber(year)}",
                        containerColor = PaddyLight,
                        contentColor = PaddyDark,
                    )
                }
            )

            if (members.isEmpty()) {
                Text(
                    text = "কোনো সদস্য তালিকা পাওয়া যায়নি। Google Sheet থেকে সদস্য সিঙ্ক করুন।",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                )
            } else {
                // Member Dropdown
                ExposedDropdownMenuBox(
                    expanded = memberDropdownExpanded,
                    onExpandedChange = { memberDropdownExpanded = !memberDropdownExpanded },
                ) {
                    OutlinedTextField(
                        value = selectedMember?.let { "${it.memberId} — ${it.name}" } ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("সদস্য নির্বাচন করুন") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = memberDropdownExpanded) },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Paddy,
                            unfocusedBorderColor = Hairline,
                        ),
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .testTag("admin_deposit_member_dropdown"),
                    )
                    ExposedDropdownMenu(
                        expanded = memberDropdownExpanded,
                        onDismissRequest = { memberDropdownExpanded = false },
                    ) {
                        members.forEach { m ->
                            DropdownMenuItem(
                                text = {
                                    Text("${m.memberId} — ${m.name} (${BanglaUtils.toBanglaNumber(m.unpaidCount)} বকেয়া)")
                                },
                                onClick = {
                                    selectedMemberId = m.memberId
                                    memberDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Quick-Pick Unpaid Month Buttons
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (unpaidMonths.isNotEmpty()) {
                            "দ্রুত বকেয়া মাস নির্বাচন (${BanglaUtils.toBanglaNumber(unpaidMonths.size)} টি):"
                        } else {
                            "এই সদস্যের ১২ মাসের সব জমা পরিশোধিত:"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (unpaidMonths.isNotEmpty()) DawnDark else PaddyDark,
                    )
                    if (unpaidMonths.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            unpaidMonths.forEach { m ->
                                val isSelected = selectedMonth == m
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedMonth = m },
                                    label = { Text(BanglaUtils.monthShort(m)) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Paddy,
                                        selectedLabelColor = Color.White,
                                        containerColor = DawnLight,
                                        labelColor = DawnDark,
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = isSelected,
                                        borderColor = DawnBorder,
                                        selectedBorderColor = Paddy,
                                    ),
                                    modifier = Modifier.testTag("quick_pick_month_$m"),
                                )
                            }
                        }
                    }
                }

                // All 12 Months Selector Row
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "মাস (১–১২): ${BanglaUtils.monthName(selectedMonth)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkMuted,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        (1..12).forEach { m ->
                            val isSelected = selectedMonth == m
                            val alreadyPaid = selectedMember?.monthStatuses?.getOrNull(m - 1) == true
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedMonth = m },
                                label = {
                                    Text("${BanglaUtils.toBanglaNumber(m)} ${BanglaUtils.monthShort(m)}")
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Ink,
                                    selectedLabelColor = Color.White,
                                    containerColor = if (alreadyPaid) PaddyLight else CardSurface,
                                    labelColor = if (alreadyPaid) PaddyDark else Ink,
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = if (alreadyPaid) PaddyBorder else Hairline,
                                    selectedBorderColor = Ink,
                                ),
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = customAmount,
                    onValueChange = { customAmount = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("টাকার পরিমাণ (ঐচ্ছিক)") },
                    placeholder = { Text("ফাঁকা রাখলে ${BanglaUtils.formatTaka(expectedDue)} ধার্য হবে") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Paddy, unfocusedBorderColor = Hairline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_deposit_amount_input"),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = paymentDate,
                        onValueChange = { paymentDate = it },
                        label = { Text("তারিখ") },
                        placeholder = { Text("YYYY-MM-DD") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Paddy, unfocusedBorderColor = Hairline),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_deposit_date_input"),
                    )
                    OutlinedTextField(
                        value = receiptRef,
                        onValueChange = { receiptRef = it },
                        label = { Text("রসিদ/রেফারেন্স") },
                        placeholder = { Text("যেমন: RCP-104") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Paddy, unfocusedBorderColor = Hairline),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_deposit_ref_input"),
                    )
                }

                Button(
                    onClick = {
                        val amountDouble = customAmount.toDoubleOrNull()?.takeIf { it > 0.0 }
                        selectedMember?.let { m ->
                            onSubmit(m.memberId, selectedMonth, amountDouble, paymentDate, receiptRef) {
                                customAmount = ""
                                receiptRef = ""
                            }
                        }
                    },
                    enabled = !isBusy && selectedMember != null,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Paddy),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("admin_deposit_submit_button"),
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                    } else {
                        Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("জমা সংরক্ষণ করুন", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun PendingExpensesQueue(
    pending: List<ExpenseItem>,
    isBusy: Boolean,
    onReview: (expenseId: String, decision: String, note: String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(title = "অপেক্ষমাণ খরচের অনুমোদন")
        if (pending.isEmpty()) {
            EmptyStateCard(
                title = "কোনো অপেক্ষমাণ খরচ নেই",
                subtitle = "নতুন খরচ যোগ করা হলে এখানে অনুমোদন বা প্রত্যাখ্যান করতে পারবেন।",
                icon = Icons.Rounded.FactCheck,
            )
        } else {
            pending.forEach { expense ->
                var note by remember(expense.expenseId) { mutableStateOf("") }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, DawnBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = expense.description,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Ink,
                                )
                                Text(
                                    text = "${expense.type} · ${BanglaUtils.formatDateDisplay(expense.date)} · ${expense.createdBy}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkMuted,
                                )
                            }
                            Text(
                                text = BanglaUtils.formatTaka(expense.amount),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = DawnDark,
                            )
                        }

                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it },
                            label = { Text("মন্তব্য (ঐচ্ছিক)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Paddy, unfocusedBorderColor = Hairline),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            OutlinedButton(
                                onClick = { onReview(expense.expenseId, "REJECTED", note) },
                                enabled = !isBusy,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, AlertRedBorder),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertRed),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("reject_expense_${expense.expenseId}"),
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("প্রত্যাখ্যান", fontWeight = FontWeight.SemiBold)
                            }
                            Button(
                                onClick = { onReview(expense.expenseId, "APPROVED", note) },
                                enabled = !isBusy,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Paddy),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("approve_expense_${expense.expenseId}"),
                            ) {
                                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("অনুমোদন", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddExpenseCard(
    defaultDate: String,
    isBusy: Boolean,
    onSubmit: (date: String, desc: String, type: String, amount: Double, onSuccess: () -> Unit) -> Unit,
) {
    var date by remember { mutableStateOf(defaultDate) }
    var description by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(BanglaUtils.expenseTypeSuggestions().first()) }
    var amount by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, Hairline),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionHeader(
                title = "নতুন খরচ যোগ করুন",
                trailing = {
                    StatusPill(
                        label = "অপেক্ষমাণ (Pending)",
                        containerColor = DawnLight,
                        contentColor = DawnDark,
                    )
                }
            )

            OutlinedTextField(
                value = date,
                onValueChange = { date = it },
                label = { Text("তারিখ (YYYY-MM-DD)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Paddy, unfocusedBorderColor = Hairline),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_expense_date_input"),
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("খরচের বিবরণ") },
                placeholder = { Text("যেমন: বার্ষিক সাধারণ সভার আপ্যায়ন") },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Paddy, unfocusedBorderColor = Hairline),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_expense_desc_input"),
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("খরচের ধরন", style = MaterialTheme.typography.labelMedium, color = InkMuted)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    BanglaUtils.expenseTypeSuggestions().forEach { suggestion ->
                        val selected = type == suggestion
                        FilterChip(
                            selected = selected,
                            onClick = { type = suggestion },
                            label = { Text(suggestion, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Paddy,
                                selectedLabelColor = Color.White,
                            ),
                        )
                    }
                }
            }

            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = { Text("টাকার পরিমাণ (৳)") },
                placeholder = { Text("যেমন: 1500") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Paddy, unfocusedBorderColor = Hairline),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_expense_amount_input"),
            )

            val parsedAmount = amount.toDoubleOrNull() ?: 0.0
            Button(
                onClick = {
                    onSubmit(date, description, type, parsedAmount) {
                        description = ""
                        amount = ""
                    }
                },
                enabled = !isBusy && description.isNotBlank() && parsedAmount > 0.0,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Ink),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("admin_expense_submit_button"),
            ) {
                if (isBusy) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                } else {
                    Icon(Icons.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("খরচ জমা দিন (Pending)", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun PublishNoticeCard(
    isBusy: Boolean,
    onSubmit: (title: String, body: String, onSuccess: () -> Unit) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, Hairline),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionHeader(title = "নতুন নোটিশ প্রকাশ করুন")

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("নোটিশের শিরোনাম") },
                placeholder = { Text("যেমন: আগামী শুক্রবার মাসিক সভা") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Paddy, unfocusedBorderColor = Hairline),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_notice_title_input"),
            )

            OutlinedTextField(
                value = body,
                onValueChange = { body = it },
                label = { Text("বিস্তারিত বিবরণ") },
                placeholder = { Text("সকল সদস্যের উদ্দেশ্যে বার্তা লিখুন...") },
                minLines = 4,
                maxLines = 8,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Paddy, unfocusedBorderColor = Hairline),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_notice_body_input"),
            )

            Button(
                onClick = {
                    onSubmit(title, body) {
                        title = ""
                        body = ""
                    }
                },
                enabled = !isBusy && title.isNotBlank() && body.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Dawn, contentColor = Ink),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("admin_notice_submit_button"),
            ) {
                if (isBusy) {
                    CircularProgressIndicator(color = Ink, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                } else {
                    Icon(Icons.Rounded.Campaign, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("নোটিশ প্রকাশ করুন", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
