package com.example.birbank_app.data.remote.dto

import com.google.firebase.firestore.DocumentId

data class MobileNumberDto(
    @DocumentId val id: String = "",
    val number: String = "",
    val operator: String = "",
    val name: String = ""
)