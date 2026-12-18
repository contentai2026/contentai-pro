package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ContentItemDao {
    @Query("SELECT * FROM content_items ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ContentItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ContentItemEntity): Long

    @Update
    suspend fun update(item: ContentItemEntity)

    @Query("DELETE FROM content_items WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COALESCE(SUM(estimatedTokens), 0) FROM content_items")
    fun observeTotalTokens(): Flow<Int>
}

@Dao
interface CalendarEventDao {
    @Query("SELECT * FROM calendar_events ORDER BY dateText ASC, createdAt DESC")
    fun observeAll(): Flow<List<CalendarEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: CalendarEventEntity): Long

    @Update
    suspend fun update(event: CalendarEventEntity)

    @Query("DELETE FROM calendar_events WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface CreditLedgerDao {
    @Query("SELECT * FROM credit_ledger ORDER BY createdAt DESC LIMIT 50")
    fun observeRecent(): Flow<List<CreditLedgerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: CreditLedgerEntity)
}

@Dao
interface AnnouncementDao {
    @Query("SELECT * FROM announcements ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<AnnouncementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(announcement: AnnouncementEntity)

    @Query("DELETE FROM announcements WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface SystemLogDao {
    @Query("SELECT * FROM system_logs ORDER BY createdAt DESC LIMIT 100")
    fun observeAll(): Flow<List<SystemLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: SystemLogEntity)

    @Query("DELETE FROM system_logs")
    suspend fun clearAll()
}

@Dao
interface PlanConfigDao {
    @Query("SELECT * FROM plan_configs ORDER BY monthlyCredits ASC")
    fun observeAll(): Flow<List<PlanConfigEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(plans: List<PlanConfigEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(plan: PlanConfigEntity)
}

@Dao
interface ManagedUserDao {
    @Query("SELECT * FROM managed_users ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ManagedUserEntity>>

    @Query("SELECT * FROM managed_users WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<ManagedUserEntity?>

    @Query("SELECT * FROM managed_users WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ManagedUserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(user: ManagedUserEntity)

    @Query("UPDATE managed_users SET creditBalance = :newBalance WHERE id = :id")
    suspend fun updateCredits(id: String, newBalance: Int)

    @Query("UPDATE managed_users SET isSuspended = :suspended WHERE id = :id")
    suspend fun updateSuspended(id: String, suspended: Boolean)

    @Query("UPDATE managed_users SET tierKey = :tierKey WHERE id = :id")
    suspend fun updateTier(id: String, tierKey: String)

    @Query("UPDATE managed_users SET displayName = :displayName, handle = :handle WHERE id = :id")
    suspend fun updateProfile(id: String, displayName: String, handle: String)
}
