package com.jesusrodriguez.combatorganizer.database

import app.cash.turbine.test
import com.jesusrodriguez.combatorganizer.core.domain.model.Athlete
import com.jesusrodriguez.combatorganizer.core.domain.model.BeltRank
import com.jesusrodriguez.combatorganizer.core.domain.model.Gender
import com.jesusrodriguez.combatorganizer.database.repository.AthleteRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class AthleteRepositoryTest {

    private fun createRepo(): AthleteRepository {
        return AthleteRepository(createTestDatabase())
    }

    private fun testAthlete(id: String = "a1", firstName: String = "John", lastName: String = "Doe") = Athlete(
        id = id,
        firstName = firstName,
        lastName = lastName,
        club = "Test Academy",
        weightKg = 76.0,
        beltRank = BeltRank.BLUE,
        gender = Gender.MALE,
        createdAt = 1000L,
        updatedAt = 1000L
    )

    @Test
    fun insertAndGet() = runTest {
        val repo = createRepo()
        repo.insert(testAthlete())

        val fetched = repo.getById("a1").getOrNull()
        assertNotNull(fetched)
        assertEquals("John", fetched.firstName)
        assertEquals("Doe", fetched.lastName)
        assertEquals("John Doe", fetched.fullName)
        assertEquals(76.0, fetched.weightKg)
        assertEquals(BeltRank.BLUE, fetched.beltRank)
    }

    @Test
    fun bulkInsert() = runTest {
        val repo = createRepo()
        val athletes = (1..10).map { testAthlete(id = "a$it", firstName = "Athlete$it") }

        val result = repo.insertAll(athletes)
        assertTrue(result.isSuccess)

        repo.observeAll().test {
            assertEquals(10, awaitItem().size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun searchByName() = runTest {
        val repo = createRepo()
        repo.insert(testAthlete("a1", "John", "Doe"))
        repo.insert(testAthlete("a2", "Jane", "Smith"))
        repo.insert(testAthlete("a3", "Johnny", "Walker"))

        repo.searchByName("John").test {
            val results = awaitItem()
            assertEquals(2, results.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun update() = runTest {
        val repo = createRepo()
        repo.insert(testAthlete())

        val updated = testAthlete().copy(club = "New Academy", beltRank = BeltRank.PURPLE)
        repo.update(updated)

        val fetched = repo.getById("a1").getOrNull()
        assertEquals("New Academy", fetched?.club)
        assertEquals(BeltRank.PURPLE, fetched?.beltRank)
    }
}
