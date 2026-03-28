package com.jesusrodriguez.combatorganizer.core.domain.bracket

import com.jesusrodriguez.combatorganizer.core.domain.model.MatchRecord
import com.jesusrodriguez.combatorganizer.core.domain.model.MatchState
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AdvanceWinnerInBracketTest {

    private class FakeBracketMatchPort : BracketMatchPort {
        val matches = mutableMapOf<String, MatchRecord>()

        override suspend fun getMatchById(matchId: String): MatchRecord? = matches[matchId]

        override suspend fun setRedAthlete(matchId: String, athleteId: String): Result<Unit> {
            matches[matchId] = matches[matchId]!!.copy(redAthleteId = athleteId)
            return Result.success(Unit)
        }

        override suspend fun setBlueAthlete(matchId: String, athleteId: String): Result<Unit> {
            matches[matchId] = matches[matchId]!!.copy(blueAthleteId = athleteId)
            return Result.success(Unit)
        }

        override suspend fun updateMatchState(matchId: String, state: MatchState): Result<Unit> {
            matches[matchId] = matches[matchId]!!.copy(state = state)
            return Result.success(Unit)
        }

        override suspend fun insertMatches(matches: List<MatchRecord>): Result<Unit> {
            matches.forEach { this.matches[it.id] = it }
            return Result.success(Unit)
        }

        override suspend fun deleteMatchesByDivision(divisionId: String): Result<Unit> {
            val toRemove = matches.values.filter { it.divisionId == divisionId }.map { it.id }
            toRemove.forEach { matches.remove(it) }
            return Result.success(Unit)
        }
    }

    /** Create a 4-athlete bracket with empty final (simulating pre-advancement state) */
    private fun createBracketWithEmptyFinal(): FakeBracketMatchPort {
        val port = FakeBracketMatchPort()
        val now = 1000L

        port.matches["semi1"] = MatchRecord(
            id = "semi1", divisionId = "d1", round = 1, matchNumber = 1,
            redAthleteId = "a1", blueAthleteId = "a2", state = MatchState.ENDED,
            nextMatchId = "final", nextMatchSlot = "RED",
            createdAt = now, updatedAt = now
        )
        port.matches["semi2"] = MatchRecord(
            id = "semi2", divisionId = "d1", round = 1, matchNumber = 2,
            redAthleteId = "a3", blueAthleteId = "a4", state = MatchState.ENDED,
            nextMatchId = "final", nextMatchSlot = "BLUE",
            createdAt = now, updatedAt = now
        )
        port.matches["final"] = MatchRecord(
            id = "final", divisionId = "d1", round = 2, matchNumber = 1,
            state = MatchState.PENDING,
            createdAt = now, updatedAt = now
        )

        return port
    }

    /** Create a bracket where the final already has both athletes (ready to play) */
    private fun createBracketWithReadyFinal(): FakeBracketMatchPort {
        val port = createBracketWithEmptyFinal()
        val now = 1000L

        // Override final with both athletes set
        port.matches["final"] = MatchRecord(
            id = "final", divisionId = "d1", round = 2, matchNumber = 1,
            redAthleteId = "a1", blueAthleteId = "a3",
            state = MatchState.ENDED,
            createdAt = now, updatedAt = now
        )

        return port
    }

    @Test
    fun advance_placesWinnerInCorrectSlot_RED() = runTest {
        val port = createBracketWithEmptyFinal()
        val useCase = AdvanceWinnerInBracket(port)

        val result = useCase.advance("semi1", "a1")

        assertIs<AdvancementResult.Advanced>(result.getOrThrow())
        assertEquals("a1", port.matches["final"]!!.redAthleteId)
    }

    @Test
    fun advance_placesWinnerInCorrectSlot_BLUE() = runTest {
        val port = createBracketWithEmptyFinal()
        val useCase = AdvanceWinnerInBracket(port)

        val result = useCase.advance("semi2", "a3")

        assertIs<AdvancementResult.Advanced>(result.getOrThrow())
        assertEquals("a3", port.matches["final"]!!.blueAthleteId)
    }

    @Test
    fun advance_bothSemisComplete_finalBecomesReady() = runTest {
        val port = createBracketWithEmptyFinal()
        val useCase = AdvanceWinnerInBracket(port)

        useCase.advance("semi1", "a1")
        useCase.advance("semi2", "a3")

        assertEquals(MatchState.READY, port.matches["final"]!!.state)
    }

    @Test
    fun advance_onlyOneSemiComplete_finalStaysPending() = runTest {
        val port = createBracketWithEmptyFinal()
        val useCase = AdvanceWinnerInBracket(port)

        useCase.advance("semi1", "a1")

        assertEquals(MatchState.PENDING, port.matches["final"]!!.state)
    }

    @Test
    fun advance_finalMatch_returnsTournamentComplete() = runTest {
        val port = createBracketWithReadyFinal()
        val useCase = AdvanceWinnerInBracket(port)

        val result = useCase.advance("final", "a1")

        assertIs<AdvancementResult.TournamentComplete>(result.getOrThrow())
        assertEquals("a1", (result.getOrThrow() as AdvancementResult.TournamentComplete).winnerId)
    }

    @Test
    fun advance_nullWinner_returnsRefereeDecisionNeeded() = runTest {
        val port = createBracketWithEmptyFinal()
        val useCase = AdvanceWinnerInBracket(port)

        val result = useCase.advance("semi1", null)

        assertIs<AdvancementResult.RefereeDecisionNeeded>(result.getOrThrow())
    }

    @Test
    fun advance_nonExistentMatch_returnsFailure() = runTest {
        val port = createBracketWithEmptyFinal()
        val useCase = AdvanceWinnerInBracket(port)

        val result = useCase.advance("nonexistent", "a1")

        assertTrue(result.isFailure)
    }

    @Test
    fun advance_invalidWinner_returnsFailure() = runTest {
        val port = createBracketWithEmptyFinal()
        val useCase = AdvanceWinnerInBracket(port)

        val result = useCase.advance("semi1", "not-in-match")

        assertTrue(result.isFailure)
    }
}
