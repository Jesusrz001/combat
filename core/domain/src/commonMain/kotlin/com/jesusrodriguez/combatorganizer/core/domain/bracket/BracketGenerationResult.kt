package com.jesusrodriguez.combatorganizer.core.domain.bracket

import com.jesusrodriguez.combatorganizer.core.domain.model.MatchRecord

/**
 * Result of bracket generation for a division.
 */
sealed class BracketGenerationResult {
    /**
     * A full bracket was generated with matches to be played.
     */
    data class BracketGenerated(
        val matches: List<MatchRecord>,
        val roundCount: Int,
        val byeCount: Int
    ) : BracketGenerationResult()

    /**
     * Division has only 1 athlete — auto-champion, no matches needed.
     */
    data class AutoChampion(
        val athleteId: String
    ) : BracketGenerationResult()
}

/**
 * Result of advancing a winner in the bracket.
 */
sealed class AdvancementResult {
    /** Winner advanced to next match successfully. */
    data class Advanced(val nextMatchId: String) : AdvancementResult()

    /** This was the final match — tournament complete. */
    data class TournamentComplete(val winnerId: String) : AdvancementResult()

    /** Match ended in a draw — referee decision needed. */
    object RefereeDecisionNeeded : AdvancementResult()
}
