package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.i18n.LocalStrings
import com.example.model.AiGenerationResult
import com.example.model.ContentType
import com.example.model.GenerationUiState
import com.example.model.PlatformTarget
import com.example.ui.components.CopyActionButton
import com.example.ui.components.DisclaimerChip
import com.example.ui.components.FirebasePlaceholderNotice
import com.example.ui.components.GradientButton
import com.example.ui.components.TypePill
import com.example.ui.components.copyToClipboard
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.WarningAmber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiToolScreen(
    type: ContentType,
    darkTheme: Boolean,
    creditBalance: Int,
    generationState: GenerationUiState,
    onGenerate: (
        topic: String,
        platform: PlatformTarget,
        subOption: String,
        durationSeconds: String,
        tone: String,
        imageUri: String?,
    ) -> Unit,
    onSaveToLibrary: (PlatformTarget, AiGenerationResult) -> Unit,
    onScheduleToCalendar: (PlatformTarget, AiGenerationResult, String) -> Unit,
    onCopiedToast: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val s = LocalStrings.current
    val context = LocalContext.current

    val subOptions = when (type) {
        ContentType.IDEAS -> s.ideaModes
        ContentType.SCRIPT -> s.scriptDurations
        ContentType.CAPTION -> s.captionModes
        ContentType.HASHTAGS -> s.hashtagModes
        ContentType.IMAGE_ANALYSIS -> s.imageModes
        ContentType.REWRITER -> s.rewriterModes
        ContentType.MARKETING -> s.marketingModes
    }

    var topic by rememberSaveable(type.key) { mutableStateOf("") }
    var selectedPlatform by rememberSaveable(type.key) { mutableStateOf(PlatformTarget.INSTAGRAM) }
    var selectedModeIndex by rememberSaveable(type.key) { mutableStateOf(0) }
    var selectedToneIndex by rememberSaveable(type.key) { mutableStateOf(0) }
    var customDuration by rememberSaveable(type.key) { mutableStateOf("45") }
    var pickedImageUri by rememberSaveable(type.key) { mutableStateOf<String?>(null) }

    val safeMode = subOptions.getOrElse(selectedModeIndex) { subOptions.first() }
    val safeTone = s.toneOptions.getOrElse(selectedToneIndex) { s.toneOptions.first() }
    val isCustomDuration = type == ContentType.SCRIPT && selectedModeIndex == subOptions.lastIndex

    // Zero-permission Android Photo Picker (Play Policy compliant)
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            pickedImageUri = uri.toString()
        }
    }

    // Reset sub-indices if switching language changes list length safely
    LaunchedEffect(subOptions.size) {
        if (selectedModeIndex >= subOptions.size) selectedModeIndex = 0
    }

    val toolTitle = when (type) {
        ContentType.IDEAS -> s.toolIdeasTitle
        ContentType.SCRIPT -> s.toolScriptTitle
        ContentType.CAPTION -> s.toolCaptionTitle
        ContentType.HASHTAGS -> s.toolHashtagTitle
        ContentType.IMAGE_ANALYSIS -> s.toolImageTitle
        ContentType.REWRITER -> s.toolRewriterTitle
        ContentType.MARKETING -> s.toolMarketingTitle
    }
    val topicHint = when (type) {
        ContentType.IDEAS -> s.topicHintIdeas
        ContentType.SCRIPT -> s.topicHintScript
        ContentType.CAPTION -> s.topicHintCaption
        ContentType.HASHTAGS -> s.topicHintHashtag
        ContentType.IMAGE_ANALYSIS -> s.topicHintImage
        ContentType.REWRITER -> s.topicHintRewriter
        ContentType.MARKETING -> s.topicHintMarketing
    }

    val todayText = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = toolTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f),
                )
                TypePill(
                    text = "$creditBalance ${s.creditsUnit}",
                    color = ElectricViolet,
                )
            }
        }

        item {
            FirebasePlaceholderNotice(darkTheme = darkTheme)
        }

        if (type == ContentType.HASHTAGS || type == ContentType.IDEAS) {
            item {
                DisclaimerChip(text = s.noViralGuarantee)
            }
        }

        // Image picker for Image Analyzer
        if (type == ContentType.IMAGE_ANALYSIS) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        if (pickedImageUri != null) {
                            AsyncImage(
                                model = Uri.parse(pickedImageUri),
                                contentDescription = s.imageSelectedLabel,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(190.dp)
                                    .clip(RoundedCornerShape(14.dp)),
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = s.imageSelectedLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                        }
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("pick_image_button"),
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (pickedImageUri == null) s.pickImageBtn else s.changeImageBtn)
                        }
                    }
                }
            }
        }

        // Platform selector
        if (type != ContentType.REWRITER) {
            item {
                Text(
                    text = s.platformLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    listOf(
                        PlatformTarget.INSTAGRAM to s.platformInstagram,
                        PlatformTarget.TIKTOK to s.platformTikTok,
                        PlatformTarget.BOTH to s.platformBoth,
                    ).forEach { (platform, label) ->
                        FilterChip(
                            selected = selectedPlatform == platform,
                            onClick = { selectedPlatform = platform },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                            modifier = Modifier.testTag("platform_chip_${platform.key}"),
                        )
                    }
                }
            }
        }

        // Mode / Duration selector
        item {
            Text(
                text = if (type == ContentType.SCRIPT) s.durationLabel else s.modeLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                subOptions.forEachIndexed { idx, label ->
                    FilterChip(
                        selected = selectedModeIndex == idx,
                        onClick = { selectedModeIndex = idx },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        ),
                    )
                }
            }
        }

        if (isCustomDuration) {
            item {
                OutlinedTextField(
                    value = customDuration,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) customDuration = it },
                    label = { Text(s.customDurationLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_duration_input"),
                )
            }
        }

        // Tone selector
        item {
            Text(
                text = s.toneLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                s.toneOptions.forEachIndexed { idx, tone ->
                    FilterChip(
                        selected = selectedToneIndex == idx,
                        onClick = { selectedToneIndex = idx },
                        label = { Text(tone) },
                    )
                }
            }
        }

        // Topic input
        item {
            OutlinedTextField(
                value = topic,
                onValueChange = { topic = it },
                label = { Text(s.topicLabel) },
                placeholder = { Text(topicHint) },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_topic_input"),
            )
        }

        // Generate CTA
        item {
            val isLoading = generationState is GenerationUiState.Loading
            GradientButton(
                text = if (isLoading) s.generating else "${s.generate} (${type.creditCost} ${s.creditsUnit})",
                icon = Icons.Rounded.AutoAwesome,
                enabled = !isLoading,
                onClick = {
                    onGenerate(
                        topic,
                        selectedPlatform,
                        safeMode,
                        if (isCustomDuration) customDuration else "",
                        safeTone,
                        pickedImageUri,
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("generate_content_button"),
            )
        }

        // Loading / Error / Result output
        item {
            AnimatedVisibility(visible = generationState !is GenerationUiState.Idle) {
                when (generationState) {
                    GenerationUiState.Idle -> Unit
                    GenerationUiState.Loading -> {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.5.dp,
                                    color = ElectricViolet,
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = s.generating,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }

                    is GenerationUiState.Error -> {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = generationState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                )
                            }
                        }
                    }

                    is GenerationUiState.Success -> {
                        val res = generationState.result
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                            tonalElevation = 2.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_result_card"),
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = s.outputTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    TypePill(
                                        text = s.sampleOutputBadge,
                                        color = WarningAmber,
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = res.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = res.body,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                if (res.disclaimer.isNotBlank()) {
                                    Spacer(Modifier.height(10.dp))
                                    DisclaimerChip(text = res.disclaimer)
                                }
                                Spacer(Modifier.height(14.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    CopyActionButton(
                                        label = s.copy,
                                        onClick = {
                                            copyToClipboard(context, res.title, res.body)
                                            onCopiedToast(s.copied)
                                        },
                                        modifier = Modifier.testTag("copy_result_button"),
                                    )
                                    OutlinedButton(
                                        onClick = { onSaveToLibrary(selectedPlatform, res) },
                                        modifier = Modifier.testTag("save_to_library_button"),
                                    ) {
                                        Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(s.saveToLibrary)
                                    }
                                    OutlinedButton(
                                        onClick = { onScheduleToCalendar(selectedPlatform, res, todayText) },
                                        modifier = Modifier.testTag("schedule_result_button"),
                                    ) {
                                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(s.scheduleToCalendar)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Box(Modifier.height(20.dp)) }
    }
}
