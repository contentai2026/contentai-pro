package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AnnouncementEntity
import com.example.data.local.CalendarEventEntity
import com.example.data.local.ContentAiDatabase
import com.example.data.local.ContentItemEntity
import com.example.data.local.CreditLedgerEntity
import com.example.data.local.ManagedUserEntity
import com.example.data.local.PlanConfigEntity
import com.example.data.local.PreferencesStore
import com.example.data.local.SystemLogEntity
import com.example.data.repository.AiRepository
import com.example.data.repository.ContentRepository
import com.example.data.repository.PlaceholderAiRepository
import com.example.i18n.stringsFor
import com.example.model.AiGenerationRequest
import com.example.model.AiGenerationResult
import com.example.model.AppLanguage
import com.example.model.CalendarStatus
import com.example.model.ContentType
import com.example.model.GenerationUiState
import com.example.model.PlatformTarget
import com.example.model.SubscriptionTier
import com.example.model.ThemeMode
import com.example.model.ToastMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel @JvmOverloads constructor(
    application: Application,
    private val aiRepository: AiRepository = PlaceholderAiRepository(),
) : AndroidViewModel(application) {

    private val prefs = PreferencesStore(application)
    private val db = ContentAiDatabase.getInstance(application)
    private val contentRepo = ContentRepository(db)

    val language: StateFlow<AppLanguage> = prefs.language
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppLanguage.FA)

    val themeMode: StateFlow<ThemeMode> = prefs.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ThemeMode.DARK)

    val contentItems: StateFlow<List<ContentItemEntity>> = contentRepo.contentItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val calendarEvents: StateFlow<List<CalendarEventEntity>> = contentRepo.calendarEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val creditHistory: StateFlow<List<CreditLedgerEntity>> = contentRepo.creditHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val announcements: StateFlow<List<AnnouncementEntity>> = contentRepo.announcements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val systemLogs: StateFlow<List<SystemLogEntity>> = contentRepo.systemLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val planConfigs: StateFlow<List<PlanConfigEntity>> = contentRepo.planConfigs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val managedUsers: StateFlow<List<ManagedUserEntity>> = contentRepo.managedUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val currentUser: StateFlow<ManagedUserEntity?> = contentRepo.currentLocalUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val totalTokens: StateFlow<Int> = contentRepo.totalTokens
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    private val _generationState = MutableStateFlow<GenerationUiState>(GenerationUiState.Idle)
    val generationState: StateFlow<GenerationUiState> = _generationState.asStateFlow()

    private val _toast = MutableStateFlow<ToastMessage?>(null)
    val toast: StateFlow<ToastMessage?> = _toast.asStateFlow()

    val isLiveAiConnected: Boolean get() = aiRepository.isLiveAiConnected

    init {
        viewModelScope.launch {
            contentRepo.ensureInitialized()
        }
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            val next = if (language.value == AppLanguage.FA) AppLanguage.EN else AppLanguage.FA
            prefs.setLanguage(next)
        }
    }

    fun setLanguage(target: AppLanguage) {
        viewModelScope.launch { prefs.setLanguage(target) }
    }

    fun toggleTheme() {
        viewModelScope.launch {
            val next = if (themeMode.value == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
            prefs.setThemeMode(next)
        }
    }

    fun setTheme(mode: ThemeMode) {
        viewModelScope.launch { prefs.setThemeMode(mode) }
    }

    fun clearToast() {
        _toast.value = null
    }

    fun showToast(text: String, isError: Boolean = false) {
        _toast.value = ToastMessage(text = text, isError = isError)
    }

    fun resetGenerationState() {
        _generationState.value = GenerationUiState.Idle
    }

    fun generateContent(
        type: ContentType,
        topic: String,
        platform: PlatformTarget,
        subOption: String,
        durationSeconds: String,
        tone: String,
        imageUri: String?,
    ) {
        val currentLang = language.value
        val s = stringsFor(currentLang)

        if (type == ContentType.IMAGE_ANALYSIS && imageUri.isNullOrBlank()) {
            _generationState.value = GenerationUiState.Error(s.validationImageRequired)
            return
        }
        if (type != ContentType.IMAGE_ANALYSIS && topic.isBlank()) {
            _generationState.value = GenerationUiState.Error(s.validationTopicRequired)
            return
        }

        val balance = currentUser.value?.creditBalance ?: 0
        if (currentUser.value?.isSuspended == true) {
            _generationState.value = GenerationUiState.Error(
                if (currentLang == AppLanguage.FA) "حساب کاربری محلی مسدود شده است."
                else "Local account is currently suspended."
            )
            return
        }
        if (balance < type.creditCost) {
            _generationState.value = GenerationUiState.Error(s.insufficientCreditsBody)
            return
        }

        viewModelScope.launch {
            _generationState.value = GenerationUiState.Loading
            try {
                val request = AiGenerationRequest(
                    type = type,
                    topic = topic,
                    platform = platform,
                    subOption = subOption,
                    durationSeconds = durationSeconds,
                    tone = tone,
                    language = currentLang,
                    imageUri = imageUri,
                )
                val result = aiRepository.generate(request)
                result.fold(
                    onSuccess = { generated ->
                        val deducted = contentRepo.tryDeductCredits(
                            amount = generated.creditCost,
                            actionLabel = type.key,
                            estimatedTokens = generated.estimatedTokens,
                        )
                        if (deducted) {
                            _generationState.value = GenerationUiState.Success(generated)
                        } else {
                            _generationState.value = GenerationUiState.Error(s.insufficientCreditsBody)
                        }
                    },
                    onFailure = { error ->
                        contentRepo.logError("AiRepository", error.message ?: "Generation failed")
                        _generationState.value = GenerationUiState.Error(
                            error.message ?: s.validationTopicRequired
                        )
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                contentRepo.logError("MainViewModel", e.localizedMessage ?: "Unexpected error")
                _generationState.value = GenerationUiState.Error(
                    e.localizedMessage ?: "Unexpected error"
                )
            }
        }
    }

    fun saveGeneratedToLibrary(
        type: ContentType,
        platform: PlatformTarget,
        result: AiGenerationResult,
    ) {
        val s = stringsFor(language.value)
        viewModelScope.launch {
            contentRepo.saveContentItem(
                title = result.title,
                body = result.body,
                typeKey = type.key,
                platformKey = platform.key,
                languageCode = language.value.code,
                isPlaceholder = result.isPlaceholder,
                estimatedTokens = result.estimatedTokens,
            )
            showToast(s.savedToLibraryMsg)
        }
    }

    fun scheduleGeneratedToCalendar(
        platform: PlatformTarget,
        result: AiGenerationResult,
        dateText: String,
    ) {
        val s = stringsFor(language.value)
        viewModelScope.launch {
            contentRepo.addCalendarEvent(
                title = result.title,
                notes = result.body.take(400),
                dateText = dateText,
                platformKey = platform.key,
                statusKey = CalendarStatus.SCHEDULED.key,
            )
            showToast(s.addedToCalendarMsg)
        }
    }

    fun updateLibraryItem(item: ContentItemEntity) {
        val s = stringsFor(language.value)
        viewModelScope.launch {
            contentRepo.updateContentItem(item)
            showToast(s.saved)
        }
    }

    fun deleteLibraryItem(id: Long) {
        viewModelScope.launch {
            contentRepo.deleteContentItem(id)
        }
    }

    fun addCalendarEvent(
        title: String,
        notes: String,
        dateText: String,
        platform: PlatformTarget,
        status: CalendarStatus,
    ) {
        val s = stringsFor(language.value)
        viewModelScope.launch {
            contentRepo.addCalendarEvent(
                title = title,
                notes = notes,
                dateText = dateText,
                platformKey = platform.key,
                statusKey = status.key,
            )
            showToast(s.addedToCalendarMsg)
        }
    }

    fun updateCalendarEvent(event: CalendarEventEntity) {
        val s = stringsFor(language.value)
        viewModelScope.launch {
            contentRepo.updateCalendarEvent(event)
            showToast(s.saved)
        }
    }

    fun deleteCalendarEvent(id: Long) {
        viewModelScope.launch {
            contentRepo.deleteCalendarEvent(id)
        }
    }

    fun saveProfile(displayName: String, handle: String) {
        val s = stringsFor(language.value)
        viewModelScope.launch {
            contentRepo.updateLocalProfile(displayName, handle)
            showToast(s.profileSaved)
        }
    }

    // Admin local preview operations
    fun adminAdjustCredits(userId: String, delta: Int) {
        viewModelScope.launch {
            val label = if (delta >= 0) "admin_grant" else "admin_deduct"
            contentRepo.adminAdjustUserCredits(userId, delta, label)
        }
    }

    fun adminToggleSuspend(userId: String, suspend: Boolean) {
        viewModelScope.launch {
            contentRepo.adminToggleSuspend(userId, suspend)
        }
    }

    fun adminChangeTier(userId: String, tier: SubscriptionTier) {
        val s = stringsFor(language.value)
        viewModelScope.launch {
            contentRepo.adminChangeTier(userId, tier)
            showToast(s.adminPlanSaved)
        }
    }

    fun adminUpdatePlan(plan: PlanConfigEntity) {
        val s = stringsFor(language.value)
        viewModelScope.launch {
            contentRepo.adminUpdatePlan(plan)
            showToast(s.adminPlanSaved)
        }
    }

    fun adminAddAnnouncement(message: String) {
        viewModelScope.launch {
            if (language.value == AppLanguage.FA) {
                contentRepo.adminAddAnnouncement(messageFa = message, messageEn = message)
            } else {
                contentRepo.adminAddAnnouncement(messageFa = message, messageEn = message)
            }
            showToast(stringsFor(language.value).saved)
        }
    }

    fun adminDeleteAnnouncement(id: Long) {
        viewModelScope.launch {
            contentRepo.adminDeleteAnnouncement(id)
        }
    }

    fun adminClearLogs() {
        viewModelScope.launch {
            contentRepo.adminClearLogs()
        }
    }
}
