package com.breakdex.data.dao

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import app.cash.sqldelight.coroutines.mapToList
import com.breakdex.db.BreakdexDbQueries
import com.breakdex.domain.model.SetItem
import com.breakdex.domain.model.TrainingSet
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.Instant

class SetsDao(private val q: BreakdexDbQueries) : BreakdexDao() {

    fun getAll(): Flow<List<TrainingSet>> =
        q.getAllSets().asFlow().mapToList(io).map { list -> list.map { it.toSet() } }

    fun getById(id: String): Flow<TrainingSet?> =
        q.getSetById(id).asFlow().mapToOneOrNull(io).map { it?.toSet() }

    fun getItems(setId: String): Flow<List<SetItem>> =
        q.getSetItems(setId).asFlow().mapToList(io).map { list ->
            list.map { row ->
                SetItem(
                    id = row.id, setId = row.set_id, itemType = row.item_type,
                    itemId = row.item_id, position = row.position.toInt(),
                    itemName = row.item_name ?: ""
                )
            }
        }

    fun search(query: String): Flow<List<TrainingSet>> =
        q.searchSets(query).asFlow().mapToList(io).map { list -> list.map { it.toSet() } }

    suspend fun insert(set: TrainingSet) = withContext(io) {
        q.insertSet(
            set.id, set.name, set.description, set.learningState, set.moveIds,
            set.createdAt.toEpochMilliseconds(), set.updatedAt.toEpochMilliseconds()
        )
    }

    suspend fun update(set: TrainingSet) = withContext(io) {
        q.updateSet(
            set.name, set.description, set.learningState, set.moveIds,
            set.updatedAt.toEpochMilliseconds(), set.id
        )
    }

    suspend fun delete(id: String) = withContext(io) { q.deleteSet(id) }

    suspend fun clearItems(setId: String) = withContext(io) { q.deleteSetItems(setId) }

    suspend fun addItem(item: SetItem) = withContext(io) {
        q.insertSetItem(item.id, item.setId, item.itemType, item.itemId, item.position.toLong())
    }

    private fun com.breakdex.db.Sets.toSet() = TrainingSet(
        id = id, name = name, description = description,
        learningState = learning_state, moveIds = move_ids,
        createdAt = Instant.fromEpochMilliseconds(created_at),
        updatedAt = Instant.fromEpochMilliseconds(updated_at)
    )
}
