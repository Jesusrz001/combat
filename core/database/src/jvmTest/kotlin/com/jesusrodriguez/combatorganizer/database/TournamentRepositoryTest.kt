package com.jesusrodriguez.combatorganizer.database

import app.cash.turbine.test
import com.jesusrodriguez.combatorganizer.core.domain.model.BracketType
import com.jesusrodriguez.combatorganizer.core.domain.model.Tournament
import com.jesusrodriguez.combatorganizer.core.domain.model.TournamentStatus
import com.jesusrodriguez.combatorganizer.database.repository.TournamentRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TournamentRepositoryTest {

    private fun createRepo(): TournamentRepository {
        return TournamentRepository(createTestDatabase())
    }

    private fun testTournament(id: String = "t1", name: String = "Test Tournament") = Tournament(
        id = id,
        name = name,
        sportType = "BJJ",
        date = "2026-04-01",
        venue = "Test Gym",
        status = TournamentStatus.CREATED,
        defaultBracketType = BracketType.SUPERFIGHT,
        feeAmount = 50.0,
        createdAt = 1000L,
        updatedAt = 1000L
    )

    @Test
    fun insertAndGetById() = runTest {
        val repo = createRepo()
        val tournament = testTournament()

        val result = repo.insert(tournament)
        assertTrue(result.isSuccess)

        val fetched = repo.getById("t1").getOrNull()
        assertNotNull(fetched)
        assertEquals("Test Tournament", fetched.name)
        assertEquals("BJJ", fetched.sportType)
        assertEquals(50.0, fetched.feeAmount)
        assertEquals(BracketType.SUPERFIGHT, fetched.defaultBracketType)
    }

    @Test
    fun observeAllReactsToChanges() = runTest {
        val repo = createRepo()

        repo.observeAll().test {
            assertEquals(0, awaitItem().size)

            repo.insert(testTournament("t1", "First"))
            assertEquals(1, awaitItem().size)

            repo.insert(testTournament("t2", "Second"))
            assertEquals(2, awaitItem().size)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun updateStatus() = runTest {
        val repo = createRepo()
        repo.insert(testTournament())

        repo.updateStatus("t1", TournamentStatus.IN_PROGRESS)

        val fetched = repo.getById("t1").getOrNull()
        assertEquals(TournamentStatus.IN_PROGRESS, fetched?.status)
    }

    @Test
    fun delete() = runTest {
        val repo = createRepo()
        repo.insert(testTournament())

        repo.delete("t1")

        val fetched = repo.getById("t1").getOrNull()
        assertNull(fetched)
    }
}
