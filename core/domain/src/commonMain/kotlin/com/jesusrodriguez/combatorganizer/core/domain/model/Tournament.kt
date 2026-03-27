package com.jesusrodriguez.combatorganizer.core.domain.model

data class Tournament(
    val id: String,
    val name: String,
    val sportType: String = "BJJ",
    val date: String,
    val venue: String = "",
    val status: TournamentStatus = TournamentStatus.CREATED,
    val defaultRuleSetId: String? = null,
    val defaultBracketType: BracketType = BracketType.SUPERFIGHT,
    val feeAmount: Double = 0.0,
    val createdAt: Long,
    val updatedAt: Long
)
