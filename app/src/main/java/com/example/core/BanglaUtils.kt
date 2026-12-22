package com.example.core

import android.net.Uri
import java.text.DecimalFormat
import java.util.Locale

object BanglaUtils {
    private val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    val monthNamesFull = listOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল",
        "মে", "জুন", "জুলাই", "আগস্ট",
        "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )

    val monthNamesShort = listOf(
        "জানু", "ফেব্রু", "মার্চ", "এপ্রি",
        "মে", "জুন", "জুলা", "আগস্ট",
        "সেপ্টে", "অক্টো", "নভে", "ডিসে"
    )

    fun toBanglaDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(bnDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toBanglaNumber(value: Int): String = toBanglaDigits(value.toString())

    fun toBanglaNumber(value: Long): String = toBanglaDigits(value.toString())

    fun formatTaka(amount: Double, includeDecimals: Boolean = false): String {
        val formatted = if (includeDecimals && amount % 1.0 != 0.0) {
            DecimalFormat("#,##,##0.00").format(amount)
        } else {
            formatSouthAsianGrouping(kotlin.math.round(amount).toLong())
        }
        return "৳ ${toBanglaDigits(formatted)}"
    }

    fun formatTakaCompact(amount: Double): String {
        val absVal = kotlin.math.abs(amount)
        val sign = if (amount < 0) "-" else ""
        val text = when {
            absVal >= 100000 -> "${String.format(Locale.US, "%.1f", absVal / 100000.0)}লক্ষ"
            absVal >= 1000 -> "${String.format(Locale.US, "%.0f", absVal / 1000.0)}হা"
            else -> kotlin.math.round(absVal).toLong().toString()
        }
        return "$sign${toBanglaDigits(text)}"
    }

    private fun formatSouthAsianGrouping(num: Long): String {
        val negative = num < 0
        val digits = kotlin.math.abs(num).toString()
        if (digits.length <= 3) return if (negative) "-$digits" else digits

        val lastThree = digits.takeLast(3)
        val remaining = digits.dropLast(3)
        val grouped = remaining.reversed()
            .chunked(2)
            .joinToString(",")
            .reversed()
        val result = "$grouped,$lastThree"
        return if (negative) "-$result" else result
    }

    fun monthName(monthNumber: Int): String =
        monthNamesFull.getOrNull(monthNumber - 1) ?: toBanglaNumber(monthNumber)

    fun monthShort(monthNumber: Int): String =
        monthNamesShort.getOrNull(monthNumber - 1) ?: toBanglaNumber(monthNumber)

    /**
     * Strictly validates that a URL is an HTTPS Google Drive or Google Docs URL
     * before allowing the app to launch it.
     */
    fun isSafeDriveOrDocsUrl(rawUrl: String?): Boolean {
        if (rawUrl.isNullOrBlank()) return false
        return try {
            val uri = Uri.parse(rawUrl.trim())
            val scheme = uri.scheme?.lowercase(Locale.US) ?: return false
            val host = uri.host?.lowercase(Locale.US) ?: return false
            scheme == "https" && (
                host == "drive.google.com" ||
                    host == "docs.google.com" ||
                    host.endsWith(".drive.google.com") ||
                    host.endsWith(".docs.google.com")
                )
        } catch (_: Exception) {
            false
        }
    }

    fun isSafeAppsScriptUrl(rawUrl: String?): Boolean {
        if (rawUrl.isNullOrBlank()) return false
        return try {
            val uri = Uri.parse(rawUrl.trim())
            val scheme = uri.scheme?.lowercase(Locale.US) ?: return false
            val host = uri.host?.lowercase(Locale.US) ?: return false
            scheme == "https" && host == "script.google.com"
        } catch (_: Exception) {
            false
        }
    }

    fun formatDateDisplay(isoDate: String?): String {
        if (isoDate.isNullOrBlank()) return "—"
        val clean = isoDate.trim().take(10)
        val parts = clean.split("-")
        return if (parts.size == 3) {
            val y = toBanglaDigits(parts[0])
            val m = parts[1].toIntOrNull()?.let { monthShort(it) } ?: toBanglaDigits(parts[1])
            val d = toBanglaDigits(parts[2].trimStart('0').ifEmpty { "0" })
            "$d $m $y"
        } else {
            toBanglaDigits(clean)
        }
    }

    fun expenseStatusLabelBn(status: String): String = when (status.uppercase(Locale.US)) {
        "APPROVED" -> "অনুমোদিত"
        "PENDING" -> "অপেক্ষমাণ"
        "REJECTED" -> "প্রত্যাখ্যাত"
        else -> status
    }

    fun expenseTypeSuggestions(): List<String> = listOf(
        "কার্যালয় ও আপ্যায়ন",
        "অনুষ্ঠান ও সভা",
        "কল্যাণ তহবিল",
        "যাতায়াত ও যোগাযোগ",
        "প্রিন্টিং ও স্টেশনারি",
        "ব্যাংক চার্জ",
        "অন্যান্য"
    )
}
