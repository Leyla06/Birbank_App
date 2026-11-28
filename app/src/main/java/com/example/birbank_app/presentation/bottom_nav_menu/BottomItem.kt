package com.example.birbank_app.presentation.bottom_nav_menu

import android.media.Image
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.birbank_app.R
import com.example.birbank_app.presentation.navigation.Routes

enum class BottomItem(
    val route: String,
    @StringRes val labelRes: Int,
    @DrawableRes val icon: Int,
    val createRoute: (phone: String) -> String
) {
    HOME(Routes.HOME, R.string.tab_home, R.drawable.birbank_cart, Routes::home),
    BENEFITS(Routes.BENEFITS, R.string.tab_benefits, R.drawable.benefits, Routes::benefits),
    QR_PAY(Routes.QR_PAY, R.string.tab_qr, R.drawable.scan, Routes::qrPay),
    PAYMENTS(Routes.PAYMENTS, R.string.tab_payments, R.drawable.wallet, Routes::payments),
    MORE(Routes.MORE, R.string.tab_more, R.drawable.more, Routes::more)
}