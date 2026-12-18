package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CalendarEventEntity
import com.example.i18n.LocalStrings
import com.example.model.AppLanguage
import com.example.model.CalendarStatus
import com.example.model.PlatformTarget
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.TypePill
import com.example.ui.components.platformLabel
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalendarScreen(
    language: AppLanguage,
    events: List<CalendarEventEntity>,
    onAddEvent: (String, String, String, PlatformTarget, CalendarStatus) -> Unit,
    onUpdateEvent: (CalendarEventEntity) -> Unit,
    onDeleteEvent: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalStrings.current
    val isFa = language == AppLanguage.FA
    var isMonthly by remember { mutableStateOf(false) }
    var showEditor by remember { mutableStateOf(false) }
    var editingEvent by remember { mutableStateOf<CalendarEventEntity?>(null) }
    var deleteCandidate by remember { mutableStateOf<CalendarEventEntity?>(null) }

    val displayedEvents = remember(events, isMonthly) {
        if (isMonthly) events else events.take(14)
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    text = s.calendarTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = !isMonthly,
                        onClick = { isMonthly = false },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier.testTag("calendar_weekly_tab"),
                    ) { Text(s.weeklyView) }
                    SegmentedButton(
                        selected = isMonthly,
                        onClick = { isMonthly = true },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.testTag("calendar_monthly_tab"),
                    ) { Text(s.monthlyView) }
                }
            }

            if (displayedEvents.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(44.dp),
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = s.emptyCalendarTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = s.emptyCalendarDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                items(displayedEvents, key = { it.id }) { event ->
                    val statusColor = when (event.statusKey) {
                        CalendarStatus.PUBLISHED.key -> SuccessGreen
                        CalendarStatus.SCHEDULED.key -> SkyBlue
                        else -> WarningAmber
                    }
                    val statusLabel = when (event.statusKey) {
                        CalendarStatus.PUBLISHED.key -> s.statusPublished
                        CalendarStatus.SCHEDULED.key -> s.statusScheduled
                        else -> s.statusPlanned
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("calendar_event_card_${event.id}"),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    TypePill(text = statusLabel, color = statusColor)
                                    TypePill(text = platformLabel(event.platformKey, isFa), color = ElectricViolet)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = event.dateText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = event.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (event.notes.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = event.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                TextButton(
                                    onClick = {
                                        val nextStatus = if (event.statusKey == CalendarStatus.PUBLISHED.key) {
                                            CalendarStatus.PLANNED.key
                                        } else {
                                            CalendarStatus.PUBLISHED.key
                                        }
                                        onUpdateEvent(event.copy(statusKey = nextStatus))
                                    },
                                    modifier = Modifier.testTag("calendar_toggle_status_${event.id}"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        if (event.statusKey == CalendarStatus.PUBLISHED.key) s.markPlanned else s.markPublished
                                    )
                                }
                                Row {
                                    IconButton(
                                        onClick = {
                                            editingEvent = event
                                            showEditor = true
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = s.edit,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                    IconButton(onClick = { deleteCandidate = event }) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = s.delete,
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                editingEvent = null
                showEditor = true
            },
            containerColor = ElectricViolet,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("calendar_add_fab"),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = s.addEventTitle)
        }
    }

    if (showEditor) {
        CalendarEventDialog(
            initial = editingEvent,
            onDismiss = { showEditor = false },
            onSave = { title, notes, date, platform, status ->
                val current = editingEvent
                if (current == null) {
                    onAddEvent(title, notes, date, platform, status)
                } else {
                    onUpdateEvent(
                        current.copy(
                            title = title,
                            notes = notes,
                            dateText = date,
                            platformKey = platform.key,
                            statusKey = status.key,
                        )
                    )
                }
                showEditor = false
            },
        )
    }

    deleteCandidate?.let { event ->
        ConfirmDeleteDialog(
            onConfirm = {
                onDeleteEvent(event.id)
                deleteCandidate = null
            },
            onDismiss = { deleteCandidate = null },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CalendarEventDialog(
    initial: CalendarEventEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, PlatformTarget, CalendarStatus) -> Unit,
) {
    val s = LocalStrings.current
    val defaultDate = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }
    var dateText by remember { mutableStateOf(initial?.dateText ?: defaultDate) }
    var platform by remember {
        mutableStateOf(
            PlatformTarget.entries.firstOrNull { it.key == initial?.platformKey } ?: PlatformTarget.INSTAGRAM
        )
    }
    var status by remember {
        mutableStateOf(
            CalendarStatus.entries.firstOrNull { it.key == initial?.statusKey } ?: CalendarStatus.SCHEDULED
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) s.addEventTitle else s.editEventTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(s.eventTitleLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("calendar_title_input"),
                )
                OutlinedTextField(
                    value = dateText,
                    onValueChange = { dateText = it },
                    label = { Text(s.eventDateLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(s.eventNotesLabel) },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        PlatformTarget.INSTAGRAM to s.platformInstagram,
                        PlatformTarget.TIKTOK to s.platformTikTok,
                        PlatformTarget.BOTH to s.platformBoth,
                    ).forEach { (p, label) ->
                        FilterChip(
                            selected = platform == p,
                            onClick = { platform = p },
                            label = { Text(label) },
                        )
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        CalendarStatus.PLANNED to s.statusPlanned,
                        CalendarStatus.SCHEDULED to s.statusScheduled,
                        CalendarStatus.PUBLISHED to s.statusPublished,
                    ).forEach { (st, label) ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(label) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank() && dateText.isNotBlank(),
                onClick = { onSave(title, notes, dateText, platform, status) },
                modifier = Modifier.testTag("calendar_save_event_button"),
            ) { Text(s.save) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        },
    )
}
