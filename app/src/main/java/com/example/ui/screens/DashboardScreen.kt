package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CreditScore
import androidx.compose.material.icons.rounded.ImageSearch
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.ShortText
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AnnouncementEntity
import com.example.data.local.CalendarEventEntity
import com.example.data.local.ContentItemEntity
import com.example.data.local.ManagedUserEntity
import com.example.i18n.LocalStrings
import com.example.model.AppLanguage
import com.example.model.CalendarStatus
import com.example.model.ContentType
import com.example.ui.components.GradientButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatMetricCard
import com.example.ui.components.TypePill
import com.example.ui.components.WeeklyOutputChart
import com.example.ui.components.contentTypeTitle
import com.example.ui.components.platformLabel
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.VividPurple
import java.util.Calendar
import java.util.Locale

private data class QuickAction(
    val type: ContentType,
    val label: String,
    val icon: ImageVector,
    val accent: Color,
)

@Composable
fun DashboardScreen(
    language: AppLanguage,
    darkTheme: Boolean,
    user: ManagedUserEntity?,
    contentItems: List<ContentItemEntity>,
    calendarEvents: List<CalendarEventEntity>,
    announcements: List<AnnouncementEntity>,
    onOpenStudio: () -> Unit,
    onSelectTool: (ContentType) -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenAccount: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = LocalStrings.current
    val isFa = language == AppLanguage.FA
    val creditBalance = user?.creditBalance ?: 0
    val tierUpper = (user?.tierKey ?: "free").uppercase(Locale.US)
    val scheduledCount = remember(calendarEvents) {
        calendarEvents.count { it.statusKey != CalendarStatus.PUBLISHED.key }
    }

    val quickActions = listOf(
        QuickAction(ContentType.IDEAS, contentTypeTitle(ContentType.IDEAS.key, isFa), Icons.Rounded.Lightbulb, ElectricViolet),
        QuickAction(ContentType.SCRIPT, contentTypeTitle(ContentType.SCRIPT.key, isFa), Icons.Rounded.MovieCreation, RoyalBlue),
        QuickAction(ContentType.CAPTION, contentTypeTitle(ContentType.CAPTION.key, isFa), Icons.Rounded.ShortText, VividPurple),
        QuickAction(ContentType.HASHTAGS, contentTypeTitle(ContentType.HASHTAGS.key, isFa), Icons.Rounded.Tag, CyanGlow),
        QuickAction(ContentType.IMAGE_ANALYSIS, contentTypeTitle(ContentType.IMAGE_ANALYSIS.key, isFa), Icons.Rounded.ImageSearch, SkyBlue),
        QuickAction(ContentType.REWRITER, contentTypeTitle(ContentType.REWRITER.key, isFa), Icons.Rounded.AutoFixHigh, IndigoAccent),
        QuickAction(ContentType.MARKETING, contentTypeTitle(ContentType.MARKETING.key, isFa), Icons.Rounded.Campaign, SuccessGreen),
    )

    // Compute real 7-day generation counts from saved Room content items
    val weeklyCounts = remember(contentItems) {
        val now = Calendar.getInstance()
        now.set(Calendar.HOUR_OF_DAY, 23)
        now.set(Calendar.MINUTE, 59)
        now.set(Calendar.SECOND, 59)
        val endMs = now.timeInMillis
        val dayMs = 86_400_000L
        (6 downTo 0).map { daysAgo ->
            val dayStart = endMs - (daysAgo + 1) * dayMs
            val dayEnd = endMs - daysAgo * dayMs
            contentItems.count { it.createdAt in (dayStart + 1)..dayEnd }
        }
    }
    val dayLabels = if (isFa) listOf("۶ر", "۵ر", "۴ر", "۳ر", "۲ر", "دی", "ام")
    else listOf("6d", "5d", "4d", "3d", "2d", "Yst", "Now")

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Hero Banner Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(214.dp)
                    .clip(RoundedCornerShape(24.dp)),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_dashboard_hero),
                    contentDescription = s.appName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xE80A0B18),
                                    Color(0xB80E1028),
                                    Color(0x400E1028),
                                )
                            )
                        ),
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White.copy(alpha = 0.14f),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = null,
                                        tint = Color(0xFF93C5FD),
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = s.localModeNotice,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "${s.welcomePrefix} ${user?.displayName ?: s.appName}",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = s.dashboardHeroSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD6DCFA),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        GradientButton(
                            text = s.openStudioCta,
                            icon = Icons.Rounded.AutoAwesome,
                            onClick = onOpenStudio,
                            modifier = Modifier.testTag("dashboard_open_studio_button"),
                        )
                    }
                }
            }
        }

        // Announcement Banner
        if (announcements.isNotEmpty()) {
            item {
                val ann = announcements.first()
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = if (darkTheme) 0.45f else 0.7f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = s.announcementsTitle,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = if (isFa) ann.messageFa else ann.messageEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        // 2x2 Metrics Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StatMetricCard(
                        label = s.availableCredits,
                        value = "$creditBalance",
                        icon = Icons.Rounded.CreditScore,
                        accent = ElectricViolet,
                        modifier = Modifier.weight(1f),
                    )
                    StatMetricCard(
                        label = s.totalGenerated,
                        value = "${contentItems.size}",
                        icon = Icons.Rounded.LibraryBooks,
                        accent = RoyalBlue,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StatMetricCard(
                        label = s.scheduledPosts,
                        value = "$scheduledCount",
                        icon = Icons.Rounded.CalendarMonth,
                        accent = CyanGlow,
                        modifier = Modifier.weight(1f),
                    )
                    StatMetricCard(
                        label = s.activePlan,
                        value = tierUpper,
                        icon = Icons.Rounded.WorkspacePremium,
                        accent = SuccessGreen,
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onOpenAccount),
                    )
                }
            }
        }

        // Quick Actions Horizontal Row
        item {
            SectionHeader(title = s.quickActions, actionLabel = s.viewAll, onAction = onOpenStudio)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(quickActions, key = { it.type.key }) { action ->
                    Surface(
                        onClick = { onSelectTool(action.type) },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .width(108.dp)
                            .testTag("quick_action_${action.type.key}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(action.accent.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = action.icon,
                                    contentDescription = action.label,
                                    tint = action.accent,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = action.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        // Weekly Activity Chart
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeader(
                        title = s.weeklyActivity,
                        actionLabel = s.upgradePlan,
                        onAction = onOpenAccount,
                    )
                    Spacer(Modifier.height(10.dp))
                    WeeklyOutputChart(counts = weeklyCounts, labels = dayLabels)
                }
            }
        }

        // Recent Activity
        item {
            SectionHeader(
                title = s.recentActivity,
                actionLabel = if (contentItems.isNotEmpty()) s.viewAll else null,
                onAction = if (contentItems.isNotEmpty()) onOpenLibrary else null,
            )
        }

        if (contentItems.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_creator_studio),
                            contentDescription = s.noRecentActivity,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(RoundedCornerShape(14.dp)),
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = s.noRecentActivity,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = s.noRecentActivityHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(contentItems.take(4), key = { it.id }) { item ->
                Surface(
                    onClick = onOpenLibrary,
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TypePill(
                                text = contentTypeTitle(item.typeKey, isFa),
                                color = ElectricViolet,
                            )
                            Text(
                                text = platformLabel(item.platformKey, isFa),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = item.body.replace("\n", " "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(18.dp)) }
    }
}
