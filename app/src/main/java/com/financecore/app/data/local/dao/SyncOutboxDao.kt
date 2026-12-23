package com.financecore.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.financecore.app.data.local.entity.SyncOutboxEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SyncOutboxDao {
    @Query("SELECT COUNT(*) FROM sync_outbox")
    fun observePendingCount(): Flow<Int>

    @Query("SELECT * FROM sync_outbox ORDER BY id ASC")
    suspend fun getAllPending(): List<SyncOutboxEntity>

    @Query("SELECT * FROM sync_outbox WHERE entity_type = :entityType AND entity_uuid = :entityUuid LIMIT 1")
    suspend fun findByEntity(entityType: String, entityUuid: String): SyncOutboxEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: SyncOutboxEntity)

    @Query("UPDATE sync_outbox SET idempotency_key = :key WHERE id IN (:ids)")
    suspend fun assignIdempotencyKey(ids: List<Long>, key: String)

    @Query("UPDATE sync_outbox SET retry_count = retry_count + 1, last_error = :error WHERE id IN (:ids)")
    suspend fun recordFailure(ids: List<Long>, error: String?)

    @Query("DELETE FROM sync_outbox WHERE entity_type = :entityType AND entity_uuid = :entityUuid")
    suspend fun deleteByEntity(entityType: String, entityUuid: String)

    @Query("DELETE FROM sync_outbox WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)
}
