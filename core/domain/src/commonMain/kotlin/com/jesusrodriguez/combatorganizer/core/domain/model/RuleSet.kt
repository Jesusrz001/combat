package com.jesusrodriguez.combatorganizer.core.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class PointDefinition(
    val id: String,
    val name: String,
    val points: Int,
    val instantWin: Boolean = false,
    val isTiebreaker: Boolean = false,
    val holdTimeSeconds: Int? = null,
    val category: String = "POSITION",
    val canScoreWhilePaused: Boolean = false,
    val isRepeatable: Boolean = true
)

@Serializable
data class TiebreakerStep(
    val priority: Int,
    val metric: String,          // "POINTS", "ADVANTAGES", "PENALTIES", "REFEREE_DECISION"
    val higherWins: Boolean = true
)

@Serializable
data class PenaltyEscalationStep(
    val penaltyNumber: Int,
    val consequence: String,     // "WARNING", "OPPONENT_ADVANTAGE", "OPPONENT_POINTS", "DISQUALIFICATION"
    val opponentAdvantages: Int = 0,
    val opponentPoints: Int = 0
)

@Serializable
data class WinCondition(
    val id: String,
    val name: String,
    val isInstant: Boolean,
    val requiresConfirmation: Boolean,
    val abbreviation: String
)

data class RuleSet(
    val id: String,
    val name: String,
    val sportType: String = "BJJ",
    val federation: String = "",
    val matchDurationSeconds: Int = 300,
    val rounds: Int = 1,
    val pointDefinitions: List<PointDefinition> = emptyList(),
    val tiebreakerChain: List<TiebreakerStep> = emptyList(),
    val penaltyEscalation: List<PenaltyEscalationStep> = emptyList(),
    val winConditions: List<WinCondition> = emptyList(),
    val usesAdvantages: Boolean = true,
    val usesPenalties: Boolean = true,
    val holdTimeRequired: Boolean = true,
    val defaultHoldTimeSeconds: Int? = 3,
    val hasOvertime: Boolean = false,
    val overtimeDurationSeconds: Int = 0,
    val refereeDecisionPanelSize: Int = 3,
    val allowScoringWhilePaused: Boolean = true,
    val isDefault: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long
)
