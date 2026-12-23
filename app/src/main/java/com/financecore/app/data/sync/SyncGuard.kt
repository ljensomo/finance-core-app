package com.financecore.app.data.sync

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Prevents sync loops by separating local user mutations (which enqueue into
 * sync_outbox) from remote sync applications (which write directly via RemoteApplyDao).
 */
class SyncGuard {
    private val applyingRemoteFlag = AtomicBoolean(false)
    val syncMutex: Mutex = Mutex()

    val isApplyingRemote: Boolean
        get() = applyingRemoteFlag.get()

    suspend fun <T> withRemoteApply(block: suspend () -> T): T {
        check(applyingRemoteFlag.compareAndSet(false, true)) {
            "Nested remote apply is not allowed."
        }
        return try {
            block()
        } finally {
            applyingRemoteFlag.set(false)
        }
    }

    fun requireLocalWrite() {
        check(!applyingRemoteFlag.get()) {
            "Local repository write attempted while applyingRemote == true; this would cause a sync loop."
        }
    }

    suspend fun <T> withSyncLock(block: suspend () -> T): T = syncMutex.withLock { block() }
}
