package com.jesusrodriguez.combatorganizer.database

import com.jesusrodriguez.combatorganizer.core.domain.model.*
import com.jesusrodriguez.combatorganizer.database.di.seedDefaultRuleSets
import com.jesusrodriguez.combatorganizer.database.repository.RuleSetRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class RuleSetRepositoryTest {

    private fun createRepo(): RuleSetRepository {
        return RuleSetRepository(createTestDatabase())
    }

    @Test
    fun insertAndGetWithJsonFields() = runTest {
        val repo = createRepo()

        val ruleSet = RuleSet(
            id = "rs1", name = "Custom BJJ",
            sportType = "BJJ", federation = "IBJJF",
            matchDurationSeconds = 300, rounds = 1,
            pointDefinitions = listOf(
                PointDefinition(id = "takedown", name = "Takedown", points = 2)
            ),
            tiebreakerChain = listOf(
                TiebreakerStep(priority = 1, metric = "POINTS")
            ),
            penaltyEscalation = listOf(
                PenaltyEscalationStep(penaltyNumber = 1, consequence = "WARNING")
            ),
            winConditions = listOf(
                WinCondition(id = "pts", name = "Points", isInstant = false, requiresConfirmation = false, abbreviation = "PTS")
            ),
            allowScoringWhilePaused = true,
            isDefault = false,
            createdAt = 1000L, updatedAt = 1000L
        )

        repo.insert(ruleSet)

        val fetched = repo.getById("rs1").getOrNull()
        assertNotNull(fetched)
        assertEquals("Custom BJJ", fetched.name)
        assertEquals(1, fetched.pointDefinitions.size)
        assertEquals("Takedown", fetched.pointDefinitions[0].name)
        assertEquals(2, fetched.pointDefinitions[0].points)
        assertTrue(fetched.allowScoringWhilePaused)
    }

    @Test
    fun seedDefaultRuleSetsCreatesIBJJF() = runTest {
        val repo = createRepo()

        seedDefaultRuleSets(repo)

        val ibjjf = repo.getDefaultForSport("BJJ").getOrNull()
        assertNotNull(ibjjf)
        assertEquals("IBJJF Standard", ibjjf.name)
        assertEquals(7, ibjjf.pointDefinitions.size)
        assertEquals(4, ibjjf.tiebreakerChain.size)
        assertEquals(4, ibjjf.penaltyEscalation.size)
        assertEquals(6, ibjjf.winConditions.size)
        assertTrue(ibjjf.usesAdvantages)
        assertTrue(ibjjf.usesPenalties)
        assertTrue(ibjjf.allowScoringWhilePaused)
        assertTrue(ibjjf.isDefault)
        assertEquals(300, ibjjf.matchDurationSeconds)
    }

    @Test
    fun seedIsIdempotent() = runTest {
        val repo = createRepo()

        seedDefaultRuleSets(repo)
        seedDefaultRuleSets(repo) // second call should be no-op

        val ibjjf = repo.getDefaultForSport("BJJ").getOrNull()
        assertNotNull(ibjjf)
        assertEquals("ibjjf-default", ibjjf.id)
    }
}
