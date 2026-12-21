package com.saksham.salon.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.saksham.salon.R
import com.saksham.salon.data.model.GalleryItem
import com.saksham.salon.data.model.SalonCatalog
import com.saksham.salon.ui.components.LuxeImage
import com.saksham.salon.ui.components.SectionHeader
import com.saksham.salon.ui.theme.Champagne
import com.saksham.salon.ui.theme.Ink
import com.saksham.salon.ui.theme.Linen
import com.saksham.salon.ui.theme.Pearl

@Composable
fun GalleryScreen(
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val items = SalonCatalog.gallery
    var selectedIndex by remember { mutableStateOf<Int?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Linen),
        contentPadding = contentPadding
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp)) {
                SectionHeader(
                    eyebrow = "Gallery",
                    title = "Details from the atelier",
                    copy = "A glimpse at the textures, tones, and quiet visual language of Luxe Salon. Tap any photograph to inspect."
                )
            }
        }

        item {
            val leftColumn = items.filterIndexed { i, _ -> i % 2 == 0 }
            val rightColumn = items.filterIndexed { i, _ -> i % 2 == 1 }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    leftColumn.forEach { galleryItem ->
                        GalleryTile(
                            item = galleryItem,
                            onClick = { selectedIndex = items.indexOf(galleryItem) }
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rightColumn.forEach { galleryItem ->
                        GalleryTile(
                            item = galleryItem,
                            onClick = { selectedIndex = items.indexOf(galleryItem) }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(28.dp))
        }
    }

    selectedIndex?.let { startIndex ->
        GalleryLightboxDialog(
            items = items,
            initialIndex = startIndex,
            onDismiss = { selectedIndex = null }
        )
    }
}

@Composable
private fun GalleryTile(
    item: GalleryItem,
    onClick: () -> Unit
) {
    val ratio = if (item.isTall) 0.72f else 0.92f
    Surface(
        shape = MaterialTheme.shapes.small,
        color = Ink,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(ratio)
            .clickable(onClick = onClick)
            .testTag("gallery_tile_${item.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            LuxeImage(
                imageUrl = item.imageUrl,
                fallbackRes = item.fallbackRes,
                contentDescription = item.title,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Ink.copy(alpha = 0.84f))
                        )
                    )
                    .padding(12.dp)
            ) {
                Column {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                        color = Pearl
                    )
                    Text(
                        text = item.caption,
                        style = MaterialTheme.typography.bodySmall,
                        color = Pearl.copy(alpha = 0.78f),
                        maxLines = 2
                    )
                }
            }
        }
    }
}

@Composable
private fun GalleryLightboxDialog(
    items: List<GalleryItem>,
    initialIndex: Int,
    onDismiss: () -> Unit
) {
    var index by remember { mutableIntStateOf(initialIndex) }
    val current = items[index]

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Ink.copy(alpha = 0.96f))
        ) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .testTag("gallery_close_lightbox")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.cd_close_lightbox),
                    tint = Pearl,
                    modifier = Modifier.size(28.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 72.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LuxeImage(
                    imageUrl = current.imageUrl,
                    fallbackRes = current.fallbackRes,
                    contentDescription = current.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "${index + 1} / ${items.size}",
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.4.sp),
                    color = Champagne
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = current.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Pearl
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = current.caption,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Pearl.copy(alpha = 0.78f)
                )
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { index = (index - 1 + items.size) % items.size },
                        modifier = Modifier.testTag("gallery_prev_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Previous photograph",
                            tint = Pearl
                        )
                    }
                    IconButton(
                        onClick = { index = (index + 1) % items.size },
                        modifier = Modifier.testTag("gallery_next_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Next photograph",
                            tint = Pearl
                        )
                    }
                }
            }
        }
    }
}
