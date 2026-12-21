package com.saksham.salon.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saksham.salon.R
import com.saksham.salon.data.model.BackendHealthState
import com.saksham.salon.data.model.SalonCatalog
import com.saksham.salon.ui.components.EditorialPrimaryButton
import com.saksham.salon.ui.components.LuxeImage
import com.saksham.salon.ui.components.SectionHeader
import com.saksham.salon.ui.components.ServerStatusChip
import com.saksham.salon.ui.theme.Champagne
import com.saksham.salon.ui.theme.Clay
import com.saksham.salon.ui.theme.Ink
import com.saksham.salon.ui.theme.Linen
import com.saksham.salon.ui.theme.OutlineWarm
import com.saksham.salon.ui.theme.Pearl

@Composable
fun AboutScreen(
    healthState: BackendHealthState,
    onRefreshHealth: () -> Unit,
    onBackClick: () -> Unit,
    onBookClick: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Linen),
        contentPadding = contentPadding
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("about_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = Ink
                    )
                }
                Text(
                    text = "ABOUT THE ATELIER",
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.2.sp),
                    color = Ink.copy(alpha = 0.7f)
                )
            }
        }

        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                SectionHeader(
                    eyebrow = "Our Philosophy",
                    title = "Luxury is precision with warmth",
                    copy = "Luxe Salon was created for guests who care about detail without wanting the experience to feel stiff. The room is calm, the consultation is honest, and the craft is exact."
                )
                Spacer(modifier = Modifier.height(20.dp))
                LuxeImage(
                    imageUrl = "https://images.unsplash.com/photo-1560869713-7d0a29430803?auto=format&fit=crop&w=1200&q=80",
                    fallbackRes = R.drawable.img_hero_atelier,
                    contentDescription = "Luxe Salon interior",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                )
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp)
                    .background(Pearl)
                    .padding(horizontal = 20.dp, vertical = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val values = listOf(
                    Triple(
                        Icons.Outlined.WorkspacePremium,
                        "Senior craft",
                        "Artists are selected for technical fluency, taste, and calm client communication."
                    ),
                    Triple(
                        Icons.Outlined.Eco,
                        "Considered products",
                        "We choose high-performance formulas with scalp, skin, and hair integrity in mind."
                    ),
                    Triple(
                        Icons.Outlined.Handshake,
                        "Hospitality first",
                        "Appointments are paced so you feel seen, not rushed through a schedule."
                    )
                )
                values.forEach { (icon, title, copy) ->
                    Surface(
                        color = Linen.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, OutlineWarm),
                        shape = MaterialTheme.shapes.extraSmall,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = Clay,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(title, style = MaterialTheme.typography.headlineSmall, color = Ink)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(copy, style = MaterialTheme.typography.bodyMedium, color = Ink.copy(alpha = 0.68f))
                        }
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 28.dp)
            ) {
                SectionHeader(eyebrow = "Team", title = "A small, deliberate atelier")
                Spacer(modifier = Modifier.height(18.dp))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SalonCatalog.stylists.forEach { stylist ->
                        Surface(
                            color = Pearl,
                            border = BorderStroke(1.dp, OutlineWarm),
                            shape = MaterialTheme.shapes.extraSmall,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    text = "ARTIST",
                                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.4.sp),
                                    color = Champagne
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = stylist.name,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Ink
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stylist.role,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Clay
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stylist.specialty,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Ink.copy(alpha = 0.64f)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(22.dp))
                Surface(
                    color = Pearl,
                    border = BorderStroke(1.dp, OutlineWarm),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Connected MERN Backend",
                                style = MaterialTheme.typography.titleMedium,
                                color = Ink
                            )
                            Text(
                                text = "Live booking & contact API status",
                                style = MaterialTheme.typography.bodySmall,
                                color = Ink.copy(alpha = 0.62f)
                            )
                        }
                        ServerStatusChip(
                            healthState = healthState,
                            onRefresh = onRefreshHealth
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                EditorialPrimaryButton(
                    text = "Book an Appointment",
                    onClick = onBookClick,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "about_book_button"
                )
            }
        }
    }
}
