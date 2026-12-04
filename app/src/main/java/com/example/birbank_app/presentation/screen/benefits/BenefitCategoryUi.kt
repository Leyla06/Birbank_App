package com.example.birbank_app.presentation.screen.benefits

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.birbank_app.domain.model.BenefitCategoryIcon

data class CategoryIconUi(
    val icon: ImageVector,
    val tint: Color
)

fun BenefitCategoryIcon.toUi(): CategoryIconUi = when (this) {
    BenefitCategoryIcon.NEW -> CategoryIconUi(
        Icons.Default.AutoAwesome,
        Color(0xFFE8556D)
    )
    BenefitCategoryIcon.SUPERMARKET -> CategoryIconUi(
        Icons.Default.ShoppingCart,
        Color(0xFF2EAD6B)
    )
    BenefitCategoryIcon.RESTAURANTS -> CategoryIconUi(
        Icons.Default.Restaurant,
        Color(0xFFF08A24)
    )
    BenefitCategoryIcon.ELECTRONICS -> CategoryIconUi(
        Icons.Default.Devices,
        Color(0xFF2A9D8F)
    )
    BenefitCategoryIcon.BRANDS -> CategoryIconUi(
        Icons.Default.WorkspacePremium,
        Color(0xFFB07A3C)
    )
    BenefitCategoryIcon.HOME -> CategoryIconUi(
        Icons.Default.Home,
        Color(0xFF3A3A3E)
    )
    BenefitCategoryIcon.KIDS -> CategoryIconUi(
        Icons.Default.ChildCare,
        Color(0xFFF08A24)
    )
    BenefitCategoryIcon.TRAVEL -> CategoryIconUi(
        Icons.Default.Flight,
        Color(0xFF3B82C4)
    )
    BenefitCategoryIcon.HOTELS -> CategoryIconUi(
        Icons.Default.Hotel,
        Color(0xFFE8556D)
    )
    BenefitCategoryIcon.PHARMACY -> CategoryIconUi(
        Icons.Default.LocalPharmacy,
        Color(0xFF2A9D8F)
    )
    BenefitCategoryIcon.INSURANCE -> CategoryIconUi(
        Icons.Default.Shield,
        Color(0xFF2EAD6B)
    )
    BenefitCategoryIcon.PETS -> CategoryIconUi(
        Icons.Default.Pets,
        Color(0xFFD9682B)
    )
    BenefitCategoryIcon.SHOPPING -> CategoryIconUi(
        Icons.Default.ShoppingBag,
        Color(0xFFC9973A)
    )
    BenefitCategoryIcon.OTHER -> CategoryIconUi(
        Icons.Default.MoreHoriz,
        Color(0xFF6B6B70)
    )
}