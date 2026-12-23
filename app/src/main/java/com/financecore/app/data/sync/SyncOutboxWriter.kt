package com.financecore.app.data.sync

import com.financecore.app.data.local.dao.SyncOutboxDao
import com.financecore.app.data.local.entity.SyncOutboxEntity

/**
 * Enqueues and coalesces local mutations into sync_outbox inside the same
 * Room transaction as the domain table write.
 */
class SyncOutboxWriter(
    private val outboxDao: SyncOutboxDao,
    private val syncGuard: SyncGuard,
) {
    suspend fun recordUpsert(entityType: String, entityUuid: String, baseVersion: Long, timestamp: String) {
        syncGuard.requireLocalWrite()

        val existing = outboxDao.findByEntity(entityType, entityUuid)
        val preservedBaseVersion = existing?.baseVersion ?: baseVersion

        outboxDao.upsert(
            SyncOutboxEntity(
                id = existing?.id ?: 0L,
                entityType = entityType,
                entityUuid = entityUuid,
                operation = SyncConstants.OP_UPSERT,
                baseVersion = preservedBaseVersion,
                idempotencyKey = null,
                createdAt = existing?.createdAt ?: timestamp,
                retryCount = 0,
                lastError = null,
            )
        )
    }

    suspend fun recordDelete(entityType: String, entityUuid: String, baseVersion: Long, timestamp: String) {
        syncGuard.requireLocalWrite()

        val existing = outboxDao.findByEntity(entityType, entityUuid)
        val effectiveBaseVersion = existing?.baseVersion ?: baseVersion

        // Created offline and deleted before ever syncing -> cancel outbox entry cleanly.
        if (effectiveBaseVersion == 0L) {
            outboxDao.deleteByEntity(entityType, entityUuid)
            return
        }

        outboxDao.upsert(
            SyncOutboxEntity(
                id = existing?.id ?: 0L,
                entityType = entityType,
                entityUuid = entityUuid,
                operation = SyncConstants.OP_DELETE,
                baseVersion = effectiveBaseVersion,
                idempotencyKey = null,
                createdAt = existing?.createdAt ?: timestamp,
                retryCount = 0,
                lastError = null,
            )
        )
    }
}
