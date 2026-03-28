package com.jesusrodriguez.combatorganizer.core.domain.bracket

/**
 * Club separation algorithm to prevent early same-club matchups.
 * Adapted from bracketool (Python) by dhontecillas.
 *
 * Strategy: After athletes are placed in their seeded bracket slots,
 * swap same-club first-round opponents with athletes from other pairs.
 * This is best-effort — seeding integrity takes priority per D-012.
 *
 * Operates on the actual bracket slot array (post seed-order placement)
 * so that pair analysis matches real first-round matchups.
 */
object ClubSeparationAlgorithm {

    /**
     * Apply club separation to bracket slots that already have athletes
     * placed in their seeded positions.
     *
     * @param slots Bracket slot array where index = bracket position,
     *              value = athlete ID (null = BYE)
     * @param clubLookup Map from athlete ID to club name
     * @return New slot array with improved club separation
     */
    fun applySeparation(
        slots: List<String?>,
        clubLookup: Map<String, String>
    ): List<String?> {
        if (slots.size <= 2) return slots

        // Check if there are any club conflicts to resolve
        val athleteClubs = slots.filterNotNull()
            .mapNotNull { id -> clubLookup[id]?.takeIf { it.isNotBlank() }?.let { id to it } }
        if (athleteClubs.isEmpty()) return slots

        val clubGroups = athleteClubs.groupBy { it.second }
        if (clubGroups.all { it.value.size <= 1 }) return slots

        // Work on a mutable copy
        val result = slots.toMutableList()
        val bracketSize = result.size
        val pairCount = bracketSize / 2

        // Process each first-round pair and try to fix same-club conflicts
        for (pairIndex in 0 until pairCount) {
            val pos1 = pairIndex * 2
            val pos2 = pairIndex * 2 + 1
            val id1 = result[pos1] ?: continue
            val id2 = result[pos2] ?: continue

            val club1 = clubLookup[id1]?.takeIf { it.isNotBlank() } ?: continue
            val club2 = clubLookup[id2]?.takeIf { it.isNotBlank() } ?: continue
            if (club1 != club2) continue

            // Same club in first-round match — try to swap pos2 with someone from another pair
            val swapTarget = findBestSwap(result, pos2, club1, clubLookup, pairCount, pairIndex)
            if (swapTarget != null) {
                val temp = result[pos2]
                result[pos2] = result[swapTarget]
                result[swapTarget] = temp
            }
        }

        return result
    }

    /**
     * Find the best position to swap with to resolve a same-club conflict.
     * Prefers swaps that don't create new conflicts in the target pair.
     * Only swaps within the same bracket half to preserve seeding integrity (D-012).
     */
    private fun findBestSwap(
        slots: List<String?>,
        conflictPos: Int,
        conflictClub: String,
        clubLookup: Map<String, String>,
        pairCount: Int,
        conflictPairIndex: Int
    ): Int? {
        // Determine the seed tier (half of the bracket) for this position
        val tierSize = maxOf(pairCount / 2, 1)
        val tierStart = (conflictPairIndex / tierSize) * tierSize
        val tierEnd = minOf(tierStart + tierSize, pairCount)

        var bestPos: Int? = null
        var bestScore = -1

        for (pairIndex in tierStart until tierEnd) {
            if (pairIndex == conflictPairIndex) continue

            for (offset in 0..1) {
                val candidatePos = pairIndex * 2 + offset
                val candidateId = slots[candidatePos] ?: continue
                val candidateClub = clubLookup[candidateId] ?: ""

                // Don't swap if candidate is same club as conflict
                if (candidateClub == conflictClub) continue

                // Check if swap would create a new conflict at candidate's pair
                val candidatePartnerPos = pairIndex * 2 + (1 - offset)
                val candidatePartnerId = slots[candidatePartnerPos]
                val conflictId = slots[conflictPos]
                val conflictAthleteClub = conflictId?.let { clubLookup[it] } ?: ""
                val candidatePartnerClub = candidatePartnerId?.let { clubLookup[it] } ?: ""

                // Score: higher is better
                var score = 1
                // Bonus if no new conflict created
                if (candidatePartnerId == null || conflictId == null ||
                    candidatePartnerClub.isBlank() || conflictAthleteClub.isBlank() ||
                    candidatePartnerClub != conflictAthleteClub
                ) {
                    score += 10
                }

                if (score > bestScore) {
                    bestScore = score
                    bestPos = candidatePos
                }
            }
        }

        return bestPos
    }
}
