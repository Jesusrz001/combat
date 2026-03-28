package com.jesusrodriguez.combatorganizer.database.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.jesusrodriguez.combatorganizer.core.domain.model.RuleSet
import com.jesusrodriguez.combatorganizer.database.util.*
import com.jesusrodriguez.combatorganizer.db.CombatBracketDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString

class RuleSetRepository(
    private val database: CombatBracketDatabase
) {
    private val queries = database.ruleSetQueries

    fun observeAll(): Flow<List<RuleSet>> =
        queries.selectAll()
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { list -> list.map { it.toDomain() } }

    suspend fun getById(id: String): Result<RuleSet?> = withContext(Dispatchers.IO) {
        runCatching { queries.getById(id).executeAsOneOrNull()?.toDomain() }
    }

    suspend fun getDefaultForSport(sportType: String): Result<RuleSet?> =
        withContext(Dispatchers.IO) {
            runCatching {
                queries.getDefaultForSport(sportType).executeAsOneOrNull()?.toDomain()
            }
        }

    suspend fun insert(ruleSet: RuleSet): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val now = currentTimeMillis()
            queries.insert(
                id = ruleSet.id,
                name = ruleSet.name,
                sport_type = ruleSet.sportType,
                federation = ruleSet.federation,
                match_duration_seconds = ruleSet.matchDurationSeconds.toLong(),
                rounds = ruleSet.rounds.toLong(),
                point_definitions = dbJson.encodeToString(ruleSet.pointDefinitions),
                tiebreaker_chain = dbJson.encodeToString(ruleSet.tiebreakerChain),
                penalty_escalation = dbJson.encodeToString(ruleSet.penaltyEscalation),
                win_conditions = dbJson.encodeToString(ruleSet.winConditions),
                uses_advantages = if (ruleSet.usesAdvantages) 1L else 0L,
                uses_penalties = if (ruleSet.usesPenalties) 1L else 0L,
                hold_time_required = if (ruleSet.holdTimeRequired) 1L else 0L,
                default_hold_time_seconds = ruleSet.defaultHoldTimeSeconds?.toLong(),
                has_overtime = if (ruleSet.hasOvertime) 1L else 0L,
                overtime_duration_seconds = ruleSet.overtimeDurationSeconds.toLong(),
                referee_decision_panel_size = ruleSet.refereeDecisionPanelSize.toLong(),
                allow_scoring_while_paused = if (ruleSet.allowScoringWhilePaused) 1L else 0L,
                is_default = if (ruleSet.isDefault) 1L else 0L,
                created_at = now,
                updated_at = now
            )
        }
    }

    suspend fun update(ruleSet: RuleSet): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            queries.update(
                name = ruleSet.name,
                sport_type = ruleSet.sportType,
                federation = ruleSet.federation,
                match_duration_seconds = ruleSet.matchDurationSeconds.toLong(),
                rounds = ruleSet.rounds.toLong(),
                point_definitions = dbJson.encodeToString(ruleSet.pointDefinitions),
                tiebreaker_chain = dbJson.encodeToString(ruleSet.tiebreakerChain),
                penalty_escalation = dbJson.encodeToString(ruleSet.penaltyEscalation),
                win_conditions = dbJson.encodeToString(ruleSet.winConditions),
                uses_advantages = if (ruleSet.usesAdvantages) 1L else 0L,
                uses_penalties = if (ruleSet.usesPenalties) 1L else 0L,
                hold_time_required = if (ruleSet.holdTimeRequired) 1L else 0L,
                default_hold_time_seconds = ruleSet.defaultHoldTimeSeconds?.toLong(),
                has_overtime = if (ruleSet.hasOvertime) 1L else 0L,
                overtime_duration_seconds = ruleSet.overtimeDurationSeconds.toLong(),
                referee_decision_panel_size = ruleSet.refereeDecisionPanelSize.toLong(),
                allow_scoring_while_paused = if (ruleSet.allowScoringWhilePaused) 1L else 0L,
                is_default = if (ruleSet.isDefault) 1L else 0L,
                updated_at = currentTimeMillis(),
                id = ruleSet.id
            )
        }
    }

    suspend fun delete(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching { queries.deleteById(id) }
    }
}
