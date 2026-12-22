package com.example.data

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class AppSettings(
    val orgName: String = "নবদিগন্ত ফোরাম",
    val subtitle: String = "সদস্যদের হিসাব ও তথ্য",
    val monthlyRate: Double = 500.0,
    val year: Int = 2026,
    val admissionFee: Double = 1000.0,
    val driveFolderId: String = "1DCQVtAf2c4W0gTiwSoxkuKbPd83C2GMB",
)

@JsonClass(generateAdapter = true)
data class UserSession(
    val memberId: String = "",
    val name: String = "",
    val role: String = "MEMBER",
) {
    val isAdmin: Boolean get() = role.equals("ADMIN", ignoreCase = true)
}

@JsonClass(generateAdapter = true)
data class MonthDepositRecord(
    val month: Int,
    val paid: Boolean,
    val shares: Int = 1,
    val dueAmount: Double = 0.0,
    val paidAmount: Double = 0.0,
    val paymentDate: String = "",
    val receiptRef: String = "",
)

@JsonClass(generateAdapter = true)
data class MyDepositsData(
    val year: Int = 2026,
    val memberId: String = "",
    val memberName: String = "",
    val shares: Int = 1,
    val monthlyRate: Double = 500.0,
    val totalPaid: Double = 0.0,
    val paidMonths: Int = 0,
    val totalMonths: Int = 12,
    val months: List<MonthDepositRecord> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class MonthlyBarPoint(
    val month: Int,
    val amount: Double,
)

@JsonClass(generateAdapter = true)
data class ExpenseItem(
    val expenseId: String,
    val date: String,
    val description: String,
    val type: String,
    val amount: Double,
    val status: String,
    val createdBy: String = "",
    val reviewedBy: String = "",
    val reviewNote: String = "",
)

@JsonClass(generateAdapter = true)
data class FundData(
    val year: Int = 2026,
    val currentBalance: Double = 0.0,
    val totalDeposits: Double = 0.0,
    val totalExpenses: Double = 0.0,
    val admissionFees: Double = 0.0,
    val monthlyDeposits: List<MonthlyBarPoint> = emptyList(),
    val expenses: List<ExpenseItem> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class MemberItem(
    val memberId: String,
    val name: String,
    val shares: Int = 1,
    val joinDate: String = "",
    val status: String = "ACTIVE",
    val monthStatuses: List<Boolean> = List(12) { false },
    val phone: String? = null,
    val formUrl: String? = null,
) {
    val paidCount: Int get() = monthStatuses.count { it }
    val unpaidCount: Int get() = (12 - paidCount).coerceAtLeast(0)
    val unpaidMonths: List<Int>
        get() = monthStatuses.mapIndexedNotNull { idx, isPaid -> if (!isPaid) idx + 1 else null }
}

@JsonClass(generateAdapter = true)
data class NoticeItem(
    val noticeId: String,
    val title: String,
    val body: String,
    val authorId: String = "",
    val authorName: String = "অ্যাডমিন",
    val createdAt: String = "",
)

@JsonClass(generateAdapter = true)
data class BootstrapData(
    val settings: AppSettings = AppSettings(),
    val user: UserSession = UserSession(),
    val myDeposits: MyDepositsData = MyDepositsData(),
    val fund: FundData = FundData(),
    val members: List<MemberItem> = emptyList(),
    val notices: List<NoticeItem> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class ApiResponse(
    val ok: Boolean = false,
    val success: Boolean? = null,
    val error: String? = null,
    val message: String? = null,
    val token: String? = null,
    val sessionToken: String? = null,
    val unauthorized: Boolean? = null,
    val forbidden: Boolean? = null,
    val locked: Boolean? = null,
    val year: Int? = null,
    val app: String? = null,
    val status: String? = null,
    val data: BootstrapData? = null,
    val dashboard: BootstrapData? = null,
) {
    fun effectivePayload(): BootstrapData? = data ?: dashboard
}
