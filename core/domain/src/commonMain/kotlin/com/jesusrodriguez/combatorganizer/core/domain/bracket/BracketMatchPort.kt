package com.jesusrodriguez.combatorganizer.core.domain.bracket

import com.jesusrodriguez.combatorganizer.core.domain.model.MatchRecord
import com.jesusrodriguez.combatorganizer.core.domain.model.MatchState

/**
 * Port interface for bracket match operations.
 * Defined in the domain layer so bracket use cases don't depend on database.
 * Implemented by the database layer's MatchRepository adapter.
 */
interface BracketMatchPort {
    suspend fun getMatchById(matchId: String): MatchRecord?
    suspend fun setRedAthlete(matchId: String, athleteId: String): Result<Unit>
    suspend fun setBlueAthlete(matchId: String, athleteId: String): Result<Unit>
    suspend fun updateMatchState(matchId: String, state: MatchState): Result<Unit>
    suspend fun insertMatches(matches: List<MatchRecord>): Result<Unit>
    suspend fun deleteMatchesByDivision(divisionId: String): Result<Unit>
}
