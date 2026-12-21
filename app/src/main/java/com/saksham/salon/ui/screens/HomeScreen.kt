package com.saksham.salon.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saksham.salon.R
import com.saksham.salon.core.util.ExternalIntents
import com.saksham.salon.data.model.SalonBusiness
import com.saksham.salon.data.model.SalonCatalog
import com.saksham.salon.ui.components.AtelierFooterSection
import com.saksham.salon.ui.components.EditorialOutlinedButton
import com.saksham.salon.ui.components.EditorialPrimaryButton
import com.saksham.salon.ui.components.LuxeImage
import com.saksham.salon.ui.components.SectionHeader
import com.saksham.salon.ui.components.ServiceCard
import com.saksham.salon.ui.theme.Champagne
import com.saksham.salon.ui.theme.Clay
import com.saksham.salon.ui.theme.Ink
import com.saksham.salon.ui.theme.Linen
import com.saksham.salon.ui.theme.Moss
import com.saksham.salon.ui.theme.Pearl
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    onBookClick: (String?) -> Unit,
    onExploreServicesClick: () -> Unit,
    onMeetTeamClick: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val context = LocalContext.current
    val heroSlides = SalonCatalog.heroImages
    var currentSlide by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(3800L)
            currentSlide = (currentSlide + 1) % heroSlides.size
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Linen),
        contentPadding = contentPadding
    ) {
        // Editorial rotating Hero section
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(540.dp)
                    .background(Ink)
            ) {
                Crossfade(
                    targetState = currentSlide,
                    animationSpec = tween(durationMillis = 900),
                    label = "hero_crossfade"
                ) { index ->
                    val (fallback, url) = heroSlides[index]
                    LuxeImage(
                        imageUrl = url,
                        fallbackRes = fallback,
                        contentDescription = "Luxe Salon atelier atmosphere",
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Ink.copy(alpha = 0.35f),
                                    Ink.copy(alpha = 0.72f),
                                    Ink.copy(alpha = 0.94f)
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 32.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Champagne,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "PRIVATE BEAUTY ATELIER",
                            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.8.sp),
                            color = Champagne
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = SalonBusiness.NAME,
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 56.sp, lineHeight = 54.sp),
                        color = Pearl
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Precision hair, luminous skin, refined nails, and occasion styling in a calm, detail-led salon experience.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Pearl.copy(alpha = 0.84f)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        EditorialPrimaryButton(
                            text = "Book an Appointment",
                            onClick = { onBookClick(null) },
                            lightVariant = true,
                            trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "home_book_button"
                        )
                        EditorialOutlinedButton(
                            text = "Explore Services",
                            onClick = onExploreServicesClick,
                            onDarkBackground = true,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "home_explore_services_button"
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    // Slide indicator dots
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        heroSlides.indices.forEach { i ->
                            val isActive = i == currentSlide
                            Box(
                                modifier = Modifier
                                    .height(3.dp)
                                    .width(if (isActive) 28.dp else 10.dp)
                                    .background(
                                        if (isActive) Champagne else Pearl.copy(alpha = 0.35f),
                                        CircleShape
                                    )
                            )
                        }
                    }
                }
            }
        }

        // 01 / 02 / 03 Atelier Pillars
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SalonCatalog.pillars.forEach { pillar ->
                    Surface(
                        color = Pearl,
                        shape = MaterialTheme.shapes.extraSmall,
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(126.dp)
                                    .background(Champagne)
                            )
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text(
                                    text = pillar.indexLabel,
                                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.4.sp),
                                    color = Clay
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = pillar.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Ink
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = pillar.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Ink.copy(alpha = 0.68f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Featured Services Band
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Pearl)
                    .padding(horizontal = 20.dp, vertical = 32.dp)
            ) {
                SectionHeader(
                    eyebrow = "Services",
                    title = "Rituals designed for modern luxury",
                    copy = "A considered menu for hair, complexion, nails, scalp health, and milestone events."
                )
                Spacer(modifier = Modifier.height(22.dp))
                Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    SalonCatalog.services.take(3).forEach { service ->
                        ServiceCard(
                            service = service,
                            onBookClick = { onBookClick(service.title) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                EditorialOutlinedButton(
                    text = "View All 6 Services",
                    onClick = onExploreServicesClick,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "home_view_all_services_button"
                )
            }
        }

        // The Atelier Story + Asymmetric Image Collage
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 32.dp)
            ) {
                SectionHeader(
                    eyebrow = "The Atelier",
                    title = "Quiet confidence, exacting hands",
                    copy = "Luxe Salon pairs editorial technique with soft hospitality: warm towels, thoughtful pacing, product guidance, and a finish you can actually recreate."
                )
                Spacer(modifier = Modifier.height(18.dp))
                EditorialOutlinedButton(
                    text = "Meet the Team",
                    onClick = onMeetTeamClick,
                    testTag = "home_meet_team_button"
                )
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LuxeImage(
                        imageUrl = "https://images.unsplash.com/photo-1521590832167-7bcbfaa6381f?auto=format&fit=crop&w=900&q=80",
                        fallbackRes = R.drawable.img_service_ritual,
                        contentDescription = "Salon hair wash ritual",
                        modifier = Modifier
                            .weight(1f)
                            .height(210.dp)
                    )
                    LuxeImage(
                        imageUrl = "https://images.unsplash.com/photo-1522337360788-8b13dee7a37e?auto=format&fit=crop&w=900&q=80",
                        fallbackRes = R.drawable.img_service_bridal,
                        contentDescription = "Salon bridal styling",
                        modifier = Modifier
                            .weight(1f)
                            .padding(top = 28.dp)
                            .height(210.dp)
                    )
                }
            }
        }

        // Client Notes / Testimonials Band (Moss background)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Moss)
                    .padding(horizontal = 20.dp, vertical = 36.dp)
            ) {
                SectionHeader(
                    eyebrow = "Client Notes",
                    title = "Polished reviews, quietly glowing",
                    darkSurface = true,
                    centered = true
                )
                Spacer(modifier = Modifier.height(24.dp))
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SalonCatalog.testimonials.forEach { note ->
                        Surface(
                            color = Color.White.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, Pearl.copy(alpha = 0.16f)),
                            shape = MaterialTheme.shapes.extraSmall,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    repeat(note.rating) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = Champagne,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "\u201C${note.quote}\u201D",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Pearl.copy(alpha = 0.88f)
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = note.author.uppercase(),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        letterSpacing = 2.0.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Champagne
                                )
                            }
                        }
                    }
                }
            }
        }

        // Editorial Footer
        item {
            AtelierFooterSection(
                onCall = { ExternalIntents.dialSalon(context) },
                onEmail = { ExternalIntents.emailSalon(context) },
                onMaps = { ExternalIntents.openMaps(context) },
                onInstagram = { ExternalIntents.openInstagram(context) }
            )
        }
    }
}
