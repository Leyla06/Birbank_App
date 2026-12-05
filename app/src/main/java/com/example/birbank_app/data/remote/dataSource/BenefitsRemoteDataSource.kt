package com.example.birbank_app.data.remote.dataSource

import com.example.birbank_app.data.remote.dto.BenefitBannerDto
import com.example.birbank_app.data.remote.dto.BenefitCategoryDto
import com.example.birbank_app.data.remote.dto.PartnerDto
import com.example.birbank_app.data.remote.dto.PopularPartnerDto
import com.example.birbank_app.data.remote.dto.PremiumOfferDto
import com.example.birbank_app.data.remote.dto.SpecialOfferDto
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import javax.inject.Inject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class BenefitsRemoteDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    fun observeBanners(): Flow<List<BenefitBannerDto>> = observeOrdered("benefit_banners", limit = 1)

    fun observeSpecialOffers(): Flow<List<SpecialOfferDto>> = observeOrdered("benefit_special_offers")

    fun observeCategories(): Flow<List<BenefitCategoryDto>> = observeOrdered("benefit_categories")

    fun observePremiumOffers(): Flow<List<PremiumOfferDto>> = observeOrdered("benefit_premium")

    fun observePopularPartners(): Flow<List<PopularPartnerDto>> = observeOrdered("benefit_popular")
    fun observePartners(): Flow<List<PartnerDto>> = observeOrdered("benefit_partners")

    private inline fun <reified T : Any> observeOrdered(
        collection: String,
        limit: Long? = null
    ): Flow<List<T>> = callbackFlow {
        var query: Query = firestore.collection(collection).orderBy("order")
        if (limit != null) query = query.limit(limit)
        val registration = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            trySend(snapshot?.toObjects(T::class.java).orEmpty())
        }
        awaitClose { registration.remove() }
    }
}