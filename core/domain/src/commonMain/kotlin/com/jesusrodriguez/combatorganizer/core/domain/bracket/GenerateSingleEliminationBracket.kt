package com.jesusrodriguez.combatorganizer.core.domain.bracket

import com.jesusrodriguez.combatorganizer.core.domain.model.MatchRecord
import com.jesusrodriguez.combatorganizer.core.domain.model.MatchState
import com.jesusrodriguez.combatorganizer.core.domain.model.WinMethod

/**
 * Generates a single elimination bracket for a division.
 *
 * Pipeline: validate → seed → club separate → place BYEs → build matches → link tree → auto-resolve BYEs
 *
 * Does NOT persist — returns match records for the caller to save.
 * This keeps the use case testable without database dependencies.
 */
class GenerateSingleEliminationBracket(
    private val idGenerator: () -> String,
    private val clock: () -> Long
) {

    /**
     * Generate bracket matches for the given athletes.
     *
     * @param divisionId The division these matches belong to
     * @param athletes Athletes to place in the bracket (with seed and club info)
     * @param seedingEnabled Whether to apply standard seeding pattern
     * @param clubSeparationEnabled Whether to separate same-club athletes
     * @return BracketGenerationResult with matches or auto-champion
     */
    fun generate(
        divisionId: String,
        athletes: List<SeededAthlete>,
        seedingEnabled: Boolean = true,
        clubSeparationEnabled: Boolean = true
    ): BracketGenerationResult {
        require(athletes.isNotEmpty()) { "At least 1 athlete required" }
        require(athletes.size <= 128) { "Maximum 128 athletes supported, got ${athletes.size}" }
        require(athletes.map { it.athleteId }.toSet().size == athletes.size) {
            "Duplicate athlete IDs detected"
        }

        // D-007: 1 athlete = auto-champion
        if (athletes.size == 1) {
            return BracketGenerationResult.AutoChampion(athletes.first().athleteId)
        }

        val bracketSize = ByePlacement.nextPowerOf2(athletes.size)
        val roundCount = ByePlacement.calculateRoundCount(bracketSize)
        val byeCount = ByePlacement.calculateByeCount(athletes.size)

        // Step 1: Apply seeding
        val seededAthletes = SeedingAlgorithm.applySeeding(athletes, seedingEnabled)

        // Step 2: Build slot list with BYEs (places athletes in seed-order positions)
        val slots = ByePlacement.buildSlots(seededAthletes, bracketSize)

        // Step 3: Apply club separation on actual bracket slots (best-effort, D-012)
        // This runs AFTER seed-order placement so pairs match real first-round matchups
        val separatedSlots = if (clubSeparationEnabled) {
            val clubLookup = athletes.associate { it.athleteId to it.club }
            ClubSeparationAlgorithm.applySeparation(slots, clubLookup)
        } else {
            slots
        }

        // Step 4: Generate all matches with bracket linking
        val matches = buildBracketMatches(divisionId, separatedSlots, bracketSize, roundCount)

        // Step 5: Auto-resolve BYE matches
        val resolvedMatches = autoResolveByes(matches)

        return BracketGenerationResult.BracketGenerated(
            matches = resolvedMatches,
            roundCount = roundCount,
            byeCount = byeCount
        )
    }

    /**
     * Build all match records for the bracket.
     * Creates matches bottom-up (round 1 first) and links each match
     * to its parent (next_match_id / next_match_slot).
     */
    private fun buildBracketMatches(
        divisionId: String,
        slots: List<String?>,
        bracketSize: Int,
        roundCount: Int
    ): List<MatchRecord> {
        val now = clock()
        val allMatches = mutableListOf<MatchRecord>()

        // Generate match IDs for all rounds upfront so we can link them
        val matchIds = Array(roundCount) { round ->
            val matchesInRound = bracketSize shr (round + 1)
            Array(matchesInRound) { idGenerator() }
        }

        // Build matches round by round
        for (round in 0 until roundCount) {
            val matchesInRound = bracketSize shr (round + 1)

            for (matchIndex in 0 until matchesInRound) {
                val matchId = matchIds[round][matchIndex]
                val roundNumber = round + 1
                val matchNumber = matchIndex + 1

                // Determine opponents
                val redAthleteId: String?
                val blueAthleteId: String?

                if (round == 0) {
                    // Round 1: opponents come from the slot list
                    redAthleteId = slots[matchIndex * 2]
                    blueAthleteId = slots[matchIndex * 2 + 1]
                } else {
                    // Later rounds: opponents TBD (filled by advancement)
                    redAthleteId = null
                    blueAthleteId = null
                }

                // Link to next match (parent in bracket tree)
                val nextMatchId: String?
                val nextMatchSlot: String?
                if (round < roundCount - 1) {
                    val nextMatchIndex = matchIndex / 2
                    nextMatchId = matchIds[round + 1][nextMatchIndex]
                    nextMatchSlot = if (matchIndex % 2 == 0) "RED" else "BLUE"
                } else {
                    // Final match — no next match
                    nextMatchId = null
                    nextMatchSlot = null
                }

                // Determine initial state
                val state = when {
                    round == 0 && redAthleteId != null && blueAthleteId != null -> MatchState.READY
                    round == 0 && (redAthleteId == null || blueAthleteId == null) -> MatchState.BYE
                    else -> MatchState.PENDING
                }

                allMatches.add(
                    MatchRecord(
                        id = matchId,
                        divisionId = divisionId,
                        round = roundNumber,
                        matchNumber = matchNumber,
                        bracketPosition = "W-R${roundNumber}-M${matchNumber}",
                        redAthleteId = redAthleteId,
                        blueAthleteId = blueAthleteId,
                        state = state,
                        nextMatchId = nextMatchId,
                        nextMatchSlot = nextMatchSlot,
                        createdAt = now,
                        updatedAt = now
                    )
                )
            }
        }

        return allMatches
    }

    /**
     * Auto-resolve all BYE matches.
     * A BYE match has exactly one real athlete — that athlete wins automatically.
     * The winner is then placed in the next match's appropriate slot.
     */
    private fun autoResolveByes(matches: List<MatchRecord>): List<MatchRecord> {
        // Use LinkedHashMap to preserve insertion order
        val matchMap = LinkedHashMap<String, MatchRecord>(matches.size)
        matches.forEach { matchMap[it.id] = it }

        // Resolve BYE matches round by round to handle cascading BYEs
        val maxRound = matches.maxOf { it.round }
        for (round in 1..maxRound) {
            val roundMatches = matchMap.values.filter { it.round == round && it.state == MatchState.BYE }

            for (byeMatch in roundMatches) {
                val winnerId = when {
                    byeMatch.redAthleteId != null && byeMatch.blueAthleteId == null -> byeMatch.redAthleteId
                    byeMatch.blueAthleteId != null && byeMatch.redAthleteId == null -> byeMatch.blueAthleteId
                    byeMatch.redAthleteId == null && byeMatch.blueAthleteId == null -> null
                    else -> continue // both present, not a BYE
                }

                // Mark BYE match as resolved
                matchMap[byeMatch.id] = byeMatch.copy(
                    winnerId = winnerId,
                    winMethod = if (winnerId != null) WinMethod.WO else null
                )

                // Advance winner to next match
                if (winnerId != null && byeMatch.nextMatchId != null) {
                    val nextMatch = matchMap[byeMatch.nextMatchId] ?: continue
                    val updatedNext = when (byeMatch.nextMatchSlot) {
                        "RED" -> nextMatch.copy(redAthleteId = winnerId)
                        "BLUE" -> nextMatch.copy(blueAthleteId = winnerId)
                        else -> nextMatch
                    }

                    // If both opponents are now set, mark as READY
                    // If only one is set and the other is still null, check if this
                    // is effectively a BYE match (cascading from round 1)
                    val finalNext = when {
                        updatedNext.redAthleteId != null && updatedNext.blueAthleteId != null ->
                            updatedNext.copy(state = MatchState.READY)
                        (updatedNext.redAthleteId != null || updatedNext.blueAthleteId != null) &&
                            isAllFeedersResolved(updatedNext, matchMap) ->
                            updatedNext.copy(state = MatchState.BYE)
                        else -> updatedNext
                    }

                    matchMap[nextMatch.id] = finalNext
                }
            }
        }

        return matchMap.values.toList()
    }

    /**
     * Check if all feeder matches for a given match are resolved.
     * If so and the match only has one athlete, it's effectively a cascading BYE.
     */
    private fun isAllFeedersResolved(
        match: MatchRecord,
        matchMap: Map<String, MatchRecord>
    ): Boolean {
        val feeders = matchMap.values.filter { it.nextMatchId == match.id }
        return feeders.isNotEmpty() && feeders.all {
            it.state == MatchState.BYE || it.state == MatchState.ENDED
        }
    }
}
