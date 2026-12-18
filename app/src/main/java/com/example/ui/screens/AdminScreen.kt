package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.AnnouncementEntity
import com.example.data.local.ManagedUserEntity
import com.example.data.local.PlanConfigEntity
import com.example.data.local.SystemLogEntity
import com.example.i18n.LocalStrings
import com.example.model.AppLanguage
import com.example.model.SubscriptionTier
import com.example.ui.components.FirebasePlaceholderNotice
import com.example.ui.components.StatMetricCard
import com.example.ui.components.TypePill
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminScreen(
    language: AppLanguage,
    darkTheme: Boolean,
    users: List<ManagedUserEntity>,
    plans: List<PlanConfigEntity>,
    announcements: List<AnnouncementEntity>,
    logs: List<SystemLogEntity>,
    totalContentCount: Int,
    totalTokens: Int,
    onAdjustCredits: (String, Int) -> Unit,
    onToggleSuspend: (String, Boolean) -> Unit,
    onChangeTier: (String, SubscriptionTier) -> Unit,
    onUpdatePlan: (PlanConfigEntity) -> Unit,
    onAddAnnouncement: (String) -> Unit,
    onDeleteAnnouncement: (Long) -> Unit,
    onClearLogs: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val s = LocalStrings.current
    val isFa = language == AppLanguage.FA
    var activeTab by remember { mutableIntStateOf(0) }
    var userSearch by remember { mutableStateOf("") }
    var newAnnouncementText by remember { mutableStateOf("") }

    val filteredUsers = remember(users, userSearch) {
        val q = userSearch.trim()
        if (q.isEmpty()) users else users.filter {
            it.displayName.contains(q, true) || it.handle.contains(q, true) || it.id.contains(q, true)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = s.adminTitle,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
        }

        item {
            FirebasePlaceholderNotice(
                darkTheme = darkTheme,
                title = s.adminPanelBtn,
                body = s.adminWarningBanner,
            )
        }

        // KPI Overview
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    StatMetricCard(s.adminTotalUsers, "${users.size}", Icons.Rounded.Group, ElectricViolet, Modifier.weight(1f))
                    StatMetricCard(s.adminTotalContent, "$totalContentCount", Icons.Rounded.DataUsage, RoyalBlue, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    StatMetricCard(s.adminTotalTokens, "$totalTokens", Icons.Rounded.Memory, CyanGlow, Modifier.weight(1f))
                    StatMetricCard(s.adminActiveLogs, "${logs.size}", Icons.Rounded.Campaign, WarningAmber, Modifier.weight(1f))
                }
            }
        }

        item {
            val tabs = listOf(s.adminTabUsers, s.adminTabPlans, s.adminTabAnnouncements, s.adminTabLogs)
            ScrollableTabRow(selectedTabIndex = activeTab, edgePadding = 0.dp) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = activeTab == idx,
                        onClick = { activeTab = idx },
                        text = { Text(label) },
                        modifier = Modifier.testTag("admin_tab_$idx"),
                    )
                }
            }
        }

        when (activeTab) {
            0 -> {
                item {
                    OutlinedTextField(
                        value = userSearch,
                        onValueChange = { userSearch = it },
                        placeholder = { Text(s.adminSearchUsers) },
                        leadingIcon = { Icon(Icons.Rounded.Search, null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                items(filteredUsers, key = { it.id }) { u ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(u.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${u.handle} • ${u.tierKey.uppercase()}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                TypePill(
                                    text = if (u.isSuspended) s.adminSuspendedBadge else s.adminActiveBadge,
                                    color = if (u.isSuspended) ErrorRose else SuccessGreen,
                                )
                            }
                            Text("${s.availableCredits}: ${u.creditBalance}", style = MaterialTheme.typography.labelLarge, color = ElectricViolet)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = { onAdjustCredits(u.id, 10) },
                                    modifier = Modifier.testTag("admin_add_credits"),
                                ) { Text(s.adminAddCredits) }
                                OutlinedButton(
                                    onClick = { onAdjustCredits(u.id, -5) },
                                ) { Text(s.adminDeductCredits) }
                                OutlinedButton(
                                    onClick = { onToggleSuspend(u.id, !u.isSuspended) },
                                ) { Text(if (u.isSuspended) s.adminActivate else s.adminSuspend) }
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                SubscriptionTier.entries.forEach { tier ->
                                    FilterChip(
                                        selected = u.tierKey == tier.key,
                                        onClick = { onChangeTier(u.id, tier) },
                                        label = { Text(tier.name) },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                items(plans, key = { it.tierKey }) { plan ->
                    var creditsText by remember(plan.tierKey, plan.monthlyCredits) {
                        mutableStateOf(plan.monthlyCredits.toString())
                    }
                    var priceText by remember(plan.tierKey, plan.priceUsd) {
                        mutableStateOf(plan.priceUsd)
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(plan.tierKey.uppercase(), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = creditsText,
                                    onValueChange = { if (it.all(Char::isDigit) && it.length <= 6) creditsText = it },
                                    label = { Text(s.creditsUnit) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                                OutlinedTextField(
                                    value = priceText,
                                    onValueChange = { priceText = it },
                                    label = { Text("USD") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Button(
                                onClick = {
                                    val c = creditsText.toIntOrNull() ?: plan.monthlyCredits
                                    onUpdatePlan(plan.copy(monthlyCredits = c, priceUsd = priceText.ifBlank { plan.priceUsd }))
                                },
                                modifier = Modifier.align(Alignment.End),
                            ) { Text(s.save) }
                        }
                    }
                }
            }

            2 -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(s.adminNewAnnouncement, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = newAnnouncementText,
                                onValueChange = { newAnnouncementText = it },
                                placeholder = { Text(s.adminAnnouncementHint) },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Button(
                                enabled = newAnnouncementText.isNotBlank(),
                                onClick = {
                                    onAddAnnouncement(newAnnouncementText)
                                    newAnnouncementText = ""
                                },
                                modifier = Modifier.align(Alignment.End),
                            ) { Text(s.adminPublish) }
                        }
                    }
                }
                items(announcements, key = { it.id }) { ann ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (isFa) ann.messageFa else ann.messageEn,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(onClick = { onDeleteAnnouncement(ann.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, s.delete, tint = ErrorRose, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }

            3 -> {
                if (logs.isNotEmpty()) {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = onClearLogs) { Text(s.delete) }
                        }
                    }
                }
                if (logs.isEmpty()) {
                    item {
                        Text(s.adminNoLogs, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    items(logs, key = { it.id }) { log ->
                        val levelColor = when (log.level) {
                            "ERROR" -> ErrorRose
                            "WARN" -> WarningAmber
                            else -> CyanGlow
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                TypePill(log.level, levelColor)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(log.source, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    Text(log.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(18.dp)) }
    }
}
