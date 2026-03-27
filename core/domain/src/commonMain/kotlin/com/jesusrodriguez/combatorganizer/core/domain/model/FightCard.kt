package com.jesusrodriguez.combatorganizer.core.domain.model

data class FightCard(
    val id: String,
    val divisionId: String,
    val name: String = "",
    val status: FightCardStatus = FightCardStatus.DRAFT,
    val currentMatchOrder: Int = 0,
    val totalMatches: Int = 0,
    val notes: String = "",
    val createdAt: Long,
    val updatedAt: Long
)
