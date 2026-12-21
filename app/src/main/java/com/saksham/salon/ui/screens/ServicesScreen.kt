package com.saksham.salon.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.saksham.salon.data.model.SalonCatalog
import com.saksham.salon.ui.components.EditorialPrimaryButton
import com.saksham.salon.ui.components.SectionHeader
import com.saksham.salon.ui.components.ServiceCard
import com.saksham.salon.ui.theme.Champagne
import com.saksham.salon.ui.theme.Ink
import com.saksham.salon.ui.theme.Linen
import com.saksham.salon.ui.theme.Pearl

@Composable
fun ServicesScreen(
    onBookService: (String) -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val categories = remember {
        listOf("All") + SalonCatalog.services.map { it.category }.distinct()
    }
    var selectedCategory by remember { mutableStateOf("All") }

    val filteredServices = remember(selectedCategory) {
        if (selectedCategory == "All") SalonCatalog.services
        else SalonCatalog.services.filter { it.category == selectedCategory }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Linen),
        contentPadding = contentPadding
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp)) {
                SectionHeader(
                    eyebrow = "Service Menu",
                    title = "A full suite of beauty rituals",
                    copy = "Each service begins with a consultation and ends with practical aftercare so the finish lives well beyond the chair."
                )
            }
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 18.dp)
            ) {
                items(categories) { category ->
                    val selected = category == selectedCategory
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = category },
                        label = {
                            Text(
                                text = category.uppercase(),
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Ink,
                            selectedLabelColor = Champagne,
                            containerColor = Pearl,
                            labelColor = Ink.copy(alpha = 0.78f)
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = Ink.copy(alpha = 0.16f),
                            selectedBorderColor = Ink
                        ),
                        modifier = Modifier.testTag("service_filter_${category.lowercase()}")
                    )
                }
            }
        }

        items(filteredServices, key = { it.id }) { service ->
            ServiceCard(
                service = service,
                onBookClick = { onBookService(service.title) },
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp)
                    .background(Ink)
                    .padding(horizontal = 20.dp, vertical = 34.dp)
            ) {
                SectionHeader(
                    eyebrow = "Reserve",
                    title = "Request your chair",
                    copy = "Tell us what you are planning. A guest concierge will confirm the best artist, timing, and preparation notes.",
                    darkSurface = true
                )
                Spacer(modifier = Modifier.height(20.dp))
                EditorialPrimaryButton(
                    text = "Book an Appointment",
                    onClick = { onBookService(filteredServices.firstOrNull()?.title ?: SalonCatalog.services.first().title) },
                    lightVariant = true,
                    trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "services_reserve_button"
                )
            }
        }
    }
}
