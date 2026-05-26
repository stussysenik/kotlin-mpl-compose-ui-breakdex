package com.breakdex.data.dao

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import app.cash.sqldelight.coroutines.mapToList
import com.breakdex.db.BreakdexDbQueries
import com.breakdex.domain.model.AssetCopy
import com.breakdex.domain.model.AssetManifest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.Instant

class AssetManifestDao(private val q: BreakdexDbQueries) : BreakdexDao() {

    fun getAll(): Flow<List<AssetManifest>> =
        q.getAllAssetManifests().asFlow().mapToList(io).map { list ->
            list.map { it.toManifest() }
        }

    fun getByHash(hash: String): Flow<AssetManifest?> =
        q.getManifestByHash(hash).asFlow().mapToOneOrNull(io).map { it?.toManifest() }

    suspend fun countAll(): Long = withContext(io) { q.countManifest().executeAsOne() }

    suspend fun insert(manifest: AssetManifest) = withContext(io) {
        q.insertAssetManifest(manifest.contentHash, manifest.fileSizeBytes,
            manifest.localPath, manifest.mimeType, manifest.sourceType,
            manifest.createdAt.toEpochMilliseconds())
    }

    suspend fun delete(hash: String) = withContext(io) { q.deleteAssetManifest(hash) }

    private fun com.breakdex.db.Asset_manifest.toManifest() = AssetManifest(
        contentHash = content_hash, fileSizeBytes = file_size_bytes,
        localPath = local_path, mimeType = mime_type,
        sourceType = source_type,
        createdAt = Instant.fromEpochMilliseconds(created_at)
    )
}

class AssetCopiesDao(private val q: BreakdexDbQueries) : BreakdexDao() {

    fun getAll(): Flow<List<AssetCopy>> =
        q.getAllAssetCopies().asFlow().mapToList(io).map { list ->
            list.map { it.toAssetCopy() }
        }

    fun getById(id: String): Flow<AssetCopy?> =
        q.getAssetCopyById(id).asFlow().mapToOneOrNull(io).map { it?.toAssetCopy() }

    fun getByHash(hash: String): Flow<List<AssetCopy>> =
        q.getCopiesByHash(hash).asFlow().mapToList(io).map { list ->
            list.map { it.toAssetCopy() }
        }

    fun getByProvider(provider: String): Flow<List<AssetCopy>> =
        q.getCopiesByProvider(provider).asFlow().mapToList(io).map { list ->
            list.map { it.toAssetCopy() }
        }

    suspend fun insert(copy: AssetCopy) = withContext(io) {
        q.insertAssetCopy(copy.id, copy.contentHash, copy.provider,
            copy.remotePath ?: "", copy.status,
            copy.uploadedAt?.toEpochMilliseconds())
    }

    suspend fun updateStatus(id: String, status: String) = withContext(io) {
        q.updateCopyStatus(status, id)
    }

    suspend fun delete(id: String) = withContext(io) { q.deleteAssetCopy(id) }

    private fun com.breakdex.db.Asset_copies.toAssetCopy() = AssetCopy(
        id = id, contentHash = content_hash, provider = provider,
        remotePath = remote_path, status = status,
        uploadedAt = uploaded_at?.let { Instant.fromEpochMilliseconds(it) }
    )
}
