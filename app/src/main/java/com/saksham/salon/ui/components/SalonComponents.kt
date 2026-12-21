package com.saksham.salon.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.saksham.salon.R
import com.saksham.salon.data.model.BackendHealthState
import com.saksham.salon.data.model.SalonBusiness
import com.saksham.salon.data.model.ServiceItem
import com.saksham.salon.data.model.SyncStatus
import com.saksham.salon.ui.theme.Champagne
import com.saksham.salon.ui.theme.Clay
import com.saksham.salon.ui.theme.ErrorCrimson
import com.saksham.salon.ui.theme.ErrorCrimsonLight
import com.saksham.salon.ui.theme.Ink
import com.saksham.salon.ui.theme.Moss
import com.saksham.salon.ui.theme.MossLight
import com.saksham.salon.ui.theme.OutlineWarm
import com.saksham.salon.ui.theme.Pearl
import com.saksham.salon.ui.theme.WhatsAppGreen

@Composable
fun SalonTopBrandMark(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_salon_logo),
            contentDescription = stringResource(R.string.cd_salon_logo),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(40.dp)
                .clip(MaterialTheme.shapes.extraSmall)
        )
        Column {
            Text(
                text = SalonBusiness.NAME,
                style = MaterialTheme.typography.titleLarge.copy(lineHeight = 20.sp),
                color = Ink,
                maxLines = 1
            )
            Text(
                text = SalonBusiness.TAGLINE.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = Ink.copy(alpha = 0.56f),
                maxLines = 1
            )
        }
    }
}

@Composable
fun SectionHeader(
    eyebrow: String,
    title: String,
    copy: String? = null,
    modifier: Modifier = Modifier,
    darkSurface: Boolean = false,
    centered: Boolean = false
) {
    val alignment = if (centered) Alignment.CenterHorizontally else Alignment.Start
    val textAlign = if (centered) TextAlign.Center else TextAlign.Start
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Text(
            text = eyebrow.uppercase(),
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.6.sp),
            color = if (darkSurface) Champagne else Clay,
            textAlign = textAlign
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            color = if (darkSurface) Pearl else Ink,
            textAlign = textAlign
        )
        if (!copy.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = copy,
                style = MaterialTheme.typography.bodyLarge,
                color = if (darkSurface) Pearl.copy(alpha = 0.78f) else Ink.copy(alpha = 0.68f),
                textAlign = textAlign
            )
        }
    }
}

@Composable
fun LuxeImage(
    imageUrl: String,
    @DrawableRes fallbackRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    AsyncImage(
        model = ImageRequest.Builder(context)
            .data(imageUrl)
            .crossfade(true)
            .build(),
        placeholder = painterResource(id = fallbackRes),
        error = painterResource(id = fallbackRes),
        fallback = painterResource(id = fallbackRes),
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = modifier
    )
}

@Composable
fun ServiceCard(
    service: ServiceItem,
    onBookClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onBookClick)
            .testTag("service_card_${service.id}"),
        color = Pearl,
        shape = MaterialTheme.shapes.small,
        tonalElevation = 1.dp,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, OutlineWarm)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
            ) {
                LuxeImage(
                    imageUrl = service.imageUrl,
                    fallbackRes = service.fallbackRes,
                    contentDescription = service.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .background(Ink.copy(alpha = 0.82f), MaterialTheme.shapes.extraSmall)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = service.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Champagne
                    )
                }
            }
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = service.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Ink,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = service.price,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Clay
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = service.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Ink.copy(alpha = 0.68f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = Ink.copy(alpha = 0.56f),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = service.duration.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = Ink.copy(alpha = 0.6f)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.extraSmall)
                            .clickable(onClick = onBookClick)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "RESERVE",
                            style = MaterialTheme.typography.labelMedium,
                            color = Ink
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Reserve ${service.title}",
                            tint = Clay,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OfflineBanner(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Ink)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.CloudOff,
                contentDescription = null,
                tint = Champagne,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(R.string.offline_banner),
                style = MaterialTheme.typography.bodySmall,
                color = Pearl
            )
        }
    }
}

@Composable
fun ServerStatusChip(
    healthState: BackendHealthState,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (label, dotColor, bgColor) = when (healthState) {
        is BackendHealthState.Online -> Triple("API LIVE", Moss, MossLight)
        is BackendHealthState.Checking -> Triple("CHECKING API", Clay, Color(0xFFF3E8DE))
        is BackendHealthState.Offline -> Triple("API OFFLINE", ErrorCrimson, ErrorCrimsonLight)
        is BackendHealthState.Unknown -> Triple("API STATUS", Ink.copy(alpha = 0.6f), Color(0xFFEEE7DE))
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .border(1.dp, dotColor.copy(alpha = 0.25f), RoundedCornerShape(50))
            .clickable(onClick = onRefresh)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (healthState is BackendHealthState.Checking) {
            CircularProgressIndicator(
                modifier = Modifier.size(12.dp),
                strokeWidth = 1.8.dp,
                color = dotColor
            )
        } else {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(dotColor, CircleShape)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
            color = dotColor
        )
        Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = "Refresh API status",
            tint = dotColor,
            modifier = Modifier.size(13.dp)
        )
    }
}

@Composable
fun SyncBadge(status: SyncStatus, modifier: Modifier = Modifier) {
    val (label, icon, tint, bg) = when (status) {
        SyncStatus.SYNCED -> Quad("SENT", Icons.Rounded.CloudDone, Moss, MossLight)
        SyncStatus.QUEUED -> Quad("QUEUED", Icons.Rounded.Schedule, Clay, Color(0xFFF4EAE2))
        SyncStatus.FAILED -> Quad("RETRY NEEDED", Icons.Rounded.ErrorOutline, ErrorCrimson, ErrorCrimsonLight)
    }
    Row(
        modifier = modifier
            .background(bg, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(13.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
            color = tint
        )
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
fun WhatsAppFloatingButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = WhatsAppGreen,
        shadowElevation = 8.dp,
        border = BorderStroke(3.dp, Pearl),
        modifier = modifier
            .size(56.dp)
            .testTag("whatsapp_fab")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Outlined.ChatBubbleOutline,
                contentDescription = stringResource(R.string.cd_whatsapp_fab),
                tint = Color.White,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
fun EditorialPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    lightVariant: Boolean = false,
    testTag: String? = null
) {
    val container = if (lightVariant) Pearl else Ink
    val content = if (lightVariant) Ink else Pearl
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        shape = MaterialTheme.shapes.extraSmall,
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = container.copy(alpha = 0.45f),
            disabledContentColor = content.copy(alpha = 0.7f)
        ),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
        modifier = modifier
            .height(52.dp)
            .let { if (testTag != null) it.testTag(testTag) else it }
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = content
            )
            Spacer(modifier = Modifier.width(10.dp))
        } else if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelLarge
        )
        if (trailingIcon != null && !loading) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun EditorialOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onDarkBackground: Boolean = false,
    leadingIcon: ImageVector? = null,
    testTag: String? = null
) {
    val borderColor = if (onDarkBackground) Pearl.copy(alpha = 0.45f) else Ink.copy(alpha = 0.28f)
    val textColor = if (onDarkBackground) Pearl else Ink
    OutlinedButton(
        onClick = onClick,
        shape = MaterialTheme.shapes.extraSmall,
        border = BorderStroke(1.dp, borderColor),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        modifier = modifier
            .height(52.dp)
            .let { if (testTag != null) it.testTag(testTag) else it }
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = textColor
        )
    }
}

@Composable
fun AtelierFooterSection(
    onCall: () -> Unit,
    onEmail: () -> Unit,
    onMaps: () -> Unit,
    onInstagram: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Ink)
            .padding(horizontal = 20.dp, vertical = 36.dp)
    ) {
        Text(
            text = SalonBusiness.NAME,
            style = MaterialTheme.typography.displayMedium,
            color = Pearl
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "A refined beauty atelier for hair, skin, nails, and event styling. Thoughtful service, polished technique, and a room that lets you exhale.",
            style = MaterialTheme.typography.bodyMedium,
            color = Pearl.copy(alpha = 0.72f)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "VISIT",
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.4.sp),
            color = Champagne
        )
        Spacer(modifier = Modifier.height(12.dp))
        FooterContactRow(Icons.Outlined.LocationOn, SalonBusiness.ADDRESS, onMaps)
        FooterContactRow(Icons.Outlined.Phone, SalonBusiness.PHONE_DISPLAY, onCall)
        FooterContactRow(Icons.Outlined.Email, SalonBusiness.EMAIL, onEmail)
        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = "HOURS",
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.4.sp),
            color = Champagne
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(SalonBusiness.HOURS_WEEKDAY, style = MaterialTheme.typography.bodySmall, color = Pearl.copy(alpha = 0.76f))
        Spacer(modifier = Modifier.height(4.dp))
        Text(SalonBusiness.HOURS_SATURDAY, style = MaterialTheme.typography.bodySmall, color = Pearl.copy(alpha = 0.76f))
        Spacer(modifier = Modifier.height(4.dp))
        Text(SalonBusiness.HOURS_SUNDAY, style = MaterialTheme.typography.bodySmall, color = Pearl.copy(alpha = 0.76f))
        Spacer(modifier = Modifier.height(20.dp))
        Row(
            modifier = Modifier
                .clip(MaterialTheme.shapes.extraSmall)
                .clickable(onClick = onInstagram)
                .padding(vertical = 8.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = Champagne,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Follow the atelier on Instagram",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = Champagne
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Pearl.copy(alpha = 0.12f))
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "© 2026 Luxe Salon. All rights reserved.",
            style = MaterialTheme.typography.bodySmall,
            color = Pearl.copy(alpha = 0.55f)
        )
    }
}

@Composable
private fun FooterContactRow(
    icon: ImageVector,
    text: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraSmall)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Champagne,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = Pearl.copy(alpha = 0.84f)
        )
    }
}
