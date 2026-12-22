package com.example.core

/**
 * Centralized live configuration for নবদিগন্ত ফোরাম (Nabodigonto Forum).
 * Mirrors the exact Apps Script + Google Sheets backend configuration.
 */
object AppConfig {
    const val APP_NAME = "নবদিগন্ত ফোরাম"
    const val WEB_APP_URL =
        "https://script.google.com/macros/s/AKfycbxMJVA0vC9teCvS3HVL5dPpn7vlfhCH5WgYys05e-Gp7YYpQvxPTLUyO1vCKBRFA-9Rsg/exec"
    const val DRIVE_FORMS_FOLDER_ID = "1DCQVtAf2c4W0gTiwSoxkuKbPd83C2GMB"

    object Sheets {
        const val USERS = "00_Users"
        const val MEMBERS = "01_Members"
        const val DEPOSITS = "02_Monthly_Deposit"
        const val MAIN_FUND = "03_Main_Fund"
        const val EXPENSES = "04_Expenses"
        const val SETTINGS = "05_Settings"
        const val AUDIT_LOG = "06_Audit_Log"
        const val NOTICES = "07_Notices"
    }

    object Auth {
        const val SESSION_HOURS = 6
        const val MAX_FAILED_PINS = 5
        const val LOCK_MINUTES = 15
    }
}
