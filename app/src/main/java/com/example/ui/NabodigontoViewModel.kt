package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.BanglaUtils
import com.example.data.ApiResult
import com.example.data.BootstrapData
import com.example.data.NabodigontoRepository
import com.example.data.SessionPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab(val labelBn: String, val tag: String) {
    MY_DEPOSITS("আমার জমা", "tab_my_deposits"),
    FUND("ফান্ড", "tab_fund"),
    MEMBERS("সদস্য", "tab_members"),
    NOTICES("নোটিশ", "tab_notices"),
    ADMIN("ব্যবস্থাপনা", "tab_admin"),
}

data class MainUiState(
    val isRestoringSession: Boolean = false,
    val isLoggedIn: Boolean = false,
    val isBusy: Boolean = false,
    val isRefreshing: Boolean = false,
    val scriptUrl: String = "",
    val lastMemberId: String = "",
    val loginError: String? = null,
    val pingStatus: String? = null,
    val pingSuccess: Boolean? = null,
    val isPinging: Boolean = false,
    val activeTab: AppTab = AppTab.MY_DEPOSITS,
    val data: BootstrapData? = null,
    val snackMessage: String? = null,
    val snackIsError: Boolean = false,
)

class NabodigontoViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = NabodigontoRepository(SessionPreferences(application))

    private val _uiState = MutableStateFlow(
        MainUiState(
            scriptUrl = repository.getScriptUrl(),
            lastMemberId = repository.getLastMemberId(),
            isRestoringSession = repository.hasSavedSession(),
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        if (repository.hasSavedSession()) {
            restoreSession()
        }
    }

    private fun restoreSession() {
        viewModelScope.launch {
            when (val res = repository.refreshBootstrap()) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isRestoringSession = false,
                            isLoggedIn = true,
                            data = res.data,
                            activeTab = AppTab.MY_DEPOSITS,
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isRestoringSession = false,
                            isLoggedIn = false,
                            loginError = if (res.unauthorized) null else res.message,
                        )
                    }
                }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        val isAdmin = _uiState.value.data?.user?.isAdmin == true
        if (tab == AppTab.ADMIN && !isAdmin) return
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun saveScriptUrl(url: String) {
        val cleaned = url.trim().ifBlank { com.example.core.AppConfig.WEB_APP_URL }
        repository.saveScriptUrl(cleaned)
        _uiState.update {
            it.copy(
                scriptUrl = repository.getScriptUrl(),
                loginError = null,
                pingStatus = "URL সংরক্ষিত হয়েছে।",
                pingSuccess = true,
            )
        }
    }

    fun testServerConnection(urlToTest: String) {
        val cleaned = urlToTest.trim()
        if (!BanglaUtils.isSafeAppsScriptUrl(cleaned)) {
            _uiState.update {
                it.copy(
                    pingStatus = "সঠিক Apps Script URL দিন (https://script.google.com/...)।",
                    pingSuccess = false,
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isPinging = true, pingStatus = null, pingSuccess = null) }
            when (val res = repository.pingServer(cleaned)) {
                is ApiResult.Success -> {
                    repository.saveScriptUrl(cleaned)
                    val yearText = res.data.year?.let { " (বছর: ${BanglaUtils.toBanglaNumber(it)})" }.orEmpty()
                    _uiState.update {
                        it.copy(
                            isPinging = false,
                            scriptUrl = cleaned,
                            pingSuccess = true,
                            pingStatus = "সার্ভার সংযোগ সফল$yearText!",
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isPinging = false,
                            pingSuccess = false,
                            pingStatus = res.message,
                        )
                    }
                }
            }
        }
    }

    fun clearPingStatus() {
        _uiState.update { it.copy(pingStatus = null, pingSuccess = null) }
    }

    fun clearLoginError() {
        _uiState.update { it.copy(loginError = null) }
    }

    fun clearSnackMessage() {
        _uiState.update { it.copy(snackMessage = null, snackIsError = false) }
    }

    fun login(memberId: String, pin: String) {
        val url = _uiState.value.scriptUrl
        if (!BanglaUtils.isSafeAppsScriptUrl(url)) {
            _uiState.update {
                it.copy(
                    loginError = "প্রথমে উপরের সেটিংস আইকন থেকে Apps Script Web App URL সেট করুন।"
                )
            }
            return
        }
        val cleanId = memberId.trim().uppercase()
        val cleanPin = pin.trim()
        if (cleanId.isBlank()) {
            _uiState.update { it.copy(loginError = "সদস্য আইডি লিখুন (যেমন: NF-001)।") }
            return
        }
        if (!Regex("^\\d{6}$").matches(cleanPin)) {
            _uiState.update { it.copy(loginError = "৬ সংখ্যার পিন লিখুন।") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, loginError = null) }
            when (val res = repository.login(cleanId, cleanPin)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            isLoggedIn = true,
                            lastMemberId = cleanId,
                            data = res.data,
                            activeTab = AppTab.MY_DEPOSITS,
                            loginError = null,
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(isBusy = false, loginError = res.message)
                    }
                }
            }
        }
    }

    fun refreshAll() {
        if (!_uiState.value.isLoggedIn) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            when (val res = repository.refreshBootstrap()) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isRefreshing = false,
                            data = res.data,
                            snackMessage = "সর্বশেষ তথ্য হালনাগাদ হয়েছে।",
                            snackIsError = false,
                        )
                    }
                }
                is ApiResult.Error -> {
                    handleSessionAwareError(res)
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _uiState.update {
                MainUiState(
                    scriptUrl = repository.getScriptUrl(),
                    lastMemberId = repository.getLastMemberId(),
                    isLoggedIn = false,
                )
            }
        }
    }

    fun recordDeposit(
        memberId: String,
        month: Int,
        paidAmount: Double?,
        paymentDate: String,
        receiptRef: String,
        onSuccess: () -> Unit = {},
    ) {
        val activeYear = _uiState.value.data?.settings?.year ?: 2026
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            when (
                val res = repository.recordDeposit(
                    memberId = memberId,
                    month = month,
                    year = activeYear,
                    paidAmount = paidAmount,
                    paymentDate = paymentDate,
                    receiptRef = receiptRef,
                )
            ) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            data = res.data,
                            snackMessage = res.message ?: "জমা সংরক্ষিত হয়েছে।",
                            snackIsError = false,
                        )
                    }
                    onSuccess()
                }
                is ApiResult.Error -> handleSessionAwareError(res)
            }
        }
    }

    fun addExpense(
        date: String,
        description: String,
        type: String,
        amount: Double,
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            when (val res = repository.addExpense(date, description, type, amount)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            data = res.data,
                            snackMessage = res.message ?: "নতুন খরচ যুক্ত হয়েছে।",
                            snackIsError = false,
                        )
                    }
                    onSuccess()
                }
                is ApiResult.Error -> handleSessionAwareError(res)
            }
        }
    }

    fun reviewExpense(expenseId: String, decision: String, note: String = "") {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            when (val res = repository.reviewExpense(expenseId, decision, note)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            data = res.data,
                            snackMessage = res.message ?: "সিদ্ধান্ত সংরক্ষিত হয়েছে।",
                            snackIsError = false,
                        )
                    }
                }
                is ApiResult.Error -> handleSessionAwareError(res)
            }
        }
    }

    fun publishNotice(title: String, body: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            when (val res = repository.publishNotice(title, body)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            data = res.data,
                            snackMessage = res.message ?: "নোটিশ প্রকাশিত হয়েছে।",
                            snackIsError = false,
                        )
                    }
                    onSuccess()
                }
                is ApiResult.Error -> handleSessionAwareError(res)
            }
        }
    }

    private fun handleSessionAwareError(err: ApiResult.Error) {
        if (err.unauthorized) {
            _uiState.update {
                MainUiState(
                    scriptUrl = repository.getScriptUrl(),
                    lastMemberId = repository.getLastMemberId(),
                    isLoggedIn = false,
                    loginError = err.message,
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    isBusy = false,
                    isRefreshing = false,
                    snackMessage = err.message,
                    snackIsError = true,
                )
            }
        }
    }
}
