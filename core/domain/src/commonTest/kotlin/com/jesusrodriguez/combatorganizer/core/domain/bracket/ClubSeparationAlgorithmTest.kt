package com.jesusrodriguez.combatorganizer.core.domain.bracket

import kotlin.test.Test
import kotlin.test.assertEquals

class ClubSeparationAlgorithmTest {

    @Test
    fun applySeparation_noClubs_returnsUnchanged() {
        val slots = listOf("a1", "a2", "a3", "a4")
        val clubLookup = mapOf("a1" to "", "a2" to "", "a3" to "", "a4" to "")
        val result = ClubSeparationAlgorithm.applySeparation(slots, clubLookup)
        assertEquals(slots, result)
    }

    @Test
    fun applySeparation_allDifferentClubs_returnsUnchanged() {
        val slots = listOf("a1", "a2", "a3", "a4")
        val clubLookup = mapOf("a1" to "A", "a2" to "B", "a3" to "C", "a4" to "D")
        val result = ClubSeparationAlgorithm.applySeparation(slots, clubLookup)
        assertEquals(slots, result)
    }

    @Test
    fun applySeparation_smallBracket_bestEffort_preservesAthletes() {
        // 4 slots, 2 clubs of 2 — separation limited by seed-tier constraints
        val slots = listOf("a1", "a2", "a3", "a4")
        val clubLookup = mapOf("a1" to "A", "a2" to "A", "a3" to "B", "a4" to "B")
        val result = ClubSeparationAlgorithm.applySeparation(slots, clubLookup)

        assertEquals(4, result.size)
        assertEquals(slots.toSet(), result.toSet())
    }

    @Test
    fun applySeparation_8slots_mixedClubs_reducesConflicts() {
        // 8-slot bracket with same-club first-round pairs
        // Slots represent actual bracket positions (post seed-order placement)
        val slots = listOf<String?>("a1", "a2", "a3", "a4", "a5", "a6", "a7", "a8")
        val clubLookup = mapOf(
            "a1" to "A", "a2" to "A",  // pair 0: same club
            "a3" to "B", "a4" to "B",  // pair 1: same club
            "a5" to "C", "a6" to "C",  // pair 2: same club
            "a7" to "D", "a8" to "D"   // pair 3: same club
        )

        val result = ClubSeparationAlgorithm.applySeparation(slots, clubLookup)

        // Check first-round pairs for same-club conflicts
        val conflicts = (0 until 4).count { pairIndex ->
            val id1 = result[pairIndex * 2]
            val id2 = result[pairIndex * 2 + 1]
            if (id1 == null || id2 == null) false
            else clubLookup[id1] == clubLookup[id2]
        }

        // Should resolve some conflicts (best-effort)
        assertEquals(true, conflicts < 4, "Expected fewer than 4 conflicts, got $conflicts")
    }

    @Test
    fun applySeparation_withByes_preservesByePositions() {
        // 8-slot bracket with 3 BYEs
        val slots = listOf<String?>("a1", null, "a3", "a4", "a5", null, null, "a2")
        val clubLookup = mapOf(
            "a1" to "A", "a2" to "A", "a3" to "B", "a4" to "B", "a5" to "C"
        )

        val result = ClubSeparationAlgorithm.applySeparation(slots, clubLookup)

        // All athletes should still be present
        val nonNullOriginal = slots.filterNotNull().toSet()
        val nonNullResult = result.filterNotNull().toSet()
        assertEquals(nonNullOriginal, nonNullResult)
        // Same number of BYE slots
        assertEquals(slots.count { it == null }, result.count { it == null })
    }

    @Test
    fun applySeparation_twoSlots_returnsUnchanged() {
        val slots = listOf<String?>("a1", "a2")
        val clubLookup = mapOf("a1" to "Same", "a2" to "Same")
        val result = ClubSeparationAlgorithm.applySeparation(slots, clubLookup)
        assertEquals(slots, result)
    }
}
