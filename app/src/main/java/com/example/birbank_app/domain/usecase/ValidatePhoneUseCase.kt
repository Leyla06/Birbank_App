package com.example.birbank_app.domain.usecase

import com.example.birbank_app.domain.model.PhoneNumber
import javax.inject.Inject

class ValidatePhoneUseCase @Inject constructor() {
    operator fun invoke(nationalNumber: String): Boolean = PhoneNumber.isValid(nationalNumber)
}