package com.example.birbank_app.presentation.screen.benefits

import androidx.annotation.DrawableRes
import com.example.birbank_app.R

@DrawableRes
fun partnerLogoRes(name: String): Int? = when (name.trim().lowercase()) {
    "bravo"       -> R.drawable.logo_bravo
    "yves rocher" -> R.drawable.logo_yves_rocher
    "günaydın", "gunaydin" -> R.drawable.logo_gunaydin
    "karcher"     -> R.drawable.logo_karcher
    "trendyol"    -> R.drawable.logo_trendyol
    "buta aptek"  -> R.drawable.logo_buta_aptek
    else -> null
}