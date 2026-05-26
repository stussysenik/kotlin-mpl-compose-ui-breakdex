package com.breakdex.data.dao

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import app.cash.sqldelight.coroutines.mapToList
import com.breakdex.db.BreakdexDbQueries
import com.breakdex.domain.model.SyncOperation
import com.breakdex.domain.model.SyncProvider
import com.breakdex.domain.model.SyncLog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.Instant

class SyncOperationsDao(private val q: BreakdexDbQueries) : BreakdexDao() {

    fun getAll(): Flow<List<SyncOperation>> =
        q.getAllSyncOperations().asFlow().mapToList(io).map { list ->
            list.map { it.toSyncOperation() }
        }

    fun getById(id: String): Flow<SyncOperation?> =
        q.getSyncOperationById(id).asFlow().mapToOneOrNull(io).map { it?.toSyncOperation() }

    fun getPending(): Flow<List<SyncOperation>> =
        q.getPendingOperations().asFlow().mapToList(io).map { list ->
            list.map { it.toSyncOperation() }
        }

    fun getFailed(): Flow<List<SyncOperation>> =
        q.getFailedOperations().asFlow().mapToList(io).map { list ->
            list.map { it.toSyncOperation() }
        }

    suspend fun insert(operation: SyncOperation) = withContext(io) {
        q.insertSyncOperation(operation.id, operation.contentHash,
            operation.operationType, operation.status, operation.priority.toLong(),
            operation.retryCount.toLong(), operation.createdAt.toEpochMilliseconds())
    }

    suspend fun incrementRetry(id: String) = withContext(io) { q.incrementRetry(id) }

    suspend fun updateStatus(id: String, status: String) = withContext(io) {
        q.updateOperationStatus(status, id)
    }

    suspend fun delete(id: String) = withContext(io) { q.deleteSyncOperation(id) }

    private fun com.breakdex.db.Sync_operations.toSyncOperation() = SyncOperation(
        id = id, contentHash = content_hash, operationType = operation_type,
        status = status, priority = priority.toInt(), retryCount = retry_count.toInt(),
        createdAt = Instant.fromEpochMilliseconds(created_at)
    )
}

class SyncProvidersDao(private val q: BreakdexDbQueries) : BreakdexDao() {

    fun getAll(): Flow<List<SyncProvider>> =
        q.getAllSyncProviders().asFlow().mapToList(io).map { list ->
            list.map { it.toSyncProvider() }
        }

    fun getById(id: String): Flow<SyncProvider?> =
        q.getSyncProviderById(id).asFlow().mapToOneOrNull(io).map { it?.toSyncProvider() }

    fun getEnabled(): Flow<List<SyncProvider>> =
        q.getEnabledProviders().asFlow().mapToList(io).map { list ->
            list.map { it.toSyncProvider() }
        }

    suspend fun insert(provider: SyncProvider) = withContext(io) {
        q.insertSyncProvider(provider.id, provider.providerType, provider.displayName,
            if (provider.enabled) 1L else 0L, provider.configJson ?: "{}",
            provider.createdAt.toEpochMilliseconds())
    }

    suspend fun setEnabled(id: String, enabled: Boolean) = withContext(io) {
        q.updateProviderEnabled(if (enabled) 1L else 0L, id)
    }

    suspend fun delete(id: String) = withContext(io) { q.deleteSyncProvider(id) }

    private fun com.breakdex.db.Sync_providers.toSyncProvider() = SyncProvider(
        id = id, providerType = provider_type, displayName = display_name,
        enabled = enabled != 0L, configJson = config_json,
        createdAt = Instant.fromEpochMilliseconds(created_at)
    )
}

class SyncLogDao(private val q: BreakdexDbQueries) : BreakdexDao() {

    fun getAll(): Flow<List<SyncLog>> =
        q.getAllSyncLog().asFlow().mapToList(io).map { list -> list.map { it.toSyncLog() } }

    fun getPending(): Flow<List<SyncLog>> =
        q.getPendingSyncItems().asFlow().mapToList(io).map { list -> list.map { it.toSyncLog() } }

    suspend fun insert(log: SyncLog) = withContext(io) {
        q.insertSyncLog(log.id, log.entityId, log.entityTable, log.action,
            if (log.synced) 1L else 0L, if (log.videoSynced) 1L else 0L,
            log.createdAt.toEpochMilliseconds())
    }

    suspend fun markSynced(id: String) = withContext(io) { q.markSynced(id) }

    suspend fun count(): Long = withContext(io) { q.getSyncCount().executeAsOne() }

    suspend fun delete(id: String) = withContext(io) { q.deleteSyncLog(id) }

    private fun com.breakdex.db.Sync_log.toSyncLog() = SyncLog(
        id = id, entityId = entity_id, entityTable = entity_table,
        action = action, synced = synced != 0L, videoSynced = video_synced != 0L,
        createdAt = Instant.fromEpochMilliseconds(created_at)
    )
}
