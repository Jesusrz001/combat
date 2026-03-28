package com.jesusrodriguez.combatorganizer.database.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.jesusrodriguez.combatorganizer.core.domain.model.MatchConfig
import com.jesusrodriguez.combatorganizer.database.util.*
import com.jesusrodriguez.combatorganizer.db.CombatBracketDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString

class MatchConfigRepository(
    private val database: CombatBracketDatabase
) {
    private val queries = database.matchConfigQueries

    fun observeById(id: String): Flow<MatchConfig?> =
        queries.getById(id)
            .asFlow()
            .mapToOneOrNull(Dispatchers.IO)
            .map { it?.toDomain() }

    fun observeByMatch(matchId: String): Flow<MatchConfig?> =
        queries.getByMatch(matchId)
            .asFlow()
            .mapToOneOrNull(Dispatchers.IO)
            .map { it?.toDomain() }

    suspend fun getById(id: String): Result<MatchConfig?> = withContext(Dispatchers.IO) {
        runCatching { queries.getById(id).executeAsOneOrNull()?.toDomain() }
    }

    suspend fun getByMatch(matchId: String): Result<MatchConfig?> = withContext(Dispatchers.IO) {
        runCatching { queries.getByMatch(matchId).executeAsOneOrNull()?.toDomain() }
    }

    suspend fun insert(config: MatchConfig): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val now = currentTimeMillis()
            queries.insert(
                id = config.id,
                match_id = config.matchId,
                duration_seconds = config.durationSeconds.toLong(),
                overtime_seconds = config.overtimeSeconds.toLong(),
                rounds = config.rounds.toLong(),
                point_definitions_override = config.pointDefinitionsOverride?.let { dbJson.encodeToString(it) },
                tiebreaker_chain_override = config.tiebreakerChainOverride?.let { dbJson.encodeToString(it) },
                penalty_escalation_override = config.penaltyEscalationOverride?.let { dbJson.encodeToString(it) },
                uses_advantages = if (config.usesAdvantages) 1L else 0L,
                uses_penalties = if (config.usesPenalties) 1L else 0L,
                allow_scoring_while_paused = if (config.allowScoringWhilePaused) 1L else 0L,
                hold_time_required = if (config.holdTimeRequired) 1L else 0L,
                default_hold_time_seconds = config.defaultHoldTimeSeconds?.toLong(),
                source_rule_set_id = config.sourceRuleSetId,
                is_custom = if (config.isCustom) 1L else 0L,
                created_at = now,
                updated_at = now
            )
        }
    }

    suspend fun update(config: MatchConfig): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            queries.update(
                duration_seconds = config.durationSeconds.toLong(),
                overtime_seconds = config.overtimeSeconds.toLong(),
                rounds = config.rounds.toLong(),
                point_definitions_override = config.pointDefinitionsOverride?.let { dbJson.encodeToString(it) },
                tiebreaker_chain_override = config.tiebreakerChainOverride?.let { dbJson.encodeToString(it) },
                penalty_escalation_override = config.penaltyEscalationOverride?.let { dbJson.encodeToString(it) },
                uses_advantages = if (config.usesAdvantages) 1L else 0L,
                uses_penalties = if (config.usesPenalties) 1L else 0L,
                allow_scoring_while_paused = if (config.allowScoringWhilePaused) 1L else 0L,
                hold_time_required = if (config.holdTimeRequired) 1L else 0L,
                default_hold_time_seconds = config.defaultHoldTimeSeconds?.toLong(),
                source_rule_set_id = config.sourceRuleSetId,
                is_custom = if (config.isCustom) 1L else 0L,
                updated_at = currentTimeMillis(),
                id = config.id
            )
        }
    }

    suspend fun delete(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching { queries.deleteById(id) }
    }

    suspend fun deleteByMatch(matchId: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching { queries.deleteByMatch(matchId) }
    }
}
