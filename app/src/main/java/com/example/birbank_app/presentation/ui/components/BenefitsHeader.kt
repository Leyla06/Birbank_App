package com.example.birbank_app.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.birbank_app.R
import com.example.birbank_app.domain.model.BenefitBanner
import com.example.birbank_app.presentation.ui.theme.BirTheme
import com.example.birbank_app.presentation.utils.parseHexColor
import com.example.birbank_app.presentation.utils.shimmer

private val TitleBarHeight = 56.dp

@Composable
fun BenefitsTopBar(scrolled: Boolean, modifier: Modifier = Modifier) {
    val colors = BirTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(if (scrolled) colors.screenBackground else Color.Transparent)
            .statusBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(TitleBarHeight),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.benefits_title),
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary
            )
        }
        if (scrolled) {
            HorizontalDivider(color = colors.outline.copy(alpha = 0.3f))
        }
    }
}

@Composable
fun BenefitsTopSpacer() {
    Spacer(modifier = Modifier.statusBarsPadding().height(TitleBarHeight))
}

@Composable
fun BenefitsBanner(banner: BenefitBanner, onClick: () -> Unit) {
    val colors = BirTheme.colors
    val start = parseHexColor(banner.colorStartHex) ?: colors.chip

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(start, colors.screenBackground)))
            .statusBarsPadding()
            .padding(top = TitleBarHeight, bottom = 24.dp, start = 24.dp, end = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (banner.imageUrl.isNotBlank()) {
            AsyncImage(
                model = banner.imageUrl,
                contentDescription = banner.title,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
        } else {
            Spacer(modifier = Modifier.height(32.dp))
        }
        Text(
            text = banner.title,
            fontSize = 24.sp,
            lineHeight = 30.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            textAlign = TextAlign.Center
        )
        if (banner.buttonText.isNotBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onClick,
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.surface,
                    contentColor = colors.brand
                )
            ) {
                Text(text = banner.buttonText, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun BenefitsSkeleton() {
    Column(modifier = Modifier.fillMaxWidth()) {
        BenefitsTopSpacer()
        Box(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(20.dp))
                .shimmer()
        )
        Spacer(modifier = Modifier.height(24.dp))
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            repeat(3) {
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .shimmer()
                )
            }
        }
    }
}