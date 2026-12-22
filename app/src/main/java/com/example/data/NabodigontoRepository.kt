package com.example.data

import com.example.core.AppConfig

class NabodigontoRepository(
    private val prefs: SessionPreferences,
    private val api: NabodigontoApiClient = NabodigontoApiClient(),
) {
    fun getScriptUrl(): String = prefs.scriptUrl
    fun saveScriptUrl(url: String) {
        prefs.scriptUrl = url.trim().ifBlank { AppConfig.WEB_APP_URL }
    }

    fun resetScriptUrlToDefault(): String = prefs.resetScriptUrlToDefault()

    fun getLastMemberId(): String = prefs.lastMemberId
    fun hasSavedSession(): Boolean = prefs.sessionToken.isNotBlank() && prefs.scriptUrl.isNotBlank()

    suspend fun pingServer(urlOverride: String? = null): ApiResult<ApiResponse> {
        val targetUrl = urlOverride?.trim()?.ifBlank { prefs.scriptUrl } ?: prefs.scriptUrl
        return api.ping(targetUrl)
    }

    suspend fun login(memberId: String, pin: String): ApiResult<BootstrapData> {
        val cleanId = memberId.trim().uppercase()
        val result = api.post(
            prefs.scriptUrl,
            mapOf(
                "action" to "login",
                "memberId" to cleanId,
                "pin" to pin.trim(),
            )
        )
        return when (result) {
            is ApiResult.Error -> result
            is ApiResult.Success -> {
                val token = result.data.token ?: result.data.sessionToken.orEmpty()
                if (token.isNotBlank()) {
                    prefs.sessionToken = token
                }
                val bootstrap = result.data.effectivePayload()
                    ?: run {
                        // If login returned token without embedded dashboard, fetch getDashboard right away
                        if (token.isNotBlank()) {
                            return refreshBootstrap()
                        }
                        return ApiResult.Error("লগইন তথ্য পাওয়া যায়নি।")
                    }
                prefs.lastMemberId = cleanId
                prefs.cachedUserName = bootstrap.user.name
                prefs.cachedUserRole = bootstrap.user.role
                ApiResult.Success(bootstrap, result.message)
            }
        }
    }

    suspend fun refreshBootstrap(): ApiResult<BootstrapData> {
        val token = prefs.sessionToken
        if (token.isBlank()) return ApiResult.Error("সেশন পাওয়া যায়নি।", unauthorized = true)
        return handleDataCall(
            mapOf(
                "action" to "getDashboard",
                "token" to token,
            )
        )
    }

    suspend fun logout() {
        val token = prefs.sessionToken
        prefs.clearSession()
        if (token.isNotBlank() && prefs.scriptUrl.isNotBlank()) {
            api.post(
                prefs.scriptUrl,
                mapOf("action" to "logout", "token" to token)
            )
        }
    }

    suspend fun recordDeposit(
        memberId: String,
        month: Int,
        year: Int,
        paidAmount: Double?,
        paymentDate: String,
        receiptRef: String,
    ): ApiResult<BootstrapData> = handleDataCall(
        mapOf(
            "action" to "adminMarkPaid",
            "token" to prefs.sessionToken,
            "memberId" to memberId.trim().uppercase(),
            "month" to month,
            "year" to year,
            "paidAmount" to paidAmount,
            "amount" to paidAmount,
            "paymentDate" to paymentDate.trim(),
            "date" to paymentDate.trim(),
            "receiptRef" to receiptRef.trim(),
            "ref" to receiptRef.trim(),
        )
    )

    suspend fun addExpense(
        date: String,
        description: String,
        type: String,
        amount: Double,
    ): ApiResult<BootstrapData> = handleDataCall(
        mapOf(
            "action" to "adminAddExpense",
            "token" to prefs.sessionToken,
            "date" to date.trim(),
            "description" to description.trim(),
            "type" to type.trim(),
            "amount" to amount,
        )
    )

    suspend fun reviewExpense(
        expenseId: String,
        decision: String,
        note: String = "",
    ): ApiResult<BootstrapData> = handleDataCall(
        mapOf(
            "action" to "adminSetExpenseStatus",
            "token" to prefs.sessionToken,
            "expenseId" to expenseId,
            "decision" to decision,
            "status" to decision,
            "note" to note.trim(),
        )
    )

    suspend fun publishNotice(
        title: String,
        body: String,
    ): ApiResult<BootstrapData> = handleDataCall(
        mapOf(
            "action" to "adminAddNotice",
            "token" to prefs.sessionToken,
            "title" to title.trim(),
            "body" to body.trim(),
        )
    )

    private suspend fun handleDataCall(payload: Map<String, Any?>): ApiResult<BootstrapData> {
        val result = api.post(prefs.scriptUrl, payload)
        return when (result) {
            is ApiResult.Error -> {
                if (result.unauthorized) {
                    prefs.clearSession()
                }
                result
            }
            is ApiResult.Success -> {
                val data = result.data.effectivePayload()
                    ?: run {
                        // If a write endpoint returned ok:true without embedded dashboard payload, refresh it
                        if (payload["action"] != "getDashboard") {
                            return refreshBootstrap()
                        }
                        return ApiResult.Error("সার্ভার থেকে খালি উত্তর এসেছে।")
                    }
                prefs.cachedUserName = data.user.name
                prefs.cachedUserRole = data.user.role
                ApiResult.Success(data, result.message)
            }
        }
    }
}
