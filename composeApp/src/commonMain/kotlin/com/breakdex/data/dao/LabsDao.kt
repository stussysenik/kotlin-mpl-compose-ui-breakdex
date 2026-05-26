package com.breakdex.data.dao

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import app.cash.sqldelight.coroutines.mapToList
import com.breakdex.db.BreakdexDbQueries
import com.breakdex.domain.model.Lab
import com.breakdex.domain.model.LabEntry
import com.breakdex.domain.model.LabStatus
import com.breakdex.domain.model.LabType
import com.breakdex.domain.model.Milestone
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.Instant

class LabsDao(private val q: BreakdexDbQueries) : BreakdexDao() {

    fun getAll(): Flow<List<Lab>> =
        q.getAllLabs().asFlow().mapToList(io).map { list -> list.map { it.toLab() } }

    fun getById(id: String): Flow<Lab?> =
        q.getLabById(id).asFlow().mapToOneOrNull(io).map { it?.toLab() }

    fun getByType(type: String): Flow<List<Lab>> =
        q.getLabsByType(type).asFlow().mapToList(io).map { list -> list.map { it.toLab() } }

    fun getByStatus(status: String): Flow<List<Lab>> =
        q.getLabsByStatus(status).asFlow().mapToList(io).map { list -> list.map { it.toLab() } }

    suspend fun insert(lab: Lab) = withContext(io) {
        q.insertLab(lab.id, lab.name, lab.labType.dbValue, lab.status.dbValue,
            lab.createdAt.toEpochMilliseconds(), lab.updatedAt.toEpochMilliseconds())
    }

    suspend fun update(lab: Lab) = withContext(io) {
        q.updateLab(lab.name, lab.labType.dbValue, lab.status.dbValue,
            lab.updatedAt.toEpochMilliseconds(), lab.id)
    }

    suspend fun delete(id: String) = withContext(io) {
        q.deleteMilestonesByLab(id)
        q.deleteLabMoves(id)
        q.deleteEntriesByLab(id)
        q.deleteLab(id)
    }

    suspend fun addMove(labId: String, moveId: String, index: Int) = withContext(io) {
        q.insertLabMove(labId, moveId, index.toLong())
    }

    suspend fun removeMove(labId: String, moveId: String) = withContext(io) {
        q.deleteLabMove(labId, moveId)
    }

    suspend fun getMoves(labId: String): List<Long> = withContext(io) {
        q.getLabMoves(labId).executeAsList().map { it.sequence_index }
    }

    fun getEntries(labId: String): Flow<List<LabEntry>> =
        q.getEntriesByLab(labId).asFlow().mapToList(io).map { list ->
            list.map { it.toLabEntry() }
        }

    suspend fun insertEntry(entry: LabEntry) = withContext(io) {
        q.insertLabEntry(entry.id, entry.labId, entry.content, entry.videoPath,
            entry.createdAt.toEpochMilliseconds())
    }

    suspend fun deleteEntry(id: String) = withContext(io) { q.deleteLabEntry(id) }

    fun getMilestones(labId: String): Flow<List<Milestone>> =
        q.getMilestonesByLab(labId).asFlow().mapToList(io).map { list ->
            list.map { it.toMilestone() }
        }

    suspend fun insertMilestone(milestone: Milestone) = withContext(io) {
        q.insertMilestone(milestone.id, milestone.labId, milestone.title,
            milestone.completedAt.toEpochMilliseconds())
    }

    suspend fun deleteMilestone(id: String) = withContext(io) { q.deleteMilestone(id) }

    private fun com.breakdex.db.Labs.toLab() = Lab(
        id = id, name = name,
        labType = LabType.fromString(lab_type),
        status = LabStatus.fromString(status),
        createdAt = Instant.fromEpochMilliseconds(created_at),
        updatedAt = Instant.fromEpochMilliseconds(updated_at)
    )

    private fun com.breakdex.db.Lab_entries.toLabEntry() = LabEntry(
        id = id, labId = lab_id, content = content,
        videoPath = video_path,
        createdAt = Instant.fromEpochMilliseconds(created_at)
    )

    private fun com.breakdex.db.Milestones.toMilestone() = Milestone(
        id = id, labId = lab_id, title = title,
        completedAt = Instant.fromEpochMilliseconds(completed_at ?: 0L)
    )
}
