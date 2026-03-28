package com.jesusrodriguez.combatorganizer.database.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.jesusrodriguez.combatorganizer.core.domain.model.FightCardMatch
import com.jesusrodriguez.combatorganizer.core.domain.model.MatchState
import com.jesusrodriguez.combatorganizer.core.domain.model.WinMethod
import com.jesusrodriguez.combatorganizer.database.util.*
import com.jesusrodriguez.combatorganizer.db.CombatBracketDatabase
import com.jesusrodriguez.combatorganizer.core.domain.model.MatchRecord as DomainMatchRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class MatchRepository(
    private val database: CombatBracketDatabase
) {
    private val queries = database.matchRecordQueries

    fun observeByDivision(divisionId: String): Flow<List<DomainMatchRecord>> =
        queries.getByDivision(divisionId)
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { list -> list.map { it.toDomain() } }

    fun observeById(id: String): Flow<DomainMatchRecord?> =
        queries.getById(id)
            .asFlow()
            .mapToOneOrNull(Dispatchers.IO)
            .map { it?.toDomain() }

    fun observeFightCard(divisionId: String): Flow<List<FightCardMatch>> =
        queries.getFightCard(divisionId)
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { list -> list.map { it.toFightCardMatch() } }

    suspend fun getNextFightCardMatch(divisionId: String): Result<DomainMatchRecord?> =
        withContext(Dispatchers.IO) {
            runCatching {
                queries.getNextFightCardMatch(divisionId).executeAsOneOrNull()?.toDomain()
            }
        }

    suspend fun insertAll(matches: List<DomainMatchRecord>): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            database.transaction {
                matches.forEach { match ->
                    queries.insert(
                        id = match.id,
                        division_id = match.divisionId,
                        round = match.round.toLong(),
                        match_number = match.matchNumber.toLong(),
                        bracket_position = match.bracketPosition,
                        red_athlete_id = match.redAthleteId,
                        blue_athlete_id = match.blueAthleteId,
                        state = match.state.name,
                        red_score = match.redScore.toLong(),
                        blue_score = match.blueScore.toLong(),
                        red_advantages = match.redAdvantages.toLong(),
                        blue_advantages = match.blueAdvantages.toLong(),
                        red_penalties = match.redPenalties.toLong(),
                        blue_penalties = match.bluePenalties.toLong(),
                        winner_id = match.winnerId,
                        win_method = match.winMethod?.name,
                        fight_card_order = match.fightCardOrder?.toLong(),
                        mat_number = match.matNumber?.toLong(),
                        match_config_id = match.matchConfigId,
                        rule_set_id = match.ruleSetId,
                        time_remaining_ms = match.timeRemainingMs,
                        next_match_id = match.nextMatchId,
                        next_match_slot = match.nextMatchSlot,
                        loser_next_match_id = match.loserNextMatchId,
                        loser_next_match_slot = match.loserNextMatchSlot,
                        started_at = match.startedAt,
                        ended_at = match.endedAt,
                        created_at = match.createdAt,
                        updated_at = match.updatedAt
                    )
                }
            }
        }
    }

    suspend fun updateScore(
        matchId: String,
        redScore: Int,
        blueScore: Int,
        redAdvantages: Int,
        blueAdvantages: Int,
        redPenalties: Int,
        bluePenalties: Int
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            queries.updateScore(
                red_score = redScore.toLong(),
                blue_score = blueScore.toLong(),
                red_advantages = redAdvantages.toLong(),
                blue_advantages = blueAdvantages.toLong(),
                red_penalties = redPenalties.toLong(),
                blue_penalties = bluePenalties.toLong(),
                updated_at = currentTimeMillis(),
                id = matchId
            )
        }
    }

    suspend fun recordResult(
        matchId: String,
        winnerId: String?,
        winMethod: WinMethod,
        timeRemainingMs: Long?
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val now = currentTimeMillis()
            database.transaction {
                queries.updateResult(
                    winner_id = winnerId,
                    win_method = winMethod.name,
                    time_remaining_ms = timeRemainingMs,
                    ended_at = now,
                    updated_at = now,
                    id = matchId
                )

                val match = queries.getById(matchId).executeAsOneOrNull()
                if (match != null && winnerId != null && match.next_match_id != null) {
                    val nextId = match.next_match_id
                    when (match.next_match_slot) {
                        "RED" -> queries.setRedAthlete(winnerId, now, nextId)
                        "BLUE" -> queries.setBlueAthlete(winnerId, now, nextId)
                        else -> {}
                    }
                }

                if (match != null && winnerId != null) {
                    val loserId = when (winnerId) {
                        match.red_athlete_id -> match.blue_athlete_id
                        match.blue_athlete_id -> match.red_athlete_id
                        else -> null
                    }
                    if (loserId != null && match.loser_next_match_id != null) {
                        val loserNextId = match.loser_next_match_id
                        when (match.loser_next_match_slot) {
                            "RED" -> queries.setRedAthlete(loserId, now, loserNextId)
                            "BLUE" -> queries.setBlueAthlete(loserId, now, loserNextId)
                            else -> {}
                        }
                    }
                }
            }
        }
    }

    suspend fun getById(id: String): DomainMatchRecord? = withContext(Dispatchers.IO) {
        queries.getById(id).executeAsOneOrNull()?.toDomain()
    }

    suspend fun setRedAthlete(matchId: String, athleteId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                queries.setRedAthlete(athleteId, currentTimeMillis(), matchId)
            }
        }

    suspend fun setBlueAthlete(matchId: String, athleteId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                queries.setBlueAthlete(athleteId, currentTimeMillis(), matchId)
            }
        }

    suspend fun updateState(matchId: String, state: MatchState): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                queries.updateState(state.name, currentTimeMillis(), matchId)
            }
        }

    suspend fun delete(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching { queries.deleteById(id) }
    }

    suspend fun deleteByDivision(divisionId: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching { queries.deleteByDivision(divisionId) }
    }
}
