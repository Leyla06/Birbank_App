package com.example.birbank_app.presentation.screen.cards

import androidx.annotation.StringRes
import com.example.birbank_app.R
enum class LinkCardMode(
    @StringRes val title: Int,
    val cardName: String
) {
    LINK_CARD(R.string.link_card_title, "Linked card"),
    ACTIVATE_BIRBANK_CARD(R.string.activate_birbank_card_title, "Birbank Cashback"),
    ACTIVATE_SALARY_CARD(R.string.activate_salary_card_title, "Salary card")
}