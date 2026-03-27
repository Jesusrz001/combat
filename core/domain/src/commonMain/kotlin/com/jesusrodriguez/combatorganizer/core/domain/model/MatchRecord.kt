package com.jesusrodriguez.combatorganizer.core.domain.model

data class MatchRecord(
    val id: String,
    val divisionId: String,
    val round: Int = 1,
    val matchNumber: Int = 1,
    val bracketPosition: String? = null,
    val redAthleteId: String? = null,
    val blueAthleteId: String? = null,
    val state: MatchState = MatchState.PENDING,
    val redScore: Int = 0,
    val blueScore: Int = 0,
    val redAdvantages: Int = 0,
    val blueAdvantages: Int = 0,
    val redPenalties: Int = 0,
    val bluePenalties: Int = 0,
    val winnerId: String? = null,
    val winMethod: WinMethod? = null,
    val fightCardOrder: Int? = null,
    val matNumber: Int? = null,
    val matchConfigId: String? = null,
    val ruleSetId: String? = null,
    val timeRemainingMs: Long? = null,
    val nextMatchId: String? = null,
    val nextMatchSlot: String? = null,
    val loserNextMatchId: String? = null,
    val loserNextMatchSlot: String? = null,
    val startedAt: Long? = null,
    val endedAt: Long? = null,
    val createdAt: Long,
    val updatedAt: Long
)

/**
 * Enriched fight card match with athlete names for display (D-018).
 */
data class FightCardMatch(
    val match: MatchRecord,
    val redFirstName: String?,
    val redLastName: String?,
    val redClub: String?,
    val blueFirstName: String?,
    val blueLastName: String?,
    val blueClub: String?
)
