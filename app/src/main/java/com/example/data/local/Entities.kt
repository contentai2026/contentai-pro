package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "content_items")
data class ContentItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val body: String,
    val typeKey: String,
    val platformKey: String,
    val languageCode: String,
    val isPlaceholder: Boolean = true,
    val estimatedTokens: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "calendar_events")
data class CalendarEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val notes: String,
    val dateText: String,
    val platformKey: String,
    val statusKey: String,
    val linkedContentId: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "credit_ledger")
data class CreditLedgerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val actionLabel: String,
    val delta: Int,
    val balanceAfter: Int,
    val estimatedTokens: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "announcements")
data class AnnouncementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val messageFa: String,
    val messageEn: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "system_logs")
data class SystemLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val level: String, // INFO, WARN, ERROR
    val message: String,
    val source: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "plan_configs")
data class PlanConfigEntity(
    @PrimaryKey val tierKey: String,
    val monthlyCredits: Int,
    val priceUsd: String,
    val enabled: Boolean = true,
)

@Entity(tableName = "managed_users")
data class ManagedUserEntity(
    @PrimaryKey val id: String,
    val displayName: String,
    val handle: String,
    val tierKey: String,
    val creditBalance: Int,
    val isSuspended: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)
