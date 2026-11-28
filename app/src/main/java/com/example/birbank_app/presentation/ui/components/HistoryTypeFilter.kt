package com.example.birbank_app.presentation.ui.components

import androidx.annotation.StringRes
import com.example.birbank_app.R

enum class HistoryTypeFilter(@StringRes val label: Int) {
    ALL(R.string.filter_all),
    INCOME(R.string.filter_income),
    EXPENSE(R.string.filter_expense)
}