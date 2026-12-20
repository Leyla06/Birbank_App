package com.example.birbank_app.presentation.screen.transfers

import androidx.annotation.DrawableRes
import com.example.birbank_app.R

@DrawableRes
fun bankLogo(code: String?): Int = when (code) {
    "kapital" -> R.drawable.birbanklogo
    "pasha"   -> R.drawable.pashabanklogo
    "abb"     -> R.drawable.abblogo
    "unibank" -> R.drawable.unibanklogo
    "rabita"  -> R.drawable.rabitabanklogo
    "access"  -> R.drawable.accessbanklogo
    "xalq"    -> R.drawable.xalqbanklogo
    "respublika" -> R.drawable.bankrespublikalogo
    "bankofbaku" -> R.drawable.bankofbakulogo
    else      -> R.drawable.bank
}