package com.example.model

enum class AppLanguage(val code: String, val label: String) {
    FA("fa", "فارسی"),
    EN("en", "EN"),
}

enum class ThemeMode(val key: String) {
    DARK("dark"),
    LIGHT("light"),
}

enum class ContentType(val key: String, val creditCost: Int) {
    IDEAS("ideas", 2),
    SCRIPT("script", 4),
    CAPTION("caption", 1),
    HASHTAGS("hashtags", 1),
    IMAGE_ANALYSIS("image_analysis", 3),
    REWRITER("rewriter", 1),
    MARKETING("marketing", 3),
}

enum class SubscriptionTier(val key: String, val monthlyCredits: Int, val priceUsd: String) {
    FREE("free", 10, "$0"),
    STARTER("starter", 100, "$12"),
    PRO("pro", 500, "$29"),
    BUSINESS("business", 1500, "$69"),
}

enum class CalendarStatus(val key: String) {
    PLANNED("planned"),
    SCHEDULED("scheduled"),
    PUBLISHED("published"),
}

enum class PlatformTarget(val key: String) {
    INSTAGRAM("instagram"),
    TIKTOK("tiktok"),
    BOTH("both"),
}

sealed interface GenerationUiState {
    data object Idle : GenerationUiState
    data object Loading : GenerationUiState
    data class Success(val result: AiGenerationResult) : GenerationUiState
    data class Error(val message: String) : GenerationUiState
}

data class AiGenerationRequest(
    val type: ContentType,
    val topic: String,
    val platform: PlatformTarget,
    val subOption: String,
    val durationSeconds: String = "",
    val tone: String = "",
    val language: AppLanguage = AppLanguage.FA,
    val imageUri: String? = null,
)

data class AiGenerationResult(
    val title: String,
    val body: String,
    val isPlaceholder: Boolean = true,
    val estimatedTokens: Int = 0,
    val creditCost: Int = 1,
    val disclaimer: String = "",
)

data class UserProfileState(
    val displayName: String = "کاربر ContentAI",
    val handle: String = "@creator.studio",
    val emailLabel: String = "local-workspace",
    val tier: SubscriptionTier = SubscriptionTier.FREE,
    val creditBalance: Int = 10,
    val isAdminPreviewUnlocked: Boolean = false,
)

data class ToastMessage(
    val id: Long = System.currentTimeMillis(),
    val text: String,
    val isError: Boolean = false,
)
