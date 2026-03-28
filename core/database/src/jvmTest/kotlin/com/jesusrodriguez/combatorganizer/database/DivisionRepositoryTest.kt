package com.jesusrodriguez.combatorganizer.database

import com.jesusrodriguez.combatorganizer.core.domain.model.*
import com.jesusrodriguez.combatorganizer.database.repository.AthleteRepository
import com.jesusrodriguez.combatorganizer.database.repository.DivisionRepository
import com.jesusrodriguez.combatorganizer.database.repository.TournamentRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class DivisionRepositoryTest {

    private data class TestRepos(
        val tournament: TournamentRepository,
        val athlete: AthleteRepository,
        val division: DivisionRepository
    )

    private fun createRepos(): TestRepos {
        val db = createTestDatabase()
        return TestRepos(
            tournament = TournamentRepository(db),
            athlete = AthleteRepository(db),
            division = DivisionRepository(db)
        )
    }

    private suspend fun TestRepos.seedTournament() {
        tournament.insert(Tournament(
            id = "t1", name = "Test", date = "2026-04-01",
            createdAt = 1000L, updatedAt = 1000L
        ))
    }

    private suspend fun TestRepos.seedDivision(id: String = "d1") {
        division.insert(Division(
            id = id, tournamentId = "t1", name = "Adult Blue Male -76kg",
            bracketType = BracketType.SINGLE_ELIMINATION,
            createdAt = 1000L, updatedAt = 1000L
        ))
    }

    private suspend fun TestRepos.seedAthlete(id: String, name: String) {
        athlete.insert(Athlete(
            id = id, firstName = name, lastName = "Test",
            club = "Academy", weightKg = 75.0, beltRank = BeltRank.BLUE,
            gender = Gender.MALE, createdAt = 1000L, updatedAt = 1000L
        ))
    }

    @Test
    fun addAthleteAndCheckIn() = runTest {
        val repos = createRepos()
        repos.seedTournament()
        repos.seedDivision()
        repos.seedAthlete("a1", "John")

        repos.division.addAthlete("d1", "a1")

        val ready = repos.division.isReadyForBracket("d1").getOrNull()
        assertFalse(ready ?: true)

        repos.division.checkInAthlete("d1", "a1")

        val readyAfter = repos.division.isReadyForBracket("d1").getOrNull()
        assertTrue(readyAfter ?: false)
    }

    @Test
    fun undoCheckIn() = runTest {
        val repos = createRepos()
        repos.seedTournament()
        repos.seedDivision()
        repos.seedAthlete("a1", "John")

        repos.division.addAthlete("d1", "a1")
        repos.division.checkInAthlete("d1", "a1")
        repos.division.undoCheckIn("d1", "a1")

        val ready = repos.division.isReadyForBracket("d1").getOrNull()
        assertFalse(ready ?: true)
    }

    @Test
    fun divisionReadinessCountsCorrectly() = runTest {
        val repos = createRepos()
        repos.seedTournament()
        repos.seedDivision()
        repos.seedAthlete("a1", "John")
        repos.seedAthlete("a2", "Jane")
        repos.seedAthlete("a3", "Bob")

        repos.division.addAthlete("d1", "a1")
        repos.division.addAthlete("d1", "a2")
        repos.division.addAthlete("d1", "a3")

        repos.division.checkInAthlete("d1", "a1")
        repos.division.checkInAthlete("d1", "a2")
        repos.division.recordWeighIn("d1", "a1", 75.5, WeighInStatus.PASSED)
        repos.division.updatePaymentStatus("d1", "a1", PaymentStatus.PAID)

        val readiness = repos.division.getDivisionReadiness("d1").getOrNull()
        assertNotNull(readiness)
        assertEquals(3, readiness.totalAthletes)
        assertEquals(2, readiness.checkedInCount)
        assertEquals(1, readiness.weighInPassedCount)
        assertEquals(1, readiness.paidCount)
        assertFalse(readiness.isReadyForBracket)
    }

    @Test
    fun readinessGatesOnCheckInOnly() = runTest {
        val repos = createRepos()
        repos.seedTournament()
        repos.seedDivision()
        repos.seedAthlete("a1", "John")

        repos.division.addAthlete("d1", "a1")
        repos.division.recordWeighIn("d1", "a1", 75.5, WeighInStatus.FAILED)
        repos.division.checkInAthlete("d1", "a1")

        // D-021: check-in gates bracket, NOT weigh-in
        val ready = repos.division.isReadyForBracket("d1").getOrNull()
        assertTrue(ready ?: false)
    }

    @Test
    fun emptyDivisionIsNotReady() = runTest {
        val repos = createRepos()
        repos.seedTournament()
        repos.seedDivision()

        val ready = repos.division.isReadyForBracket("d1").getOrNull()
        assertFalse(ready ?: true)
    }
}
