package com.example.birbank_app.presentation.components

import androidx.annotation.DrawableRes
import com.example.birbank_app.R

@DrawableRes
fun operatorLogo(operator: String?): Int? = when (operator) {
    "Azercell" -> R.drawable.azercelllogo
    "Bakcell"  -> R.drawable.bakcelllogo
    "Nar"      -> R.drawable.narlogo
    else       -> null
}