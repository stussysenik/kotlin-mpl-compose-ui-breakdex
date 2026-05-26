package com.breakdex.data.dao

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import app.cash.sqldelight.coroutines.mapToList
import com.breakdex.db.BreakdexDbQueries
import com.breakdex.domain.model.MoveNoteEntry
import com.breakdex.domain.model.ProvenanceEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.Instant

class ProvenanceEventsDao(private val q: BreakdexDbQueries) : BreakdexDao() {

    fun getAll(): Flow<List<ProvenanceEvent>> =
        q.getAllProvenanceEvents().asFlow().mapToList(io).map { list ->
            list.map { it.toProvenanceEvent() }
        }

    fun getById(id: String): Flow<ProvenanceEvent?> =
        q.getProvenanceEventById(id).asFlow().mapToOneOrNull(io).map { it?.toProvenanceEvent() }

    fun getByEntity(entityType: String, entityId: String): Flow<List<ProvenanceEvent>> =
        q.getEventsByEntity(entityType, entityId).asFlow().mapToList(io).map { list ->
            list.map { it.toProvenanceEvent() }
        }

    fun getRecent(limit: Int = 100): Flow<List<ProvenanceEvent>> =
        q.getRecentEvents(limit.toLong()).asFlow().mapToList(io).map { list ->
            list.map { it.toProvenanceEvent() }
        }

    suspend fun insert(event: ProvenanceEvent) = withContext(io) {
        q.insertProvenanceEvent(event.id, event.entityType, event.entityId,
            event.eventType, event.timestamp.toEpochMilliseconds(), event.metadata)
    }

    suspend fun pruneBefore(timestampMillis: Long) = withContext(io) {
        q.pruneEvents(timestampMillis)
    }

    suspend fun delete(id: String) = withContext(io) { q.deleteProvenanceEvent(id) }

    private fun com.breakdex.db.Provenance_events.toProvenanceEvent() = ProvenanceEvent(
        id = id, entityType = entity_type, entityId = entity_id,
        eventType = event_type,
        timestamp = Instant.fromEpochMilliseconds(timestamp),
        metadata = metadata
    )
}

class MoveNoteEntriesDao(private val q: BreakdexDbQueries) : BreakdexDao() {

    fun getAll(): Flow<List<MoveNoteEntry>> =
        q.getAllMoveNoteEntries().asFlow().mapToList(io).map { list ->
            list.map { it.toMoveNoteEntry() }
        }

    fun getById(id: String): Flow<MoveNoteEntry?> =
        q.getMoveNoteEntryById(id).asFlow().mapToOneOrNull(io).map { it?.toMoveNoteEntry() }

    fun getByMove(moveId: String): Flow<List<MoveNoteEntry>> =
        q.getNotesByMove(moveId).asFlow().mapToList(io).map { list ->
            list.map { it.toMoveNoteEntry() }
        }

    suspend fun insert(entry: MoveNoteEntry) = withContext(io) {
        q.insertMoveNoteEntry(entry.id, entry.moveId, entry.body,
            entry.createdAt.toEpochMilliseconds())
    }

    suspend fun delete(id: String) = withContext(io) { q.deleteMoveNoteEntry(id) }

    suspend fun deleteByMove(moveId: String) = withContext(io) {
        q.deleteNotesByMove(moveId)
    }

    private fun com.breakdex.db.Move_note_entries.toMoveNoteEntry() = MoveNoteEntry(
        id = id, moveId = move_id, body = body,
        createdAt = Instant.fromEpochMilliseconds(created_at)
    )
}
