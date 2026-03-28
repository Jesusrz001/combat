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
    val metric: String,
    val higherWins: Boolean = true
)

@Serializable
data class PenaltyEscalationStep(
    val penaltyNumber: Int,
    val consequence: String,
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
