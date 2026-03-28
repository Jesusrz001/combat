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

data class Athlete(
    val id: String,
    val firstName: String,
    val lastName: String,
    val club: String = "",
    val weightKg: Double? = null,
    val beltRank: BeltRank = BeltRank.WHITE,
    val birthDate: String? = null,
    val gender: Gender = Gender.MALE,
    val createdAt: Long,
    val updatedAt: Long
) {
    val fullName: String get() = "$firstName $lastName"
}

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

data class DivisionAthlete(
    val divisionId: String,
    val athleteId: String,
    val seed: Int = 0,
    val checkedIn: Boolean = false,
    val checkInTime: Long? = null,
    val actualWeightKg: Double? = null,
    val weighInStatus: WeighInStatus = WeighInStatus.PENDING,
    val paymentStatus: PaymentStatus = PaymentStatus.UNPAID,
    val createdAt: Long,
    val updatedAt: Long
)

data class DivisionReadiness(
    val divisionId: String,
    val totalAthletes: Long,
    val checkedInCount: Long,
    val weighInPassedCount: Long,
    val weighInFailedCount: Long,
    val paidCount: Long
) {
    val allCheckedIn: Boolean get() = totalAthletes > 0 && checkedInCount == totalAthletes
    val isReadyForBracket: Boolean get() = allCheckedIn
    val checkInPercentage: Float get() =
        if (totalAthletes > 0) (checkedInCount.toFloat() / totalAthletes) else 0f
}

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

data class FightCardMatch(
    val match: MatchRecord,
    val redFirstName: String?,
    val redLastName: String?,
    val redClub: String?,
    val blueFirstName: String?,
    val blueLastName: String?,
    val blueClub: String?
)
