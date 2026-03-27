package com.jesusrodriguez.combatorganizer.core.domain.model

data class MatchConfig(
    val id: String,
    val matchId: String,
    val durationSeconds: Int,
    val overtimeSeconds: Int = 0,
    val rounds: Int = 1,
    val pointDefinitionsOverride: List<PointDefinition>? = null,
    val tiebreakerChainOverride: List<TiebreakerStep>? = null,
    val penaltyEscalationOverride: List<PenaltyEscalationStep>? = null,
    val usesAdvantages: Boolean = true,
    val usesPenalties: Boolean = true,
    val allowScoringWhilePaused: Boolean = true,
    val holdTimeRequired: Boolean = true,
    val defaultHoldTimeSeconds: Int? = 3,
    val sourceRuleSetId: String? = null,
    val isCustom: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long
)
