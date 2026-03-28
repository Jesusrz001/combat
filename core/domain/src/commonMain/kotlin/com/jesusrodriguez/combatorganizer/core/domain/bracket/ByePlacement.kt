package com.jesusrodriguez.combatorganizer.core.domain.bracket

/**
 * BYE slot calculation and placement for non-power-of-2 participant counts.
 * BYEs are distributed so top seeds receive automatic advancement.
 */
object ByePlacement {

    /**
     * Calculate the next power of 2 >= n.
     * Special case: n=1 returns 2 (minimum bracket size).
     */
    fun nextPowerOf2(n: Int): Int {
        require(n > 0) { "Athlete count must be positive" }
        if (n <= 2) return 2
        if (n.isPowerOfTwo()) return n

        var power = 1
        while (power < n) {
            power = power shl 1
        }
        return power
    }

    /**
     * Calculate how many BYE slots are needed.
     */
    fun calculateByeCount(athleteCount: Int): Int {
        val bracketSize = nextPowerOf2(athleteCount)
        return bracketSize - athleteCount
    }

    /**
     * Build the bracket slot list with athletes and BYEs.
     *
     * Athletes are placed in seeding order positions.
     * BYE slots fill the remaining positions, effectively giving
     * top seeds automatic advancement through round 1.
     *
     * @param athletes Already seeded/ordered list of athletes
     * @param bracketSize Power-of-2 bracket size
     * @return List of athlete IDs (null = BYE) in bracket position order
     */
    fun buildSlots(
        athletes: List<SeededAthlete>,
        bracketSize: Int
    ): List<String?> {
        val seedOrder = SeedingAlgorithm.generateSeedOrder(bracketSize)

        // Map seed positions to athletes (1-indexed seeds)
        val athleteMap = athletes.withIndex().associate { (index, athlete) ->
            index + 1 to athlete.athleteId
        }

        // Place athletes at their seeded positions, nulls for BYEs
        return seedOrder.map { seed -> athleteMap[seed] }
    }

    /**
     * Calculate the number of rounds for a bracket.
     */
    fun calculateRoundCount(bracketSize: Int): Int {
        require(bracketSize.isPowerOfTwo()) { "Bracket size must be power of 2" }
        var count = 0
        var n = bracketSize
        while (n > 1) {
            n = n shr 1
            count++
        }
        return count
    }
}
