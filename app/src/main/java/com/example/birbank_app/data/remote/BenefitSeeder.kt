package com.example.birbank_app.data.remote


import com.google.firebase.firestore.FirebaseFirestore
import javax.inject.Inject
import kotlinx.coroutines.tasks.await

class BenefitsSeeder @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    suspend fun seedIfEmpty() {
        val existing = firestore.collection("benefit_banners").limit(1).get().await()
        if (!existing.isEmpty) return

        val batch = firestore.batch()
        fun put(collection: String, data: Map<String, Any>) {
            batch.set(firestore.collection(collection).document(), data)
        }
        put(
            "benefit_banners",
            mapOf(
                "title" to "Yığım hesabı aç və “Save & Win” lotereyasında iştirak et",
                "buttonText" to "Ətraflı",
                "imageUrl" to "",
                "colorStart" to "#C9D3FF",
                "order" to 1
            )
        )
        listOf(
            Triple("Bravo", "1%", "#6CC24A"),
            Triple("Yves Rocher", "1.5%", "#8A9A1E"),
            Triple("Günaydın", "3%", "#E07B39"),
            Triple("Karcher", "1%", "#1A1A1A"),
            Triple("Trendyol", "3%", "#F27A1A"),
            Triple("Buta Aptek", "0.5%", "#1F4BB5")
        ).forEachIndexed { index, (name, cashback, color) ->
            put(
                "benefit_special_offers",
                mapOf(
                    "name" to name,
                    "logoUrl" to "",
                    "cashbackText" to cashback,
                    "backgroundColor" to color,
                    "order" to index + 1
                )
            )
        }
        fun category(
            order: Int, title: String, icon: String, count: Int,
            badge: String? = null, enabled: Boolean = true
        ) = buildMap<String, Any> {
            put("title", title)
            put("icon", icon)
            put("partnerLogos", emptyList<String>())
            put("moreCount", count)
            if (badge != null) put("badgeText", badge)
            put("enabled", enabled)
            put("order", order)
        }
        listOf(
            category(1, "Yeni", "NEW", 109),
            category(2, "Supermarket", "SUPERMARKET", 88),
            category(3, "Tamstore", "OTHER", 0, badge = "1%"),
            category(4, "Restoran və kafelər", "RESTAURANTS", 64),
            category(5, "Elektronika", "ELECTRONICS", 311),
            category(6, "Brendlər", "BRANDS", 23),
            category(7, "Yango", "OTHER", 0, badge = "up to 12%", enabled = false),
            category(8, "Əczaçılıq və optika", "PHARMACY", 37),
            category(9, "Ev üçün", "HOME", 198),
            category(10, "Uşaq dünyası", "KIDS", 43),
            category(11, "Səyahət", "TRAVEL", 17),
            category(12, "Otellər", "HOTELS", 12),
            category(13, "Sığorta", "INSURANCE", 6),
            category(14, "Heyvan mağazaları", "PETS", 17),
            category(15, "Alış-veriş", "SHOPPING", 40),
            category(16, "Digər", "OTHER", 11)
        ).forEach { put("benefit_categories", it) }
        put(
            "benefit_premium",
            mapOf(
                "title" to "Visa təklifləri", "brand" to "VISA",
                "colorStart" to "#3B5BDB", "colorEnd" to "#6C8CFF", "order" to 1
            )
        )
        put(
            "benefit_premium",
            mapOf(
                "title" to "Mastercard təklifləri", "brand" to "MASTERCARD",
                "colorStart" to "#2B2B2E", "colorEnd" to "#555558", "order" to 2
            )
        )
        listOf("Avis Tibbi", "Life Sport", "Zəfər Tibb", "Zoomagazin", "Sufle Cake", "Bolt Market")
            .forEachIndexed { index, name ->
                put(
                    "benefit_popular",
                    mapOf("name" to name, "logoUrl" to "", "order" to index + 1)
                )
            }
        batch.commit().await()
    }
}