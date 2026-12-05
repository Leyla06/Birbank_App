package com.example.birbank_app.domain.model

data class MobileNumber(
    val id: String,
    val number: String,
    val name: String,
    val operator: String
)
class DuplicateMobileNumberException : Exception("Mobile number is already added")