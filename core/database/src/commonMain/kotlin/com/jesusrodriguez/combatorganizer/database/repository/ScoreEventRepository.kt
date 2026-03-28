package com.jesusrodriguez.combatorganizer.database.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.jesusrodriguez.combatorganizer.core.domain.model.ScoreEvent
import com.jesusrodriguez.combatorganizer.core.domain.model.ScoreEventType
import com.jesusrodriguez.combatorganizer.database.util.*
import com.jesusrodriguez.combatorganizer.db.CombatBracketDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class ScoreEventRepository(
    private val database: CombatBracketDatabase
) {
    private val queries = database.scoreEventQueries

    fun observeByMatch(matchId: String): Flow<List<ScoreEvent>> =
        queries.getByMatch(matchId)
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { list -> list.map { it.toDomain() } }

    fun observeActiveByMatch(matchId: String): Flow<List<ScoreEvent>> =
        queries.getActiveByMatch(matchId)
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { list -> list.map { it.toDomain() } }

    suspend fun getLastEvent(matchId: String): Result<ScoreEvent?> =
        withContext(Dispatchers.IO) {
            runCatching {
                queries.getLastEvent(matchId).executeAsOneOrNull()?.toDomain()
            }
        }

    suspend fun insert(event: ScoreEvent): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            queries.insert(
                id = event.id,
                match_id = event.matchId,
                athlete_id = event.athleteId,
                event_type = event.eventType.name,
                points = event.points.toLong(),
                scoring_action = event.scoringAction,
                penalty_number = event.penaltyNumber?.toLong(),
                penalty_consequence = event.penaltyConsequence?.name,
                undone_event_id = event.undoneEventId,
                match_time_remaining_ms = event.matchTimeRemainingMs,
                timestamp = event.timestamp,
                is_active = if (event.isActive) 1L else 0L
            )
        }
    }

    @OptIn(ExperimentalUuidApi::class)
    suspend fun undoLastEvent(matchId: String): Result<ScoreEvent?> =
        withContext(Dispatchers.IO) {
            runCatching {
                val lastEvent = queries.getLastEvent(matchId).executeAsOneOrNull()
                    ?: return@runCatching null

                database.transaction {
                    queries.markUndone(lastEvent.id)

                    queries.insert(
                        id = Uuid.random().toString(),
                        match_id = matchId,
                        athlete_id = lastEvent.athlete_id,
                        event_type = ScoreEventType.UNDO.name,
                        points = 0,
                        scoring_action = null,
                        penalty_number = null,
                        penalty_consequence = null,
                        undone_event_id = lastEvent.id,
                        match_time_remaining_ms = lastEvent.match_time_remaining_ms,
                        timestamp = currentTimeMillis(),
                        is_active = 1
                    )
                }

                lastEvent.toDomain()
            }
        }

    suspend fun deleteByMatch(matchId: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching { queries.deleteByMatch(matchId) }
    }
}
