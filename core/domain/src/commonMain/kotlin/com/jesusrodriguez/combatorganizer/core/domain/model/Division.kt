package com.jesusrodriguez.combatorganizer.core.domain.model

data class Division(
    val id: String,
    val tournamentId: String,
    val name: String,
    val bracketType: BracketType = BracketType.SUPERFIGHT,
    val status: DivisionStatus = DivisionStatus.CREATED,
    val ruleSetId: String? = null,
    val weightClassKg: Double? = null,
    val gender: Gender? = null,
    val beltRank: BeltRank? = null,
    val ageCategory: String? = null,
    val displayOrder: Int = 0,
    val createdAt: Long,
    val updatedAt: Long
)
