package com.example.birbank_app.presentation.utils

import androidx.annotation.DrawableRes
import com.example.birbank_app.R
import com.example.birbank_app.domain.model.CardDesign

@DrawableRes
fun CardDesign.toDrawable(): Int = when (this) {
    CardDesign.CASHBACK -> R.drawable.birbank_card
}