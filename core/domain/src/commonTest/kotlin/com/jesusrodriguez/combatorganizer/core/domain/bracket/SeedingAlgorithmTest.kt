package com.jesusrodriguez.combatorganizer.core.domain.bracket

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class SeedingAlgorithmTest {

    @Test
    fun generateSeedOrder_for4_returnsCorrectOrder() {
        val order = SeedingAlgorithm.generateSeedOrder(4)
        // #1 vs #4 and #2 vs #3 in semis, #1 vs #2 only in final
        assertEquals(listOf(1, 4, 2, 3), order)
    }

    @Test
    fun generateSeedOrder_for8_returnsCorrectOrder() {
        val order = SeedingAlgorithm.generateSeedOrder(8)
        // Algorithm: [1, 8, 4, 5, 2, 7, 3, 6]
        // Ensures #1 vs #2 only in final, proper bracket separation
        assertEquals(listOf(1, 8, 4, 5, 2, 7, 3, 6), order)
    }

    @Test
    fun generateSeedOrder_for16_hasCorrectSize() {
        val order = SeedingAlgorithm.generateSeedOrder(16)
        assertEquals(16, order.size)
        // #1 is always first position
        assertEquals(1, order.first())
        // Contains all seeds
        assertEquals((1..16).toSet(), order.toSet())
    }

    @Test
    fun generateSeedOrder_for32_hasCorrectSize() {
        val order = SeedingAlgorithm.generateSeedOrder(32)
        assertEquals(32, order.size)
        assertEquals(1, order.first())
        assertEquals((1..32).toSet(), order.toSet())
    }

    @Test
    fun generateSeedOrder_for2_returnsSimplePair() {
        val order = SeedingAlgorithm.generateSeedOrder(2)
        assertEquals(listOf(1, 2), order)
    }

    @Test
    fun generateSeedOrder_rejectsNonPowerOf2() {
        assertFailsWith<IllegalArgumentException> {
            SeedingAlgorithm.generateSeedOrder(5)
        }
    }

    @Test
    fun generateSeedOrder_rejectsZero() {
        assertFailsWith<IllegalArgumentException> {
            SeedingAlgorithm.generateSeedOrder(0)
        }
    }

    @Test
    fun generateSeedOrder_containsAllSeeds() {
        val order = SeedingAlgorithm.generateSeedOrder(8)
        assertEquals((1..8).toSet(), order.toSet())
    }

    @Test
    fun applySeeding_respectsExplicitSeeds() {
        val athletes = listOf(
            SeededAthlete("alice", seed = 2),
            SeededAthlete("bob", seed = 1),
            SeededAthlete("charlie", seed = 0)
        )

        val seeded = SeedingAlgorithm.applySeeding(athletes, seedingEnabled = true)

        assertEquals("bob", seeded[0].athleteId) // seed 1 first
        assertEquals("alice", seeded[1].athleteId) // seed 2 second
        assertEquals("charlie", seeded[2].athleteId) // unseeded last
    }

    @Test
    fun applySeeding_shufflesWhenDisabled() {
        val athletes = (1..20).map { SeededAthlete("a$it", seed = it) }

        // Run multiple times — at least one should differ from sorted order
        val results = (1..10).map {
            SeedingAlgorithm.applySeeding(athletes, seedingEnabled = false)
                .map { it.athleteId }
        }
        val sorted = athletes.map { it.athleteId }
        val anyDifferent = results.any { it != sorted }
        assertEquals(true, anyDifferent)
    }

    @Test
    fun applySeeding_unseededAthletesAfterSeeded() {
        val athletes = listOf(
            SeededAthlete("unseeded1", seed = 0),
            SeededAthlete("seed3", seed = 3),
            SeededAthlete("unseeded2", seed = 0),
            SeededAthlete("seed1", seed = 1)
        )

        val seeded = SeedingAlgorithm.applySeeding(athletes)

        assertEquals("seed1", seeded[0].athleteId)
        assertEquals("seed3", seeded[1].athleteId)
        // Unseeded athletes are last (order may vary due to shuffle)
        val unseededIds = seeded.drop(2).map { it.athleteId }.toSet()
        assertEquals(setOf("unseeded1", "unseeded2"), unseededIds)
    }
}
