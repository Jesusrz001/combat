package com.jesusrodriguez.combatorganizer.database.repository

import com.jesusrodriguez.combatorganizer.core.domain.bracket.BracketMatchPort
import com.jesusrodriguez.combatorganizer.core.domain.model.MatchRecord
import com.jesusrodriguez.combatorganizer.core.domain.model.MatchState

/**
 * Adapter that implements the domain-level BracketMatchPort
 * by delegating to the concrete MatchRepository.
 */
class BracketMatchAdapter(
    private val matchRepository: MatchRepository
) : BracketMatchPort {

    override suspend fun getMatchById(matchId: String): MatchRecord? =
        matchRepository.getById(matchId)

    override suspend fun setRedAthlete(matchId: String, athleteId: String): Result<Unit> =
        matchRepository.setRedAthlete(matchId, athleteId)

    override suspend fun setBlueAthlete(matchId: String, athleteId: String): Result<Unit> =
        matchRepository.setBlueAthlete(matchId, athleteId)

    override suspend fun updateMatchState(matchId: String, state: MatchState): Result<Unit> =
        matchRepository.updateState(matchId, state)

    override suspend fun insertMatches(matches: List<MatchRecord>): Result<Unit> =
        matchRepository.insertAll(matches)

    override suspend fun deleteMatchesByDivision(divisionId: String): Result<Unit> =
        matchRepository.deleteByDivision(divisionId)
}
