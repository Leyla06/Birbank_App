package com.example.birbank_app.data.repository

import com.example.birbank_app.data.remote.dataSource.BenefitsRemoteDataSource
import com.example.birbank_app.data.remote.dto.BenefitBannerDto
import com.example.birbank_app.data.remote.dto.BenefitCategoryDto
import com.example.birbank_app.data.remote.dto.PopularPartnerDto
import com.example.birbank_app.data.remote.dto.PremiumOfferDto
import com.example.birbank_app.data.remote.dto.SpecialOfferDto
import com.example.birbank_app.domain.model.BenefitCategoryIcon
import com.example.birbank_app.domain.model.PremiumBrand
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BenefitsRepositoryImplTest {
    private val remote = mockk<BenefitsRemoteDataSource>()
    private val repository = BenefitsRepositoryImpl(remote)

    private fun stubRemote(
        banners: List<BenefitBannerDto> = emptyList(),
        categories: List<BenefitCategoryDto> = emptyList()
    ) {
        every { remote.observeBanners() } returns flowOf(banners)
        every { remote.observeSpecialOffers() } returns flowOf(
            listOf(SpecialOfferDto(id = "s1", name = "Bravo", cashbackText = "1%"))
        )
        every { remote.observeCategories() } returns flowOf(categories)
        every { remote.observePremiumOffers() } returns flowOf(
            listOf(PremiumOfferDto(id = "p1", title = "Mastercard", brand = "MASTERCARD"))
        )
        every { remote.observePopularPartners() } returns flowOf(
            listOf(PopularPartnerDto(id = "pp1", name = "Avis"))
        )
    }

    @Test
    fun `maps every section to domain models`() = runTest {
        stubRemote(
            banners = listOf(BenefitBannerDto(id = "b1", title = "Banner", colorStart = "#C9D3FF")),
            categories = listOf(BenefitCategoryDto(id = "c1", title = "Supermarket", icon = "SUPERMARKET", moreCount = 88))
        )

        val result = repository.observeBenefits().first()

        assertEquals("Banner", result.banner?.title)
        assertEquals("Bravo", result.specialOffers.single().name)
        assertEquals(BenefitCategoryIcon.SUPERMARKET, result.categories.single().icon)
        assertEquals(PremiumBrand.MASTERCARD, result.premiumOffers.single().brand)
        assertEquals("Avis", result.popularPartners.single().name)
    }

    @Test
    fun `unknown icon key falls back to OTHER and blank optional fields become null`() = runTest {
        stubRemote(
            categories = listOf(
                BenefitCategoryDto(id = "c1", icon = "WHATEVER", badgeText = "", featuredImageUrl = "  ")
            )
        )

        val category = repository.observeBenefits().first().categories.single()

        assertEquals(BenefitCategoryIcon.OTHER, category.icon)
        assertNull(category.badgeText)
        assertNull(category.featuredImageUrl)
    }

    @Test
    fun `banner is null when the collection is empty and partners count is the sum of categories`() = runTest {
        stubRemote(
            banners = emptyList(),
            categories = listOf(
                BenefitCategoryDto(id = "c1", moreCount = 88),
                BenefitCategoryDto(id = "c2", moreCount = 109)
            )
        )

        val result = repository.observeBenefits().first()

        assertNull(result.banner)
        assertEquals(197, result.partnersCount)
    }
}
