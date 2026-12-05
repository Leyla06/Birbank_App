package com.example.birbank_app.domain.model

data class EdvAccount(
    val isJoined: Boolean = true,
    val isHiddenOnHome: Boolean = false,
    val autoAddReceipts: Boolean = false,
    val fiscalId: String = ""
)