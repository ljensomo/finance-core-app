package com.financecore.app

import com.financecore.app.data.local.dao.SyncOutboxDao
import com.financecore.app.data.local.entity.SyncOutboxEntity
import com.financecore.app.data.sync.SyncConstants
import com.financecore.app.data.sync.SyncGuard
import com.financecore.app.data.sync.SyncOutboxWriter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncGuardAndOutboxTest {

    private class FakeOutboxDao : SyncOutboxDao {
        val entries = mutableMapOf<Pair<String, String>, SyncOutboxEntity>()
        private var nextId = 1L

        override fun observePendingCount(): Flow<Int> = flowOf(entries.size)
        override suspend fun getAllPending(): List<SyncOutboxEntity> = entries.values.sortedBy { it.id }
        override suspend fun findByEntity(entityType: String, entityUuid: String): SyncOutboxEntity? =
            entries[entityType to entityUuid]

        override suspend fun upsert(entry: SyncOutboxEntity) {
            val assigned = if (entry.id == 0L) entry.copy(id = nextId++) else entry
            entries[entry.entityType to entry.entityUuid] = assigned
        }

        override suspend fun assignIdempotencyKey(ids: List<Long>, key: String) {}
        override suspend fun recordFailure(ids: List<Long>, error: String?) {}

        override suspend fun deleteByEntity(entityType: String, entityUuid: String) {
            entries.remove(entityType to entityUuid)
        }

        override suspend fun deleteByIds(ids: List<Long>) {
            entries.entries.removeAll { it.value.id in ids }
        }
    }

    @Test
    fun applyingRemote_blocks_outbox_writes_and_resets_after_exception() = runTest {
        val guard = SyncGuard()
        val writer = SyncOutboxWriter(FakeOutboxDao(), guard)

        assertFalse(guard.isApplyingRemote)

        var threwDuringRemoteApply = false
        try {
            guard.withRemoteApply {
                assertTrue(guard.isApplyingRemote)
                try {
                    writer.recordUpsert(SyncConstants.ENTITY_TRANSACTIONS, "uuid-1", 1L, "2026-12-21T00:00:00Z")
                } catch (_: IllegalStateException) {
                    threwDuringRemoteApply = true
                }
                throw RuntimeException("simulated pull failure")
            }
        } catch (_: RuntimeException) {
        }

        assertTrue(threwDuringRemoteApply)
        assertFalse(guard.isApplyingRemote)
    }

    @Test
    fun outbox_coalesces_offline_create_edit_and_cancels_offline_delete() = runTest {
        val dao = FakeOutboxDao()
        val guard = SyncGuard()
        val writer = SyncOutboxWriter(dao, guard)

        // Create offline (version 0) then edit offline -> baseVersion stays 0
        writer.recordUpsert(SyncConstants.ENTITY_CATEGORIES, "cat-1", 0L, "2026-12-21T00:00:00Z")
        writer.recordUpsert(SyncConstants.ENTITY_CATEGORIES, "cat-1", 0L, "2026-12-21T00:01:00Z")
        assertEquals(1, dao.entries.size)
        assertEquals(0L, dao.findByEntity(SyncConstants.ENTITY_CATEGORIES, "cat-1")?.baseVersion)

        // Delete unsynced offline item -> removed cleanly from outbox
        writer.recordDelete(SyncConstants.ENTITY_CATEGORIES, "cat-1", 0L, "2026-12-21T00:02:00Z")
        assertNull(dao.findByEntity(SyncConstants.ENTITY_CATEGORIES, "cat-1"))

        // Edit synced item (version 3) then delete -> keeps DELETE with baseVersion 3
        writer.recordUpsert(SyncConstants.ENTITY_CATEGORIES, "cat-2", 3L, "2026-12-21T00:03:00Z")
        writer.recordDelete(SyncConstants.ENTITY_CATEGORIES, "cat-2", 3L, "2026-12-21T00:04:00Z")
        val entry = dao.findByEntity(SyncConstants.ENTITY_CATEGORIES, "cat-2")
        assertEquals(SyncConstants.OP_DELETE, entry?.operation)
        assertEquals(3L, entry?.baseVersion)
    }
}
