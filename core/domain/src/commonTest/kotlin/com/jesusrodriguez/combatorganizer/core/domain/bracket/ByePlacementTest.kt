package com.jesusrodriguez.combatorganizer.core.domain.bracket

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ByePlacementTest {

    @Test
    fun nextPowerOf2_exactPowers() {
        assertEquals(2, ByePlacement.nextPowerOf2(2))
        assertEquals(4, ByePlacement.nextPowerOf2(4))
        assertEquals(8, ByePlacement.nextPowerOf2(8))
        assertEquals(16, ByePlacement.nextPowerOf2(16))
        assertEquals(128, ByePlacement.nextPowerOf2(128))
    }

    @Test
    fun nextPowerOf2_nonPowers() {
        assertEquals(4, ByePlacement.nextPowerOf2(3))
        assertEquals(8, ByePlacement.nextPowerOf2(5))
        assertEquals(8, ByePlacement.nextPowerOf2(7))
        assertEquals(16, ByePlacement.nextPowerOf2(9))
        assertEquals(16, ByePlacement.nextPowerOf2(15))
        assertEquals(64, ByePlacement.nextPowerOf2(50))
    }

    @Test
    fun nextPowerOf2_one_returnsTwo() {
        assertEquals(2, ByePlacement.nextPowerOf2(1))
    }

    @Test
    fun nextPowerOf2_rejectsZero() {
        assertFailsWith<IllegalArgumentException> {
            ByePlacement.nextPowerOf2(0)
        }
    }

    @Test
    fun calculateByeCount_powerOf2_returnsZero() {
        assertEquals(0, ByePlacement.calculateByeCount(2))
        assertEquals(0, ByePlacement.calculateByeCount(4))
        assertEquals(0, ByePlacement.calculateByeCount(8))
        assertEquals(0, ByePlacement.calculateByeCount(16))
    }

    @Test
    fun calculateByeCount_nonPowerOf2() {
        assertEquals(1, ByePlacement.calculateByeCount(3))  // 4-3
        assertEquals(3, ByePlacement.calculateByeCount(5))  // 8-5
        assertEquals(2, ByePlacement.calculateByeCount(6))  // 8-6
        assertEquals(1, ByePlacement.calculateByeCount(7))  // 8-7
        assertEquals(7, ByePlacement.calculateByeCount(9))  // 16-9
    }

    @Test
    fun calculateRoundCount() {
        assertEquals(1, ByePlacement.calculateRoundCount(2))
        assertEquals(2, ByePlacement.calculateRoundCount(4))
        assertEquals(3, ByePlacement.calculateRoundCount(8))
        assertEquals(4, ByePlacement.calculateRoundCount(16))
        assertEquals(7, ByePlacement.calculateRoundCount(128))
    }

    @Test
    fun buildSlots_correctSize() {
        val athletes = (1..5).map { SeededAthlete("a$it") }
        val slots = ByePlacement.buildSlots(athletes, 8)

        assertEquals(8, slots.size)
    }

    @Test
    fun buildSlots_correctAthletesAndByes() {
        val athletes = (1..5).map { SeededAthlete("a$it") }
        val slots = ByePlacement.buildSlots(athletes, 8)

        val athleteSlots = slots.count { it != null }
        val byeSlots = slots.count { it == null }

        assertEquals(5, athleteSlots)
        assertEquals(3, byeSlots)
    }

    @Test
    fun buildSlots_topSeedsGetByes() {
        val athletes = (1..5).map { SeededAthlete("a$it") }
        val slots = ByePlacement.buildSlots(athletes, 8)

        // Seed order for 8: [1, 8, 4, 5, 2, 7, 3, 6]
        // Athletes map to seeds 1-5, so positions with seeds 6,7,8 are BYEs
        // Position 0 (seed 1) should have a1
        assertEquals("a1", slots[0]) // seed 1 position

        // Position 1 (seed 8) should be BYE — top seed gets a BYE opponent
        assertEquals(null, slots[1]) // seed 8 = BYE (no athlete 8)

        // Position 4 (seed 2) should have a2
        assertEquals("a2", slots[4]) // seed 2 position
    }

    @Test
    fun buildSlots_perfectBracket_noByes() {
        val athletes = (1..8).map { SeededAthlete("a$it") }
        val slots = ByePlacement.buildSlots(athletes, 8)

        assertEquals(0, slots.count { it == null })
        assertEquals(8, slots.count { it != null })
    }
}
