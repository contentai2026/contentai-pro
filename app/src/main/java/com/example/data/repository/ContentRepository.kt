package com.example.data.repository

import com.example.data.local.AnnouncementEntity
import com.example.data.local.CalendarEventEntity
import com.example.data.local.ContentAiDatabase
import com.example.data.local.ContentItemEntity
import com.example.data.local.CreditLedgerEntity
import com.example.data.local.ManagedUserEntity
import com.example.data.local.PlanConfigEntity
import com.example.data.local.SystemLogEntity
import com.example.model.SubscriptionTier
import kotlinx.coroutines.flow.Flow

class ContentRepository(private val db: ContentAiDatabase) {
    val contentItems: Flow<List<ContentItemEntity>> = db.contentItemDao().observeAll()
    val calendarEvents: Flow<List<CalendarEventEntity>> = db.calendarEventDao().observeAll()
    val creditHistory: Flow<List<CreditLedgerEntity>> = db.creditLedgerDao().observeRecent()
    val announcements: Flow<List<AnnouncementEntity>> = db.announcementDao().observeAll()
    val systemLogs: Flow<List<SystemLogEntity>> = db.systemLogDao().observeAll()
    val planConfigs: Flow<List<PlanConfigEntity>> = db.planConfigDao().observeAll()
    val managedUsers: Flow<List<ManagedUserEntity>> = db.managedUserDao().observeAll()
    val totalTokens: Flow<Int> = db.contentItemDao().observeTotalTokens()
    val currentLocalUser: Flow<ManagedUserEntity?> =
        db.managedUserDao().observeById(ContentAiDatabase.LOCAL_USER_ID)

    suspend fun ensureInitialized() {
        ContentAiDatabase.seedDefaultsIfEmpty(db)
    }

    suspend fun saveContentItem(
        title: String,
        body: String,
        typeKey: String,
        platformKey: String,
        languageCode: String,
        isPlaceholder: Boolean,
        estimatedTokens: Int,
    ): Long = db.contentItemDao().insert(
        ContentItemEntity(
            title = title.trim(),
            body = body.trim(),
            typeKey = typeKey,
            platformKey = platformKey,
            languageCode = languageCode,
            isPlaceholder = isPlaceholder,
            estimatedTokens = estimatedTokens,
        )
    )

    suspend fun updateContentItem(item: ContentItemEntity) {
        db.contentItemDao().update(item.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteContentItem(id: Long) {
        db.contentItemDao().deleteById(id)
    }

    suspend fun addCalendarEvent(
        title: String,
        notes: String,
        dateText: String,
        platformKey: String,
        statusKey: String,
        linkedContentId: Long? = null,
    ): Long = db.calendarEventDao().insert(
        CalendarEventEntity(
            title = title.trim(),
            notes = notes.trim(),
            dateText = dateText.trim(),
            platformKey = platformKey,
            statusKey = statusKey,
            linkedContentId = linkedContentId,
        )
    )

    suspend fun updateCalendarEvent(event: CalendarEventEntity) {
        db.calendarEventDao().update(event)
    }

    suspend fun deleteCalendarEvent(id: Long) {
        db.calendarEventDao().deleteById(id)
    }

    suspend fun tryDeductCredits(amount: Int, actionLabel: String, estimatedTokens: Int): Boolean {
        val user = db.managedUserDao().getById(ContentAiDatabase.LOCAL_USER_ID) ?: return false
        if (user.isSuspended || user.creditBalance < amount) {
            db.systemLogDao().insert(
                SystemLogEntity(
                    level = "WARN",
                    message = if (user.isSuspended) "Generation blocked: local account suspended."
                    else "Generation blocked: insufficient credits (${user.creditBalance} < $amount).",
                    source = "CreditGuard",
                )
            )
            return false
        }
        val nextBalance = (user.creditBalance - amount).coerceAtLeast(0)
        db.managedUserDao().updateCredits(user.id, nextBalance)
        db.creditLedgerDao().insert(
            CreditLedgerEntity(
                actionLabel = actionLabel,
                delta = -amount,
                balanceAfter = nextBalance,
                estimatedTokens = estimatedTokens,
            )
        )
        db.systemLogDao().insert(
            SystemLogEntity(
                level = "INFO",
                message = "Deducted $amount credits for $actionLabel (est. $estimatedTokens tokens).",
                source = "AiStudio",
            )
        )
        return true
    }

    suspend fun updateLocalProfile(displayName: String, handle: String) {
        db.managedUserDao().updateProfile(
            ContentAiDatabase.LOCAL_USER_ID,
            displayName.trim(),
            handle.trim(),
        )
    }

    // Admin local-preview actions
    suspend fun adminAdjustUserCredits(userId: String, delta: Int, reason: String) {
        val user = db.managedUserDao().getById(userId) ?: return
        val nextBalance = (user.creditBalance + delta).coerceAtLeast(0)
        db.managedUserDao().updateCredits(userId, nextBalance)
        db.creditLedgerDao().insert(
            CreditLedgerEntity(
                actionLabel = reason,
                delta = delta,
                balanceAfter = nextBalance,
            )
        )
        db.systemLogDao().insert(
            SystemLogEntity(
                level = "INFO",
                message = "Admin preview adjusted $userId credits by $delta -> $nextBalance.",
                source = "AdminPanel",
            )
        )
    }

    suspend fun adminToggleSuspend(userId: String, suspend: Boolean) {
        db.managedUserDao().updateSuspended(userId, suspend)
        db.systemLogDao().insert(
            SystemLogEntity(
                level = "WARN",
                message = "Admin preview set suspended=$suspend for $userId.",
                source = "AdminPanel",
            )
        )
    }

    suspend fun adminChangeTier(userId: String, tier: SubscriptionTier) {
        db.managedUserDao().updateTier(userId, tier.key)
        db.systemLogDao().insert(
            SystemLogEntity(
                level = "INFO",
                message = "Admin preview assigned tier=${tier.key} to $userId (no payment simulated).",
                source = "AdminPanel",
            )
        )
    }

    suspend fun adminUpdatePlan(plan: PlanConfigEntity) {
        db.planConfigDao().upsert(plan)
        db.systemLogDao().insert(
            SystemLogEntity(
                level = "INFO",
                message = "Plan ${plan.tierKey} updated (${plan.monthlyCredits} credits, ${plan.priceUsd}).",
                source = "AdminPanel",
            )
        )
    }

    suspend fun adminAddAnnouncement(messageFa: String, messageEn: String) {
        if (messageFa.isBlank() && messageEn.isBlank()) return
        db.announcementDao().insert(
            AnnouncementEntity(
                messageFa = messageFa.trim().ifBlank { messageEn.trim() },
                messageEn = messageEn.trim().ifBlank { messageFa.trim() },
            )
        )
    }

    suspend fun adminDeleteAnnouncement(id: Long) {
        db.announcementDao().deleteById(id)
    }

    suspend fun adminClearLogs() {
        db.systemLogDao().clearAll()
    }

    suspend fun logInfo(source: String, message: String) {
        db.systemLogDao().insert(SystemLogEntity(level = "INFO", message = message, source = source))
    }

    suspend fun logError(source: String, message: String) {
        db.systemLogDao().insert(SystemLogEntity(level = "ERROR", message = message, source = source))
    }
}
