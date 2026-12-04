package com.example.birbank_app.presentation.screen.benefits

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import com.example.birbank_app.domain.model.BenefitCategory
import com.example.birbank_app.domain.model.Benefits
import com.example.birbank_app.domain.model.PremiumOffer
import com.example.birbank_app.presentation.theme.BirTheme

@Composable
fun BenefitsRoute(
    onBannerClick: () -> Unit = {},
    onSeeAllClick: () -> Unit = {},
    onCategoryClick: (BenefitCategory) -> Unit = {},
    onPartnerClick: (String) -> Unit = {},
    onPremiumClick: (PremiumOffer) -> Unit = {},
    viewModel: BenefitsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    BenefitsScreen(
        state = state,
        onRetry = viewModel::onRetry,
        onBannerClick = onBannerClick,
        onSeeAllClick = onSeeAllClick,
        onCategoryClick = onCategoryClick,
        onPartnerClick = onPartnerClick,
        onPremiumClick = onPremiumClick
    )
}

@Composable
fun BenefitsScreen(
    state: UiState<Benefits>,
    onRetry: () -> Unit = {},
    onBannerClick: () -> Unit = {},
    onSeeAllClick: () -> Unit = {},
    onCategoryClick: (BenefitCategory) -> Unit = {},
    onPartnerClick: (String) -> Unit = {},
    onPremiumClick: (PremiumOffer) -> Unit = {}
) {
    val colors = BirTheme.colors
    val listState = rememberLazyListState()
    val scrolled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 40
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.screenBackground)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            when (state) {
                UiState.Idle, UiState.Loading -> item(key = "skeleton") { BenefitsSkeleton() }

                is UiState.Error -> item(key = "error") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 120.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        BenefitsTopSpacer()
                        Text(
                            text = stringResource(R.string.benefits_load_error),
                            fontSize = 14.sp,
                            color = colors.textSecondary
                        )
                        TextButton(onClick = onRetry) {
                            Text(
                                text = stringResource(R.string.benefits_retry),
                                color = colors.brand
                            )
                        }
                    }
                }
                is UiState.Success -> benefitsContent(
                    benefits = state.data,
                    onBannerClick = onBannerClick,
                    onSeeAllClick = onSeeAllClick,
                    onCategoryClick = onCategoryClick,
                    onPartnerClick = onPartnerClick,
                    onPremiumClick = onPremiumClick
                )
            }
        }
        BenefitsTopBar(
            scrolled = scrolled,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}

private fun LazyListScope.benefitsContent(
    benefits: Benefits,
    onBannerClick: () -> Unit,
    onSeeAllClick: () -> Unit,
    onCategoryClick: (BenefitCategory) -> Unit,
    onPartnerClick: (String) -> Unit,
    onPremiumClick: (PremiumOffer) -> Unit
) {
    item(key = "banner") {
        val banner = benefits.banner
        if (banner != null) {
            BenefitsBanner(banner = banner, onClick = onBannerClick)
        } else {
            BenefitsTopSpacer()
        }
    }
    if (benefits.specialOffers.isNotEmpty()) {
        item(key = "special") {
            SpecialOffersSection(
                offers = benefits.specialOffers,
                onOfferClick = onPartnerClick
            )
        }
    }
    if (benefits.categories.isNotEmpty()) {
        item(key = "ecosystem") {
            Spacer(Modifier.height(24.dp))
            EcosystemSection(
                categories = benefits.categories,
                partnersCount = benefits.partnersCount,
                onSeeAllClick = onSeeAllClick,
                onCategoryClick = onCategoryClick
            )
        }
    }
    if (benefits.premiumOffers.isNotEmpty()) {
        item(key = "premium") {
            Spacer(Modifier.height(24.dp))
            PremiumSection(
                offers = benefits.premiumOffers,
                onOfferClick = onPremiumClick
            )
        }
    }
    if (benefits.popularPartners.isNotEmpty()) {
        item(key = "popular") {
            Spacer(Modifier.height(24.dp))
            PopularSection(
                partners = benefits.popularPartners,
                onPartnerClick = onPartnerClick
            )
        }
    }
}