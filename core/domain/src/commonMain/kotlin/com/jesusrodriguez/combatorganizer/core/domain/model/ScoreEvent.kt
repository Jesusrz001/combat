package com.jesusrodriguez.combatorganizer.core.domain.model

data class ScoreEvent(
    val id: String,
    val matchId: String,
    val athleteId: String,
    val eventType: ScoreEventType,
    val points: Int = 0,
    val scoringAction: String? = null,
    val penaltyNumber: Int? = null,
    val penaltyConsequence: PenaltyConsequence? = null,
    val undoneEventId: String? = null,
    val matchTimeRemainingMs: Long? = null,
    val timestamp: Long,
    val isActive: Boolean = true
)

/**
 * Calculated score summary from event log for a single athlete in a match.
 */
data class MatchScoreSummary(
    val points: Int,
    val advantages: Int,
    val penalties: Int
)
