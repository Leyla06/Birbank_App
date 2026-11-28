package com.example.birbank_app.domain.usecase

import javax.inject.Inject

class ValidatePhoneUseCase @Inject constructor(){
    operator fun invoke(nationalNumber: String): Boolean =
        nationalNumber.length == 9 && nationalNumber.all { it.isDigit() }
}