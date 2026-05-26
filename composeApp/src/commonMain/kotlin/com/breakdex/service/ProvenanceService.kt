package com.breakdex.service

import com.breakdex.data.dao.ProvenanceEventsDao
import com.breakdex.domain.model.ProvenanceEvent
import com.breakdex.domain.model.ProvenanceReport
import com.benasher44.uuid.uuid4
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock

class ProvenanceService(
    private val provenanceDao: ProvenanceEventsDao,
    private val settingsService: SettingsService
) {
    suspend fun append(
        entityType: String,
        entityId: String,
        eventType: String,
        metadata: String? = null
    ) = withContext(Dispatchers.Default) {
        val event = ProvenanceEvent(
            id = uuid4().toString(),
            entityType = entityType,
            entityId = entityId,
            eventType = eventType,
            timestamp = Clock.System.now(),
            metadata = metadata
        )
        provenanceDao.insert(event)
    }

    suspend fun getEventsForEntity(entityType: String, entityId: String): List<ProvenanceEvent> {
        val flow = provenanceDao.getByEntity(entityType, entityId)
        return flow.first()
    }

    suspend fun getRecent(limit: Int = 100): List<ProvenanceEvent> {
        val flow = provenanceDao.getRecent(limit)
        return flow.first()
    }

    suspend fun getReport(): ProvenanceReport {
        val eventsFlow = provenanceDao.getAll()
        val allEvents = withContext(Dispatchers.Default) { eventsFlow.first() }

        val entityCounts = allEvents.groupBy { it.entityType }.mapValues { it.value.size }
        val eventCounts = allEvents.groupBy { it.eventType }.mapValues { it.value.size }
        val oldest = allEvents.minByOrNull { it.timestamp }
        val newest = allEvents.maxByOrNull { it.timestamp }

        return ProvenanceReport(
            totalEvents = allEvents.size,
            earliestEvent = oldest?.timestamp,
            latestEvent = newest?.timestamp,
            eventTypeCounts = eventCounts,
            entityTypeCounts = entityCounts
        )
    }

    suspend fun prune() = withContext(Dispatchers.Default) {
        val retentionDays = settingsService.provenanceRetentionDays.value
        val cutoff = Clock.System.now().toEpochMilliseconds() - (retentionDays.toLong() * 86_400_000L)
        provenanceDao.pruneBefore(cutoff)
    }
}
