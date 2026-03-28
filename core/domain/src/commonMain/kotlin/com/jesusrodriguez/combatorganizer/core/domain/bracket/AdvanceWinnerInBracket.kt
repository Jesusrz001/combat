package com.jesusrodriguez.combatorganizer.core.domain.bracket

import com.jesusrodriguez.combatorganizer.core.domain.model.MatchState

/**
 * Advances match winners through the single elimination bracket.
 *
 * When a match is completed with a winner, this use case:
 * 1. Places the winner into the correct slot of the next match
 * 2. Updates the next match state to READY if both opponents are set
 * 3. Detects championship completion
 *
 * D-005: If winnerId is null (draw), returns RefereeDecisionNeeded.
 */
class AdvanceWinnerInBracket(
    private val matchPort: BracketMatchPort
) {

    /**
     * Advance the winner of a completed match to the next round.
     *
     * @param completedMatchId The match that was just completed
     * @param winnerId The winning athlete's ID, or null if draw
     * @return AdvancementResult indicating what happened
     */
    suspend fun advance(
        completedMatchId: String,
        winnerId: String?
    ): Result<AdvancementResult> = runCatching {
        // D-005: Draw resolution — signal that referee decision is needed
        if (winnerId == null) {
            return@runCatching AdvancementResult.RefereeDecisionNeeded
        }

        // Get the completed match to find its next_match linkage
        val completedMatch = matchPort.getMatchById(completedMatchId)
            ?: error("Match not found: $completedMatchId")

        // Validate winner is actually in this match
        require(winnerId == completedMatch.redAthleteId || winnerId == completedMatch.blueAthleteId) {
            "Winner $winnerId is not a participant in match $completedMatchId"
        }

        // No next match means this was the championship
        if (completedMatch.nextMatchId == null) {
            return@runCatching AdvancementResult.TournamentComplete(winnerId)
        }

        val nextMatchId = completedMatch.nextMatchId
        val slot = completedMatch.nextMatchSlot
            ?: error("Match ${completedMatch.id} has next_match_id but no next_match_slot")

        // Place winner in the correct slot of the next match
        when (slot) {
            "RED" -> matchPort.setRedAthlete(nextMatchId, winnerId).getOrThrow()
            "BLUE" -> matchPort.setBlueAthlete(nextMatchId, winnerId).getOrThrow()
            else -> error("Invalid next_match_slot: $slot")
        }

        // Check if the next match now has both opponents
        val updatedNextMatch = matchPort.getMatchById(nextMatchId)
            ?: error("Next match not found: $nextMatchId")

        if (updatedNextMatch.redAthleteId != null && updatedNextMatch.blueAthleteId != null) {
            if (updatedNextMatch.state == MatchState.PENDING) {
                matchPort.updateMatchState(nextMatchId, MatchState.READY).getOrThrow()
            }
        }

        AdvancementResult.Advanced(nextMatchId)
    }
}
