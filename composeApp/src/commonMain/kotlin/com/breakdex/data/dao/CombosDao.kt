package com.breakdex.data.dao

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import app.cash.sqldelight.coroutines.mapToList
import com.breakdex.db.BreakdexDbQueries
import com.breakdex.domain.model.Combo
import com.breakdex.domain.model.ComboMove
import com.benasher44.uuid.uuid4
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.Instant

class CombosDao(private val q: BreakdexDbQueries) : BreakdexDao() {

    fun getAll(): Flow<List<Combo>> =
        q.getAllCombos().asFlow().mapToList(io).map { list -> list.map { it.toCombo() } }

    fun getById(id: String): Flow<Combo?> =
        q.getComboById(id).asFlow().mapToOneOrNull(io).map { it?.toCombo() }

    fun getMoves(comboId: String): Flow<List<ComboMove>> =
        q.getComboMoves(comboId).asFlow().mapToList(io).map { list ->
            list.map { row ->
                ComboMove(
                    id = row.id, comboId = row.combo_id, moveId = row.move_id,
                    sequenceIndex = row.sequence_index.toInt(),
                    moveName = row.move_name ?: "", moveState = row.move_state ?: "NEW",
                    moveCategory = row.move_category ?: "default"
                )
            }
        }

    suspend fun insert(combo: Combo) = withContext(io) {
        q.insertCombo(combo.id, combo.name, combo.notes, combo.activeVideoPath,
            combo.contentHash, combo.createdAt.toEpochMilliseconds())
    }

    suspend fun update(combo: Combo) = withContext(io) {
        q.updateCombo(combo.name, combo.notes, combo.activeVideoPath,
            combo.contentHash, combo.id)
    }

    suspend fun delete(id: String) = withContext(io) {
        q.deleteComboMoves(id)
        q.deleteCombo(id)
    }

    suspend fun addMove(comboId: String, moveId: String, index: Int) = withContext(io) {
        q.insertComboMove(uuid4().toString(), comboId, moveId, index.toLong())
    }

    suspend fun clearMoves(comboId: String) = withContext(io) {
        q.deleteComboMoves(comboId)
    }

    private fun com.breakdex.db.Combos.toCombo() = Combo(
        id = id, name = name, notes = notes,
        activeVideoPath = active_video_path, contentHash = content_hash,
        createdAt = Instant.fromEpochMilliseconds(created_at)
    )
}
