package com.jesusrodriguez.combatorganizer.database

import app.cash.turbine.test
import com.jesusrodriguez.combatorganizer.core.domain.model.*
import com.jesusrodriguez.combatorganizer.database.repository.*
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ScoreEventRepositoryTest {

    private data class TestRepos(
        val tournament: TournamentRepository,
        val athlete: AthleteRepository,
        val division: DivisionRepository,
        val match: MatchRepository,
        val scoreEvent: ScoreEventRepository
    )

    private fun createRepos(): TestRepos {
        val db = createTestDatabase()
        return TestRepos(
            tournament = TournamentRepository(db),
            athlete = AthleteRepository(db),
            division = DivisionRepository(db),
            match = MatchRepository(db),
            scoreEvent = ScoreEventRepository(db)
        )
    }

    private suspend fun TestRepos.seedMatchSetup(): String {
        tournament.insert(Tournament(id = "t1", name = "Test", date = "2026-04-01", createdAt = 1000L, updatedAt = 1000L))
        division.insert(Division(id = "d1", tournamentId = "t1", name = "Div", createdAt = 1000L, updatedAt = 1000L))
        athlete.insert(Athlete(id = "red", firstName = "Red", lastName = "Fighter", createdAt = 1000L, updatedAt = 1000L))
        athlete.insert(Athlete(id = "blue", firstName = "Blue", lastName = "Fighter", createdAt = 1000L, updatedAt = 1000L))

        val matchRecord = MatchRecord(
            id = "m1", divisionId = "d1", round = 1, matchNumber = 1,
            redAthleteId = "red", blueAthleteId = "blue", state = MatchState.RUNNING,
            createdAt = 1000L, updatedAt = 1000L
        )
        match.insertAll(listOf(matchRecord))
        return "m1"
    }

    @Test
    fun insertAndObserveEvents() = runTest {
        val repos = createRepos()
        val matchId = repos.seedMatchSetup()

        val event = ScoreEvent(
            id = "e1", matchId = matchId, athleteId = "red",
            eventType = ScoreEventType.POINT, points = 2,
            scoringAction = "TAKEDOWN", timestamp = 1000L
        )
        repos.scoreEvent.insert(event)

        repos.scoreEvent.observeActiveByMatch(matchId).test {
            val events = awaitItem()
            assertEquals(1, events.size)
            assertEquals("TAKEDOWN", events[0].scoringAction)
            assertEquals(2, events[0].points)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun undoLastEvent() = runTest {
        val repos = createRepos()
        val matchId = repos.seedMatchSetup()

        repos.scoreEvent.insert(ScoreEvent(
            id = "e1", matchId = matchId, athleteId = "red",
            eventType = ScoreEventType.POINT, points = 2,
            scoringAction = "TAKEDOWN", timestamp = 1000L
        ))
        repos.scoreEvent.insert(ScoreEvent(
            id = "e2", matchId = matchId, athleteId = "blue",
            eventType = ScoreEventType.POINT, points = 3,
            scoringAction = "GUARD_PASS", timestamp = 2000L
        ))

        val undone = repos.scoreEvent.undoLastEvent(matchId).getOrNull()
        assertNotNull(undone)
        assertEquals("e2", undone.id)
        assertEquals("GUARD_PASS", undone.scoringAction)

        // Verify only e1 remains active
        repos.scoreEvent.observeActiveByMatch(matchId).test {
            val events = awaitItem()
            assertEquals(1, events.size)
            assertEquals("e1", events[0].id)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun undoOnEmptyReturnsNull() = runTest {
        val repos = createRepos()
        val matchId = repos.seedMatchSetup()

        val result = repos.scoreEvent.undoLastEvent(matchId).getOrNull()
        assertNull(result)
    }

    @Test
    fun advantageEvent() = runTest {
        val repos = createRepos()
        val matchId = repos.seedMatchSetup()

        repos.scoreEvent.insert(ScoreEvent(
            id = "e1", matchId = matchId, athleteId = "red",
            eventType = ScoreEventType.ADVANTAGE, points = 0,
            timestamp = 1000L
        ))

        val last = repos.scoreEvent.getLastEvent(matchId).getOrNull()
        assertNotNull(last)
        assertEquals(ScoreEventType.ADVANTAGE, last.eventType)
    }

    @Test
    fun penaltyEventWithConsequence() = runTest {
        val repos = createRepos()
        val matchId = repos.seedMatchSetup()

        repos.scoreEvent.insert(ScoreEvent(
            id = "e1", matchId = matchId, athleteId = "blue",
            eventType = ScoreEventType.PENALTY, points = 0,
            penaltyNumber = 2,
            penaltyConsequence = PenaltyConsequence.OPPONENT_ADVANTAGE,
            timestamp = 1000L
        ))

        val last = repos.scoreEvent.getLastEvent(matchId).getOrNull()
        assertNotNull(last)
        assertEquals(PenaltyConsequence.OPPONENT_ADVANTAGE, last.penaltyConsequence)
        assertEquals(2, last.penaltyNumber)
    }
}
