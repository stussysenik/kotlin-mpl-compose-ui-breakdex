package com.breakdex.data.dao

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import app.cash.sqldelight.coroutines.mapToList
import com.breakdex.db.BreakdexDbQueries
import com.breakdex.domain.model.AuraAffinity
import com.breakdex.domain.model.AuraLink
import com.breakdex.domain.model.AuraPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.Instant

class AuraDao(private val q: BreakdexDbQueries) : BreakdexDao() {

    fun getAllLinks(): Flow<List<AuraLink>> =
        q.getAllAuraLinks().asFlow().mapToList(io).map { list -> list.map { it.toAuraLink() } }

    fun getOutgoing(fromMoveId: String): Flow<List<AuraLink>> =
        q.getOutgoingLinks(fromMoveId).asFlow().mapToList(io).map { list ->
            list.map { it.toAuraLink() }
        }

    fun getIncoming(toMoveId: String): Flow<List<AuraLink>> =
        q.getIncomingLinks(toMoveId).asFlow().mapToList(io).map { list ->
            list.map { it.toAuraLink() }
        }

    fun getByAffinity(affinity: String): Flow<List<AuraLink>> =
        q.getLinksByAffinity(affinity).asFlow().mapToList(io).map { list ->
            list.map { it.toAuraLink() }
        }

    suspend fun insertLink(link: AuraLink) = withContext(io) {
        q.insertAuraLink(link.fromMoveId, link.toMoveId, link.affinity.dbValue,
            link.createdAt.toEpochMilliseconds())
    }

    suspend fun deleteLink(fromMoveId: String, toMoveId: String) = withContext(io) {
        q.deleteAuraLink(fromMoveId, toMoveId)
    }

    suspend fun deleteLinksFrom(moveId: String) = withContext(io) {
        q.deleteAuraLinksByFrom(moveId)
    }

    fun getAllPresets(): Flow<List<AuraPreset>> =
        q.getAllAuraPresets().asFlow().mapToList(io).map { list ->
            list.map { it.toAuraPreset() }
        }

    fun getPresetById(id: String): Flow<AuraPreset?> =
        q.getAuraPresetById(id).asFlow().mapToOneOrNull(io).map { it?.toAuraPreset() }

    fun getDefaultPreset(): Flow<AuraPreset?> =
        q.getDefaultPreset().asFlow().mapToOneOrNull(io).map { it?.toAuraPreset() }

    suspend fun insertPreset(preset: AuraPreset) = withContext(io) {
        q.insertAuraPreset(preset.id, preset.name, if (preset.isDefault) 1L else 0L,
            preset.createdAt.toEpochMilliseconds())
    }

    suspend fun deletePreset(id: String) = withContext(io) { q.deleteAuraPreset(id) }

    private fun com.breakdex.db.Aura_links.toAuraLink() = AuraLink(
        fromMoveId = from_move_id, toMoveId = to_move_id,
        affinity = AuraAffinity.fromString(affinity),
        createdAt = Instant.fromEpochMilliseconds(created_at)
    )

    private fun com.breakdex.db.Aura_presets.toAuraPreset() = AuraPreset(
        id = id, name = name, isDefault = is_default != 0L,
        createdAt = Instant.fromEpochMilliseconds(created_at)
    )
}
