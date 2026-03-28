package com.jesusrodriguez.combatorganizer.database

import app.cash.turbine.test
import com.jesusrodriguez.combatorganizer.core.domain.model.*
import com.jesusrodriguez.combatorganizer.database.repository.*
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class MatchRepositoryTest {

    private data class TestRepos(
        val tournament: TournamentRepository,
        val athlete: AthleteRepository,
        val division: DivisionRepository,
        val match: MatchRepository
    )

    private fun createRepos(): TestRepos {
        val db = createTestDatabase()
        return TestRepos(
            tournament = TournamentRepository(db),
            athlete = AthleteRepository(db),
            division = DivisionRepository(db),
            match = MatchRepository(db)
        )
    }

    private suspend fun TestRepos.seedBase() {
        tournament.insert(Tournament(id = "t1", name = "Test", date = "2026-04-01", createdAt = 1000L, updatedAt = 1000L))
        division.insert(Division(id = "d1", tournamentId = "t1", name = "Div", createdAt = 1000L, updatedAt = 1000L))
        athlete.insert(Athlete(id = "a1", firstName = "Red", lastName = "Fighter", createdAt = 1000L, updatedAt = 1000L))
        athlete.insert(Athlete(id = "a2", firstName = "Blue", lastName = "Fighter", createdAt = 1000L, updatedAt = 1000L))
        athlete.insert(Athlete(id = "a3", firstName = "Third", lastName = "Fighter", createdAt = 1000L, updatedAt = 1000L))
    }

    @Test
    fun batchInsertMatches() = runTest {
        val repos = createRepos()
        repos.seedBase()

        val matches = listOf(
            MatchRecord(id = "m1", divisionId = "d1", round = 1, matchNumber = 1,
                redAthleteId = "a1", blueAthleteId = "a2", state = MatchState.PENDING,
                nextMatchId = "m2", nextMatchSlot = "RED",
                createdAt = 1000L, updatedAt = 1000L),
            MatchRecord(id = "m2", divisionId = "d1", round = 2, matchNumber = 1,
                state = MatchState.PENDING,
                createdAt = 1000L, updatedAt = 1000L)
        )

        val result = repos.match.insertAll(matches)
        assertTrue(result.isSuccess)

        repos.match.observeByDivision("d1").test {
            assertEquals(2, awaitItem().size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun updateScore() = runTest {
        val repos = createRepos()
        repos.seedBase()
        repos.match.insertAll(listOf(
            MatchRecord(id = "m1", divisionId = "d1", round = 1, matchNumber = 1,
                redAthleteId = "a1", blueAthleteId = "a2", state = MatchState.RUNNING,
                createdAt = 1000L, updatedAt = 1000L)
        ))

        repos.match.updateScore("m1", redScore = 4, blueScore = 2,
            redAdvantages = 1, blueAdvantages = 0, redPenalties = 0, bluePenalties = 1)

        repos.match.observeById("m1").test {
            val match = awaitItem()
            assertNotNull(match)
            assertEquals(4, match.redScore)
            assertEquals(2, match.blueScore)
            assertEquals(1, match.redAdvantages)
            assertEquals(1, match.bluePenalties)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun recordResultAdvancesWinner() = runTest {
        val repos = createRepos()
        repos.seedBase()

        repos.match.insertAll(listOf(
            MatchRecord(id = "m1", divisionId = "d1", round = 1, matchNumber = 1,
                redAthleteId = "a1", blueAthleteId = "a2", state = MatchState.RUNNING,
                nextMatchId = "m2", nextMatchSlot = "RED",
                createdAt = 1000L, updatedAt = 1000L),
            MatchRecord(id = "m2", divisionId = "d1", round = 2, matchNumber = 1,
                state = MatchState.PENDING,
                createdAt = 1000L, updatedAt = 1000L)
        ))

        repos.match.recordResult("m1", winnerId = "a1", winMethod = WinMethod.SUBMISSION, timeRemainingMs = 120000)

        // Verify m1 ended
        repos.match.observeById("m1").test {
            val m1 = awaitItem()
            assertNotNull(m1)
            assertEquals(MatchState.ENDED, m1.state)
            assertEquals("a1", m1.winnerId)
            assertEquals(WinMethod.SUBMISSION, m1.winMethod)
            cancelAndIgnoreRemainingEvents()
        }

        // Verify winner advanced to m2 red slot
        repos.match.observeById("m2").test {
            val m2 = awaitItem()
            assertNotNull(m2)
            assertEquals("a1", m2.redAthleteId)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun recordResultFinalMatchNoNextMatch() = runTest {
        val repos = createRepos()
        repos.seedBase()

        repos.match.insertAll(listOf(
            MatchRecord(id = "m1", divisionId = "d1", round = 1, matchNumber = 1,
                redAthleteId = "a1", blueAthleteId = "a2", state = MatchState.RUNNING,
                createdAt = 1000L, updatedAt = 1000L)
        ))

        // Should not crash when there's no next match
        val result = repos.match.recordResult("m1", winnerId = "a1",
            winMethod = WinMethod.POINTS, timeRemainingMs = 0)
        assertTrue(result.isSuccess)
    }

    @Test
    fun fightCardOrdering() = runTest {
        val repos = createRepos()
        repos.seedBase()

        repos.match.insertAll(listOf(
            MatchRecord(id = "m1", divisionId = "d1", round = 1, matchNumber = 1,
                redAthleteId = "a1", blueAthleteId = "a2", fightCardOrder = 2,
                state = MatchState.PENDING, createdAt = 1000L, updatedAt = 1000L),
            MatchRecord(id = "m2", divisionId = "d1", round = 1, matchNumber = 2,
                redAthleteId = "a2", blueAthleteId = "a3", fightCardOrder = 1,
                state = MatchState.PENDING, createdAt = 1000L, updatedAt = 1000L)
        ))

        repos.match.observeFightCard("d1").test {
            val card = awaitItem()
            assertEquals(2, card.size)
            // Should be ordered by fight_card_order
            assertEquals("m2", card[0].match.id)
            assertEquals("m1", card[1].match.id)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
