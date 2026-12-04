package com.example.birbank_app.presentation.screen.benefits

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.birbank_app.R
import com.example.birbank_app.domain.model.BenefitCategory
import com.example.birbank_app.domain.model.PopularPartner
import com.example.birbank_app.domain.model.PremiumBrand
import com.example.birbank_app.domain.model.PremiumOffer
import com.example.birbank_app.domain.model.SpecialOffer
import com.example.birbank_app.presentation.theme.BirTheme
import com.example.birbank_app.presentation.utils.parseHexColor

private val RowPadding = PaddingValues(horizontal = 16.dp)

@Composable
private fun BenefitsSectionTitle(text: String) {
    Text(
        text = text,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = BirTheme.colors.textPrimary,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}

@Composable
private fun PartnerLogo(
    name: String,
    logoUrl: String,
    background: Color,
    shape: Shape,
    modifier: Modifier = Modifier,
    textSize: TextUnit = 24.sp
) {
    val colors = BirTheme.colors
    val textColor = if (background == colors.chip) colors.textSecondary else Color.White
    Box(
        modifier = modifier
            .clip(shape)
            .background(background),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name.trim().take(2).uppercase(),
            fontSize = textSize,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
        if (logoUrl.isNotBlank()) {
            AsyncImage(
                model = logoUrl,
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun CashbackBadge(text: String, modifier: Modifier = Modifier) {
    val colors = BirTheme.colors
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50.dp))
            .background(colors.surface)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Diamond,
            contentDescription = null,
            tint = colors.purple,
            modifier = Modifier.size(11.dp)
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary
        )
    }
}

@Composable
fun SpecialOffersSection(offers: List<SpecialOffer>, onOfferClick: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        BenefitsSectionTitle(
            stringResource(R.string.benefits_special)
        )
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(
            contentPadding = RowPadding,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(offers, key = { it.id }) { offer ->
                SpecialOfferItem(
                    offer = offer,
                    onClick = { onOfferClick(offer.id) })
            }
        }
    }
}

@Composable
private fun SpecialOfferItem(offer: SpecialOffer, onClick: () -> Unit) {
    val colors = BirTheme.colors
    Column(
        modifier = Modifier
            .width(110.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.BottomCenter) {
            PartnerLogo(
                name = offer.name,
                logoUrl = offer.logoUrl,
                background = parseHexColor(offer.backgroundHex) ?: colors.chip,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.size(110.dp),
                textSize = 30.sp
            )
            if (offer.cashbackText.isNotBlank()) {
                CashbackBadge(
                    text = offer.cashbackText,
                    modifier = Modifier.offset(y = 10.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = offer.name,
            fontSize = 13.sp,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}


@Composable
fun EcosystemSection(
    categories: List<BenefitCategory>,
    partnersCount: Int,
    onSeeAllClick: () -> Unit,
    onCategoryClick: (BenefitCategory) -> Unit
) {
    val colors = BirTheme.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.benefits_ecosystem),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
            Row(
                modifier = Modifier.clickable(onClick = onSeeAllClick),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.benefits_all, partnersCount),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.brand
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = colors.textSecondary
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(
            contentPadding = RowPadding,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories, key = { it.id }) { category ->
                CategoryCard(
                    category = category,
                    onClick = { onCategoryClick(category) })
            }
        }
    }
}

@Composable
private fun CategoryCard(category: BenefitCategory, onClick: () -> Unit) {
    val colors = BirTheme.colors
    val iconUi = category.icon.toUi()
    val hasImage = category.featuredImageUrl != null
    val background = when {
        hasImage -> parseHexColor(category.featuredColorHex) ?: colors.chip
        !category.enabled -> colors.chip
        else -> colors.surface
    }

    Box(
        modifier = Modifier
            .size(width = 112.dp, height = 144.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(background)
            .clickable(enabled = category.enabled, onClick = onClick)
    ) {
        if (hasImage) {
            AsyncImage(
                model = category.featuredImageUrl,
                contentDescription = category.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            category.badgeText?.let {
                CashbackBadge(
                    text = it,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(if (category.enabled) 1f else 0.6f)
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Icon(
                        imageVector = iconUi.icon,
                        contentDescription = null,
                        tint = iconUi.tint,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = category.title,
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = if (category.enabled) colors.textPrimary else colors.textSecondary
                    )
                }
                if (category.badgeText != null) {
                    CashbackBadge(
                        text = category.badgeText
                    )
                } else {
                    LogoStack(
                        logos = category.partnerLogos,
                        moreCount = category.moreCount
                    )
                }
            }
        }
    }
}

@Composable
private fun LogoStack(logos: List<String>, moreCount: Int) {
    val colors = BirTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
            logos.take(3).forEach { url ->
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(colors.chip)
                        .border(2.dp, colors.surface, CircleShape)
                ) {
                    if (url.isNotBlank()) {
                        AsyncImage(
                            model = url,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
        if (moreCount > 0) {
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "+$moreCount",
                fontSize = 12.sp,
                color = colors.textPrimary,
                modifier = Modifier
                    .clip(RoundedCornerShape(50.dp))
                    .background(colors.chip)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}


@Composable
fun PremiumSection(offers: List<PremiumOffer>, onOfferClick: (PremiumOffer) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        BenefitsSectionTitle(
            stringResource(R.string.benefits_premium)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            offers.take(2).forEach { offer ->
                PremiumCard(
                    offer = offer,
                    onClick = { onOfferClick(offer) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun PremiumCard(offer: PremiumOffer, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = BirTheme.colors
    val start = parseHexColor(offer.colorStartHex) ?: colors.chip
    val end = parseHexColor(offer.colorEndHex) ?: start

    Box(
        modifier = modifier
            .height(76.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(listOf(start, end)))
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Text(
            text = offer.title,
            fontSize = 15.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            maxLines = 2,
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth(0.75f)
        )
        when (offer.brand) {
            PremiumBrand.VISA -> Text(
                text = "VISA",
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic,
                color = Color.White,
                modifier = Modifier.align(Alignment.BottomEnd)
            )
            PremiumBrand.MASTERCARD -> MastercardMark(
                Modifier.align(Alignment.BottomEnd)
            )
        }
    }
}

@Composable
private fun MastercardMark(modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(width = 34.dp, height = 22.dp)) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(Color(0xFFEB001B))
                .align(Alignment.CenterStart)
        )
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(Color(0xFFF79E1B).copy(alpha = 0.9f))
                .align(Alignment.CenterEnd)
        )
    }
}


@Composable
fun PopularSection(partners: List<PopularPartner>, onPartnerClick: (String) -> Unit) {
    val colors = BirTheme.colors
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface)
    ) {
        Column(modifier = Modifier.padding(vertical = 16.dp)) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = stringResource(R.string.benefits_popular_label),
                    fontSize = 11.sp,
                    color = colors.textSecondary
                )
                Text(
                    text = stringResource(R.string.benefits_popular_title),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(
                contentPadding = RowPadding,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(partners, key = { it.id }) { partner ->
                    Column(
                        modifier = Modifier
                            .width(76.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onPartnerClick(partner.id) },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        PartnerLogo(
                            name = partner.name,
                            logoUrl = partner.logoUrl,
                            background = colors.chip,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.size(76.dp),
                            textSize = 20.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = partner.name,
                            fontSize = 12.sp,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}