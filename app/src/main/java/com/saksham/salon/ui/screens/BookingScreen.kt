package com.saksham.salon.ui.screens

import android.Manifest
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.saksham.salon.R
import com.saksham.salon.core.util.BookingValidation
import com.saksham.salon.data.model.SalonBusiness
import com.saksham.salon.data.model.SalonCatalog
import com.saksham.salon.data.model.SubmittedAppointment
import com.saksham.salon.data.model.SyncStatus
import com.saksham.salon.ui.components.EditorialOutlinedButton
import com.saksham.salon.ui.components.EditorialPrimaryButton
import com.saksham.salon.ui.components.SectionHeader
import com.saksham.salon.ui.components.SyncBadge
import com.saksham.salon.ui.theme.Champagne
import com.saksham.salon.ui.theme.Clay
import com.saksham.salon.ui.theme.ErrorCrimson
import com.saksham.salon.ui.theme.ErrorCrimsonLight
import com.saksham.salon.ui.theme.Ink
import com.saksham.salon.ui.theme.Linen
import com.saksham.salon.ui.theme.Moss
import com.saksham.salon.ui.theme.MossLight
import com.saksham.salon.ui.theme.OutlineWarm
import com.saksham.salon.ui.theme.Pearl
import com.saksham.salon.ui.viewmodel.BookingViewModel
import com.saksham.salon.ui.viewmodel.FormStatus
import java.util.Calendar
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BookingScreen(
    viewModel: BookingViewModel,
    preselectedService: String?,
    notificationsEnabled: Boolean,
    onToggleNotifications: (Boolean) -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val retryingIds by viewModel.retryingIds.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var serviceExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(preselectedService) {
        viewModel.applyPreselectedService(preselectedService)
    }

    LaunchedEffect(Unit) {
        viewModel.refreshSlots()
    }

    // Zero-permission Android Photo Picker for optional consultation inspiration photo
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    it,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            viewModel.updateInspirationPhoto(it.toString())
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onToggleNotifications(granted)
    }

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
                    eyebrow = "Booking",
                    title = "Reserve your Luxe Salon visit",
                    copy = "Submit your preferred service, date, and time. We will confirm availability and recommend the right artist for your goals."
                )
                Spacer(modifier = Modifier.height(16.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    InfoLine(Icons.Outlined.Schedule, "Same-day requests are subject to artist availability.")
                    InfoLine(Icons.Outlined.Phone, SalonBusiness.PHONE_DISPLAY)
                    InfoLine(Icons.Outlined.LocationOn, SalonBusiness.ADDRESS)
                }
            }
        }

        // Booking Form Panel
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
                            .testTag("booking_name_input")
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
                            .testTag("booking_email_input")
                    )

                    OutlinedTextField(
                        value = formState.phone,
                        onValueChange = viewModel::updatePhone,
                        label = { Text("Phone number") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        isError = formState.fieldErrors.containsKey("phone"),
                        supportingText = formState.fieldErrors["phone"]?.let { err -> { Text(err) } },
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_phone_input")
                    )

                    // Service Dropdown
                    ExposedDropdownMenuBox(
                        expanded = serviceExpanded,
                        onExpandedChange = { serviceExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = formState.service,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Service") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = serviceExpanded) },
                            colors = fieldColors,
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                                .testTag("booking_service_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = serviceExpanded,
                            onDismissRequest = { serviceExpanded = false }
                        ) {
                            SalonCatalog.services.forEach { service ->
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(service.title, style = MaterialTheme.typography.bodyMedium)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                service.price,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Clay
                                            )
                                        }
                                    },
                                    onClick = {
                                        viewModel.updateService(service.title)
                                        serviceExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Preferred Date Picker trigger
                    Column {
                        Text(
                            text = "PREFERRED DATE",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                            color = Ink.copy(alpha = 0.65f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.small)
                                .border(1.dp, OutlineWarm, MaterialTheme.shapes.small)
                                .background(Pearl)
                                .clickable { showDatePicker = true }
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("booking_date_button"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = BookingValidation.formatDisplayDate(formState.preferredDate),
                                style = MaterialTheme.typography.bodyLarge,
                                color = Ink
                            )
                            Icon(
                                imageVector = Icons.Outlined.CalendarMonth,
                                contentDescription = "Pick preferred date",
                                tint = Clay
                            )
                        }
                        formState.fieldErrors["preferredDate"]?.let { err ->
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(err, style = MaterialTheme.typography.bodySmall, color = ErrorCrimson)
                        }
                    }

                    // Preferred Time Slot Selector (filters past times if today)
                    Column {
                        Text(
                            text = "PREFERRED TIME",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                            color = Ink.copy(alpha = 0.65f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        if (formState.availableSlots.isEmpty()) {
                            Surface(
                                color = Linen,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Outlined.Schedule, null, tint = Clay, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "No time slots left today. Please choose tomorrow or a future date.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Ink.copy(alpha = 0.72f)
                                    )
                                }
                            }
                        } else {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                formState.availableSlots.forEach { slot ->
                                    val selected = formState.preferredTime24h == slot.value24h
                                    FilterChip(
                                        selected = selected,
                                        onClick = { viewModel.updateTimeSlot(slot) },
                                        label = {
                                            Text(
                                                text = slot.label12h,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                                )
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Ink,
                                            selectedLabelColor = Champagne,
                                            containerColor = Linen,
                                            labelColor = Ink
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = selected,
                                            borderColor = OutlineWarm,
                                            selectedBorderColor = Ink
                                        )
                                    )
                                }
                            }
                        }
                        formState.fieldErrors["preferredTime"]?.let { err ->
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(err, style = MaterialTheme.typography.bodySmall, color = ErrorCrimson)
                        }
                    }

                    // Notes
                    OutlinedTextField(
                        value = formState.notes,
                        onValueChange = viewModel::updateNotes,
                        label = { Text("Goals, timing, or special requests (optional)") },
                        minLines = 3,
                        maxLines = 6,
                        isError = formState.fieldErrors.containsKey("notes"),
                        supportingText = {
                            val err = formState.fieldErrors["notes"]
                            Text(err ?: "${formState.notes.length}/1200")
                        },
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_notes_input")
                    )

                    // Optional local Inspiration Photo (Android Photo Picker)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (formState.inspirationPhotoUri != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.small)
                                    .background(Linen)
                                    .border(1.dp, OutlineWarm, MaterialTheme.shapes.small)
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AsyncImage(
                                    model = Uri.parse(formState.inspirationPhotoUri),
                                    contentDescription = stringResource(R.string.cd_inspiration_photo),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(MaterialTheme.shapes.extraSmall)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Inspiration photo attached",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Ink
                                    )
                                    Text(
                                        text = stringResource(R.string.local_photo_note),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Ink.copy(alpha = 0.62f)
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.updateInspirationPhoto(null) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.action_remove_photo),
                                        tint = Ink
                                    )
                                }
                            }
                        } else {
                            EditorialOutlinedButton(
                                text = "Attach Inspiration Photo",
                                leadingIcon = Icons.Outlined.AddPhotoAlternate,
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "booking_attach_photo_button"
                            )
                            Text(
                                text = stringResource(R.string.local_photo_note),
                                style = MaterialTheme.typography.bodySmall,
                                color = Ink.copy(alpha = 0.54f)
                            )
                        }
                    }

                    // Local notification preference toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.Notifications, null, tint = Clay, modifier = Modifier.size(20.dp))
                            Column {
                                Text(
                                    text = "Booking notifications",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = Ink
                                )
                                Text(
                                    text = "Alert me on this device when requests are sent",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Ink.copy(alpha = 0.6f)
                                )
                            }
                        }
                        Switch(
                            checked = notificationsEnabled,
                            onCheckedChange = { enable ->
                                if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onToggleNotifications(enable)
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Pearl,
                                checkedTrackColor = Moss
                            )
                        )
                    }

                    // Submit Button
                    EditorialPrimaryButton(
                        text = if (formState.status is FormStatus.Loading) "Submitting..." else "Request Appointment",
                        leadingIcon = Icons.Rounded.CalendarToday,
                        loading = formState.status is FormStatus.Loading,
                        onClick = viewModel::submit,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "booking_submit_button"
                    )

                    StatusFeedbackCard(formState.status)
                }
            }
        }

        // Local Room-backed Request History & Offline Queue
        item {
            Spacer(modifier = Modifier.height(28.dp))
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                SectionHeader(
                    eyebrow = "Your Requests",
                    title = "Booking history on this device",
                    copy = if (history.isEmpty()) {
                        "Submitted appointment requests appear here with their server confirmation ID or offline retry button."
                    } else {
                        null
                    }
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        items(history, key = { it.localId }) { appointment ->
            AppointmentHistoryCard(
                item = appointment,
                isRetrying = appointment.localId in retryingIds,
                onRetry = { viewModel.retryAppointment(appointment.localId) },
                onDelete = { viewModel.deleteLocalRecord(appointment.localId) },
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
            )
        }

        item { Spacer(modifier = Modifier.height(28.dp)) }
    }

    if (showDatePicker) {
        val todayUtcStart = remember {
            val local = Calendar.getInstance()
            val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                clear()
                set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
            }
            utc.timeInMillis
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = todayUtcStart,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis >= todayUtcStart
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            viewModel.updateDate(BookingValidation.epochDayMillisToIso(millis))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("CONFIRM", color = Ink)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("CANCEL", color = Ink.copy(alpha = 0.65f))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun InfoLine(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = Clay, modifier = Modifier.size(18.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = Ink.copy(alpha = 0.74f))
    }
}

@Composable
fun StatusFeedbackCard(status: FormStatus) {
    when (status) {
        is FormStatus.Idle -> Unit
        is FormStatus.Loading -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Linen, MaterialTheme.shapes.small)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Clay)
                Text(status.message, style = MaterialTheme.typography.bodySmall, color = Ink)
            }
        }
        is FormStatus.Success -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MossLight, MaterialTheme.shapes.small)
                    .padding(14.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.CheckCircle, null, tint = Moss, modifier = Modifier.size(20.dp))
                Column {
                    Text(status.message, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = Moss)
                    status.referenceId?.let { id ->
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("Ref ID: $id", style = MaterialTheme.typography.bodySmall, color = Moss.copy(alpha = 0.85f))
                    }
                }
            }
        }
        is FormStatus.Queued -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Champagne.copy(alpha = 0.22f), MaterialTheme.shapes.small)
                    .padding(14.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Outlined.Schedule, null, tint = Clay, modifier = Modifier.size(20.dp))
                Text(status.message, style = MaterialTheme.typography.bodyMedium, color = Ink)
            }
        }
        is FormStatus.Error -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ErrorCrimsonLight, MaterialTheme.shapes.small)
                    .padding(14.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.ErrorOutline, null, tint = ErrorCrimson, modifier = Modifier.size(20.dp))
                Text(status.message, style = MaterialTheme.typography.bodyMedium, color = ErrorCrimson)
            }
        }
    }
}

@Composable
private fun AppointmentHistoryCard(
    item: SubmittedAppointment,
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
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.service,
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                    color = Ink,
                    modifier = Modifier.weight(1f)
                )
                SyncBadge(status = item.syncStatus)
            }
            Text(
                text = "${BookingValidation.formatDisplayDate(item.preferredDate)} • ${item.preferredTime}",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = Clay
            )
            item.serverId?.let { id ->
                Text(
                    text = "Confirmation ID: $id",
                    style = MaterialTheme.typography.bodySmall,
                    color = Ink.copy(alpha = 0.62f)
                )
            }
            if (item.notes.isNotBlank()) {
                Text(
                    text = item.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = Ink.copy(alpha = 0.7f),
                    maxLines = 2
                )
            }
            if (item.inspirationPhotoUri != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AsyncImage(
                        model = Uri.parse(item.inspirationPhotoUri),
                        contentDescription = stringResource(R.string.cd_inspiration_photo),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                    Text(
                        text = "Local inspiration photo attached",
                        style = MaterialTheme.typography.bodySmall,
                        color = Ink.copy(alpha = 0.6f)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (item.syncStatus != SyncStatus.SYNCED) {
                    TextButton(
                        onClick = onRetry,
                        enabled = !isRetrying
                    ) {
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
                        contentDescription = "Remove saved record",
                        tint = Ink.copy(alpha = 0.54f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
