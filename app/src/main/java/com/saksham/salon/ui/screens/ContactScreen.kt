package com.saksham.salon.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.saksham.salon.BuildConfig
import com.saksham.salon.core.util.ExternalIntents
import com.saksham.salon.data.model.BackendHealthState
import com.saksham.salon.data.model.SalonBusiness
import com.saksham.salon.data.model.SubmittedMessage
import com.saksham.salon.data.model.SyncStatus
import com.saksham.salon.ui.components.EditorialOutlinedButton
import com.saksham.salon.ui.components.EditorialPrimaryButton
import com.saksham.salon.ui.components.SectionHeader
import com.saksham.salon.ui.components.ServerStatusChip
import com.saksham.salon.ui.components.SyncBadge
import com.saksham.salon.ui.theme.Champagne
import com.saksham.salon.ui.theme.Clay
import com.saksham.salon.ui.theme.Ink
import com.saksham.salon.ui.theme.Linen
import com.saksham.salon.ui.theme.OutlineWarm
import com.saksham.salon.ui.theme.Pearl
import com.saksham.salon.ui.theme.WhatsAppGreen
import com.saksham.salon.ui.viewmodel.ContactViewModel
import com.saksham.salon.ui.viewmodel.FormStatus

@Composable
fun ContactScreen(
    viewModel: ContactViewModel,
    healthState: BackendHealthState,
    onRefreshHealth: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val sentMessages by viewModel.sentMessages.collectAsStateWithLifecycle()
    val retryingIds by viewModel.retryingIds.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Champagne,
        unfocusedBorderColor = OutlineWarm,
        focusedContainerColor = Pearl,
        unfocusedContainerColor = Pearl.copy(alpha = 0.88f),
        focusedLabelColor = Clay,
        unfocusedLabelColor = Ink.copy(alpha = 0.62f),
        cursorColor = Ink,
        focusedTextColor = Ink,
        unfocusedTextColor = Ink
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Linen),
        contentPadding = contentPadding
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp)) {
                SectionHeader(
                    eyebrow = "Contact",
                    title = "Speak with the atelier",
                    copy = "For appointment changes, private events, press, or product guidance, send a note and the guest concierge will reply."
                )
                Spacer(modifier = Modifier.height(18.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ClickableContactRow(Icons.Outlined.LocationOn, SalonBusiness.ADDRESS) {
                        ExternalIntents.openMaps(context)
                    }
                    ClickableContactRow(Icons.Outlined.Phone, SalonBusiness.PHONE_DISPLAY) {
                        ExternalIntents.dialSalon(context)
                    }
                    ClickableContactRow(Icons.Outlined.Email, SalonBusiness.EMAIL) {
                        ExternalIntents.emailSalon(context)
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { ExternalIntents.openWhatsApp(context) },
                        shape = MaterialTheme.shapes.extraSmall,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WhatsAppGreen,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("contact_whatsapp_button")
                    ) {
                        Icon(Icons.Outlined.ChatBubbleOutline, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("WHATSAPP", style = MaterialTheme.typography.labelLarge)
                    }
                    EditorialOutlinedButton(
                        text = "Instagram",
                        leadingIcon = Icons.Outlined.Public,
                        onClick = { ExternalIntents.openInstagram(context) },
                        modifier = Modifier.weight(1f),
                        testTag = "contact_instagram_button"
                    )
                }
            }
        }

        // Contact Inquiry Form
        item {
            Surface(
                color = Pearl,
                border = BorderStroke(1.dp, Champagne.copy(alpha = 0.45f)),
                shape = MaterialTheme.shapes.small,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("Send a note", style = MaterialTheme.typography.headlineSmall, color = Ink)
                    OutlinedTextField(
                        value = formState.name,
                        onValueChange = viewModel::updateName,
                        label = { Text("Full name") },
                        singleLine = true,
                        isError = formState.fieldErrors.containsKey("name"),
                        supportingText = formState.fieldErrors["name"]?.let { err -> { Text(err) } },
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("contact_name_input")
                    )
                    OutlinedTextField(
                        value = formState.email,
                        onValueChange = viewModel::updateEmail,
                        label = { Text("Email address") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        isError = formState.fieldErrors.containsKey("email"),
                        supportingText = formState.fieldErrors["email"]?.let { err -> { Text(err) } },
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("contact_email_input")
                    )
                    OutlinedTextField(
                        value = formState.subject,
                        onValueChange = viewModel::updateSubject,
                        label = { Text("Subject") },
                        singleLine = true,
                        isError = formState.fieldErrors.containsKey("subject"),
                        supportingText = formState.fieldErrors["subject"]?.let { err -> { Text(err) } },
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("contact_subject_input")
                    )
                    OutlinedTextField(
                        value = formState.message,
                        onValueChange = viewModel::updateMessage,
                        label = { Text("How can we help?") },
                        minLines = 4,
                        maxLines = 7,
                        isError = formState.fieldErrors.containsKey("message"),
                        supportingText = formState.fieldErrors["message"]?.let { err -> { Text(err) } },
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("contact_message_input")
                    )
                    EditorialPrimaryButton(
                        text = if (formState.status is FormStatus.Loading) "Sending..." else "Send Message",
                        leadingIcon = Icons.AutoMirrored.Filled.Send,
                        loading = formState.status is FormStatus.Loading,
                        onClick = viewModel::submit,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "contact_submit_button"
                    )
                    StatusFeedbackCard(formState.status)
                }
            }
        }

        // Native Maps Card
        item {
            Spacer(modifier = Modifier.height(22.dp))
            Surface(
                color = Ink,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Text(
                        text = "FIND THE ATELIER",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.4.sp),
                        color = Champagne
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = SalonBusiness.ADDRESS,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Pearl
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${SalonBusiness.HOURS_WEEKDAY}  •  ${SalonBusiness.HOURS_SATURDAY}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Pearl.copy(alpha = 0.72f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    EditorialPrimaryButton(
                        text = "Open in Maps",
                        leadingIcon = Icons.Outlined.Map,
                        lightVariant = true,
                        onClick = { ExternalIntents.openMaps(context) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "contact_open_maps_button"
                    )
                }
            }
        }

        // App Info & Backend Health
        item {
            Spacer(modifier = Modifier.height(18.dp))
            Surface(
                color = Pearl,
                border = BorderStroke(1.dp, OutlineWarm),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Backend Status", style = MaterialTheme.typography.titleMedium, color = Ink)
                            Text(
                                "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                                style = MaterialTheme.typography.bodySmall,
                                color = Ink.copy(alpha = 0.6f)
                            )
                        }
                        ServerStatusChip(healthState = healthState, onRefresh = onRefreshHealth)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.extraSmall)
                            .clickable { ExternalIntents.openBrowser(context, BuildConfig.GITHUB_RELEASES_URL) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Outlined.SystemUpdate, null, tint = Clay, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Check GitHub Releases for updates",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = Ink
                        )
                    }
                }
            }
        }

        if (sentMessages.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(24.dp))
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    SectionHeader(eyebrow = "Sent Notes", title = "Recent inquiries")
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
            items(sentMessages, key = { it.localId }) { msg ->
                SentMessageCard(
                    item = msg,
                    isRetrying = msg.localId in retryingIds,
                    onRetry = { viewModel.retryMessage(msg.localId) },
                    onDelete = { viewModel.deleteMessage(msg.localId) },
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                )
            }
        }

        item { Spacer(modifier = Modifier.height(28.dp)) }
    }
}

@Composable
private fun ClickableContactRow(
    icon: ImageVector,
    text: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraSmall)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = Clay, modifier = Modifier.size(20.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge, color = Ink.copy(alpha = 0.84f))
    }
}

@Composable
private fun SentMessageCard(
    item: SubmittedMessage,
    isRetrying: Boolean,
    onRetry: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Pearl,
        border = BorderStroke(1.dp, OutlineWarm),
        shape = MaterialTheme.shapes.small,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.subject,
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                    modifier = Modifier.weight(1f)
                )
                SyncBadge(item.syncStatus)
            }
            Text(item.message, style = MaterialTheme.typography.bodySmall, color = Ink.copy(alpha = 0.72f), maxLines = 3)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (item.syncStatus != SyncStatus.SYNCED) {
                    TextButton(onClick = onRetry, enabled = !isRetrying) {
                        if (isRetrying) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = Ink)
                            Spacer(modifier = Modifier.width(6.dp))
                        } else {
                            Icon(Icons.Rounded.Refresh, null, tint = Ink, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text("RETRY", color = Ink, style = MaterialTheme.typography.labelMedium)
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Remove saved message",
                        tint = Ink.copy(alpha = 0.54f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
