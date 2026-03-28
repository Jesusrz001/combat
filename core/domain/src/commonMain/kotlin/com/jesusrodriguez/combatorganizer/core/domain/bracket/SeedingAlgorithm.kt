package com.jesusrodriguez.combatorganizer.core.domain.bracket

/**
 * Standard seeding pattern for single elimination brackets.
 * Based on brackets-manager.js seeding logic.
 *
 * Ensures #1 and #2 seeds only meet in the final,
 * #1 vs #3/#4 in semifinals, etc.
 */
object SeedingAlgorithm {

    /**
     * Generate standard seeding order for a given bracket size.
     * Returns seed numbers in bracket position order.
     *
     * For 8: [1, 8, 4, 5, 2, 7, 3, 6]
     * For 4: [1, 4, 2, 3]
     *
     * @param bracketSize Must be a power of 2 (2, 4, 8, 16, ...)
     */
    fun generateSeedOrder(bracketSize: Int): List<Int> {
        require(bracketSize.isPowerOfTwo()) { "Bracket size must be power of 2, got $bracketSize" }
        require(bracketSize >= 2) { "Bracket size must be at least 2" }

        var currentRound = listOf(1, 2)

        while (currentRound.size < bracketSize) {
            val nextRound = mutableListOf<Int>()
            val max = currentRound.max()

            for (seed in currentRound) {
                nextRound.add(seed)
                nextRound.add(max * 2 + 1 - seed)
            }

            currentRound = nextRound
        }

        return currentRound
    }

    /**
     * Order athletes by seed for bracket placement.
     * Explicitly-seeded athletes (seed > 0) are placed first in seed order.
     * Unseeded athletes are shuffled randomly after.
     */
    fun applySeeding(
        athletes: List<SeededAthlete>,
        seedingEnabled: Boolean = true
    ): List<SeededAthlete> {
        if (!seedingEnabled) {
            return athletes.shuffled()
        }

        val seeded = athletes.filter { it.seed > 0 }.sortedBy { it.seed }
        val unseeded = athletes.filter { it.seed <= 0 }.shuffled()

        return seeded + unseeded
    }
}

/**
 * Lightweight representation of an athlete for bracket generation.
 * Avoids coupling bracket algorithms to the full domain model.
 */
data class SeededAthlete(
    val athleteId: String,
    val seed: Int = 0,
    val club: String = ""
)

internal fun Int.isPowerOfTwo(): Boolean = this > 0 && (this and (this - 1)) == 0
