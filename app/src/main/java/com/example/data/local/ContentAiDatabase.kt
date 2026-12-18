package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.model.SubscriptionTier

@Database(
    entities = [
        ContentItemEntity::class,
        CalendarEventEntity::class,
        CreditLedgerEntity::class,
        AnnouncementEntity::class,
        SystemLogEntity::class,
        PlanConfigEntity::class,
        ManagedUserEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class ContentAiDatabase : RoomDatabase() {
    abstract fun contentItemDao(): ContentItemDao
    abstract fun calendarEventDao(): CalendarEventDao
    abstract fun creditLedgerDao(): CreditLedgerDao
    abstract fun announcementDao(): AnnouncementDao
    abstract fun systemLogDao(): SystemLogDao
    abstract fun planConfigDao(): PlanConfigDao
    abstract fun managedUserDao(): ManagedUserDao

    companion object {
        const val LOCAL_USER_ID = "local_owner"

        @Volatile
        private var instance: ContentAiDatabase? = null

        fun getInstance(context: Context): ContentAiDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ContentAiDatabase::class.java,
                    "contentai_pro_local.db",
                ).build().also { instance = it }
            }

        suspend fun seedDefaultsIfEmpty(db: ContentAiDatabase) {
            val existingUser = db.managedUserDao().getById(LOCAL_USER_ID)
            if (existingUser == null) {
                db.managedUserDao().upsert(
                    ManagedUserEntity(
                        id = LOCAL_USER_ID,
                        displayName = "تولیدکننده محتوا",
                        handle = "@contentai.creator",
                        tierKey = SubscriptionTier.FREE.key,
                        creditBalance = 25,
                        isSuspended = false,
                    )
                )
                db.planConfigDao().upsertAll(
                    listOf(
                        PlanConfigEntity(SubscriptionTier.FREE.key, 10, "$0"),
                        PlanConfigEntity(SubscriptionTier.STARTER.key, 100, "$12"),
                        PlanConfigEntity(SubscriptionTier.PRO.key, 500, "$29"),
                        PlanConfigEntity(SubscriptionTier.BUSINESS.key, 1500, "$69"),
                    )
                )
                db.announcementDao().insert(
                    AnnouncementEntity(
                        messageFa = "نسخه محلی فعال است. برای اتصال زنده به Gemini AI و همگام‌سازی ابری، Firebase را در پروژه فعال کنید.",
                        messageEn = "Local workspace mode is active. Enable Firebase to connect live Gemini AI and cloud sync.",
                    )
                )
                db.systemLogDao().insert(
                    SystemLogEntity(
                        level = "INFO",
                        message = "Initialized local Room workspace (Firebase declined).",
                        source = "Bootstrap",
                    )
                )
            }
        }
    }
}
