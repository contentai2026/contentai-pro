package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CreditLedgerEntity
import com.example.data.local.ManagedUserEntity
import com.example.data.local.PlanConfigEntity
import com.example.i18n.LocalStrings
import com.example.model.AppLanguage
import com.example.model.SubscriptionTier
import com.example.model.ThemeMode
import com.example.ui.components.FirebasePlaceholderNotice
import com.example.ui.components.GradientButton
import com.example.ui.components.TypePill
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@Composable
fun AccountScreen(
    language: AppLanguage,
    themeMode: ThemeMode,
    user: ManagedUserEntity?,
    plans: List<PlanConfigEntity>,
    creditHistory: List<CreditLedgerEntity>,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetTheme: (ThemeMode) -> Unit,
    onSaveProfile: (String, String) -> Unit,
    onOpenAdmin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalStrings.current
    val darkTheme = themeMode == ThemeMode.DARK
    var displayName by remember { mutableStateOf(user?.displayName ?: "") }
    var handle by remember { mutableStateOf(user?.handle ?: "") }
    var showPaymentInfoFor by remember { mutableStateOf<PlanConfigEntity?>(null) }

    LaunchedEffect(user?.displayName, user?.handle) {
        if (user != null) {
            if (displayName.isBlank()) displayName = user.displayName
            if (handle.isBlank()) handle = user.handle
        }
    }

    val tierOrder = listOf(
        SubscriptionTier.FREE.key,
        SubscriptionTier.STARTER.key,
        SubscriptionTier.PRO.key,
        SubscriptionTier.BUSINESS.key,
    )
    val sortedPlans = remember(plans) {
        plans.sortedBy { tierOrder.indexOf(it.tierKey).takeIf { i -> i >= 0 } ?: 99 }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text(
                text = s.accountTitle,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        // Honest Firebase Auth status notice
        item {
            FirebasePlaceholderNotice(
                darkTheme = darkTheme,
                title = s.authNoticeTitle,
                body = s.authNoticeBody,
            )
        }

        // Local Profile Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Person, contentDescription = null, tint = ElectricViolet)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = s.profileSection,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it },
                        label = { Text(s.displayNameLabel) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input"),
                    )
                    OutlinedTextField(
                        value = handle,
                        onValueChange = { handle = it },
                        label = { Text(s.handleLabel) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_handle_input"),
                    )
                    GradientButton(
                        text = s.saveProfile,
                        enabled = displayName.isNotBlank(),
                        onClick = { onSaveProfile(displayName, handle) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_profile_button"),
                    )
                }
            }
        }

        // Preferences: Language & Theme
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = s.preferencesSection,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = s.languageLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = language == AppLanguage.FA,
                            onClick = { onSetLanguage(AppLanguage.FA) },
                            shape = SegmentedButtonDefaults.itemShape(0, 2),
                            modifier = Modifier.testTag("lang_fa_button"),
                        ) { Text("فارسی (RTL)") }
                        SegmentedButton(
                            selected = language == AppLanguage.EN,
                            onClick = { onSetLanguage(AppLanguage.EN) },
                            shape = SegmentedButtonDefaults.itemShape(1, 2),
                            modifier = Modifier.testTag("lang_en_button"),
                        ) { Text("English (LTR)") }
                    }

                    Text(
                        text = s.themeLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = themeMode == ThemeMode.DARK,
                            onClick = { onSetTheme(ThemeMode.DARK) },
                            shape = SegmentedButtonDefaults.itemShape(0, 2),
                            icon = { Icon(Icons.Rounded.DarkMode, null, Modifier.size(16.dp)) },
                        ) { Text(s.darkMode) }
                        SegmentedButton(
                            selected = themeMode == ThemeMode.LIGHT,
                            onClick = { onSetTheme(ThemeMode.LIGHT) },
                            shape = SegmentedButtonDefaults.itemShape(1, 2),
                            icon = { Icon(Icons.Rounded.LightMode, null, Modifier.size(16.dp)) },
                        ) { Text(s.lightMode) }
                    }
                }
            }
        }

        // Subscription & Billing Architecture (Non-Simulated)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.WorkspacePremium, null, tint = RoyalBlue)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = s.subscriptionSection,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                TypePill(
                    text = "${user?.creditBalance ?: 0} ${s.creditsUnit}",
                    color = ElectricViolet,
                )
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(Icons.Rounded.CreditCard, null, tint = WarningAmber, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(s.billingNoticeTitle, style = MaterialTheme.typography.labelLarge)
                        Text(
                            s.billingNoticeBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        items(sortedPlans, key = { it.tierKey }) { plan ->
            val isActive = user?.tierKey == plan.tierKey
            val (name, desc) = when (plan.tierKey) {
                SubscriptionTier.FREE.key -> s.tierFreeName to s.tierFreeDesc
                SubscriptionTier.STARTER.key -> s.tierStarterName to s.tierStarterDesc
                SubscriptionTier.PRO.key -> s.tierProName to s.tierProDesc
                else -> s.tierBusinessName to s.tierBusinessDesc
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = if (isActive) 1.5.dp else 1.dp,
                    color = if (isActive) ElectricViolet else MaterialTheme.colorScheme.outlineVariant,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                if (isActive) TypePill(s.currentPlanBadge, SuccessGreen)
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(plan.priceUsd, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = ElectricViolet)
                            Text("${plan.monthlyCredits} ${s.creditsUnit}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (!isActive) {
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { showPaymentInfoFor = plan },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("plan_details_${plan.tierKey}"),
                        ) {
                            Icon(Icons.Rounded.Lock, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(s.selectPlanBtn)
                        }
                    }
                }
            }
        }

        // Admin Panel Entry
        item {
            Surface(
                onClick = onOpenAdmin,
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_admin_panel_button"),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.AdminPanelSettings, null, tint = RoyalBlue, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(s.adminPanelBtn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(s.adminPanelSub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Credit History Ledger
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.History, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(s.creditHistoryTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }

        if (creditHistory.isEmpty()) {
            item {
                Text(
                    text = s.noCreditHistory,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(creditHistory.take(15), key = { it.id }) { entry ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.actionLabel, style = MaterialTheme.typography.labelLarge)
                            Text(
                                text = "${s.availableCredits}: ${entry.balanceAfter}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = if (entry.delta >= 0) "+${entry.delta}" else "${entry.delta}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (entry.delta >= 0) SuccessGreen else ErrorRose,
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(18.dp)) }
    }

    showPaymentInfoFor?.let { plan ->
        AlertDialog(
            onDismissRequest = { showPaymentInfoFor = null },
            title = { Text(s.paymentNotConfiguredTitle) },
            text = {
                Text("${plan.tierKey.uppercase()} (${plan.priceUsd} • ${plan.monthlyCredits} ${s.creditsUnit})\n\n${s.paymentNotConfiguredBody}")
            },
            confirmButton = {
                Button(onClick = { showPaymentInfoFor = null }) { Text(s.close) }
            },
        )
    }
}
