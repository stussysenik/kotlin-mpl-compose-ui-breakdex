package com.breakdex.service

import com.breakdex.data.dao.AssetCopiesDao
import com.breakdex.data.dao.AssetManifestDao
import com.breakdex.data.dao.MovesDao
import com.breakdex.domain.model.AssetManifest
import com.benasher44.uuid.uuid4
import kotlinx.coroutines.flow.first
import kotlinx.datetime.Clock

class VideoService(
    private val assetManifestDao: AssetManifestDao,
    private val assetCopiesDao: AssetCopiesDao,
    private val movesDao: MovesDao
) {
    suspend fun importVideo(
        localPath: String,
        mimeType: String = "video/mp4",
        sourceType: String = "import",
        contentHash: String? = null
    ): AssetManifest {
        val hash = contentHash ?: uuid4().toString()
        val manifest = AssetManifest(
            contentHash = hash,
            fileSizeBytes = 0L,
            localPath = localPath,
            mimeType = mimeType,
            sourceType = sourceType,
            createdAt = Clock.System.now()
        )
        assetManifestDao.insert(manifest)
        return manifest
    }

    suspend fun recordAssetCopy(
        contentHash: String,
        provider: String,
        remotePath: String? = null,
        status: String = "pending"
    ) {
        val copy = com.breakdex.domain.model.AssetCopy(
            id = uuid4().toString(),
            contentHash = contentHash,
            provider = provider,
            remotePath = remotePath,
            status = status,
            uploadedAt = null
        )
        assetCopiesDao.insert(copy)
    }

    suspend fun getAssetByHash(hash: String): AssetManifest? =
        assetManifestDao.getByHash(hash).first()
}
