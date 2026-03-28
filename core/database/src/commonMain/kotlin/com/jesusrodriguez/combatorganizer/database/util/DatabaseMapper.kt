package com.jesusrodriguez.combatorganizer.database.util

import com.jesusrodriguez.combatorganizer.core.domain.model.BeltRank
import com.jesusrodriguez.combatorganizer.core.domain.model.BracketType
import com.jesusrodriguez.combatorganizer.core.domain.model.DivisionStatus
import com.jesusrodriguez.combatorganizer.core.domain.model.FightCardStatus
import com.jesusrodriguez.combatorganizer.core.domain.model.Gender
import com.jesusrodriguez.combatorganizer.core.domain.model.MatchState
import com.jesusrodriguez.combatorganizer.core.domain.model.PenaltyConsequence
import com.jesusrodriguez.combatorganizer.core.domain.model.ScoreEventType
import com.jesusrodriguez.combatorganizer.core.domain.model.TournamentStatus
import com.jesusrodriguez.combatorganizer.core.domain.model.WinMethod
import com.jesusrodriguez.combatorganizer.core.domain.model.Tournament as DomainTournament
import com.jesusrodriguez.combatorganizer.core.domain.model.Athlete as DomainAthlete
import com.jesusrodriguez.combatorganizer.core.domain.model.Division as DomainDivision
import com.jesusrodriguez.combatorganizer.core.domain.model.MatchRecord as DomainMatchRecord
import com.jesusrodriguez.combatorganizer.core.domain.model.ScoreEvent as DomainScoreEvent
import com.jesusrodriguez.combatorganizer.core.domain.model.RuleSet as DomainRuleSet
import com.jesusrodriguez.combatorganizer.core.domain.model.FightCard as DomainFightCard
import com.jesusrodriguez.combatorganizer.core.domain.model.MatchConfig as DomainMatchConfig
import com.jesusrodriguez.combatorganizer.core.domain.model.FightCardMatch
import com.jesusrodriguez.combatorganizer.db.Tournament as DbTournament
import com.jesusrodriguez.combatorganizer.db.Athlete as DbAthlete
import com.jesusrodriguez.combatorganizer.db.Division as DbDivision
import com.jesusrodriguez.combatorganizer.db.MatchRecord as DbMatchRecord
import com.jesusrodriguez.combatorganizer.db.ScoreEvent as DbScoreEvent
import com.jesusrodriguez.combatorganizer.db.RuleSet as DbRuleSet
import com.jesusrodriguez.combatorganizer.db.FightCard as DbFightCard
import com.jesusrodriguez.combatorganizer.db.MatchConfig as DbMatchConfig
import com.jesusrodriguez.combatorganizer.db.GetFightCard
import com.jesusrodriguez.combatorganizer.db.GetNextFightCardMatch
import kotlinx.serialization.json.Json

val dbJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
    prettyPrint = false
}

fun currentTimeMillis(): Long = kotlinx.datetime.Clock.System.now().toEpochMilliseconds()

fun DbTournament.toDomain(): DomainTournament =
    DomainTournament(
        id = id,
        name = name,
        sportType = sport_type,
        date = date,
        venue = venue,
        status = TournamentStatus.valueOf(status),
        defaultRuleSetId = default_rule_set_id,
        defaultBracketType = BracketType.valueOf(default_bracket_type),
        feeAmount = fee_amount,
        createdAt = created_at,
        updatedAt = updated_at
    )

fun DbAthlete.toDomain(): DomainAthlete =
    DomainAthlete(
        id = id,
        firstName = first_name,
        lastName = last_name,
        club = club,
        weightKg = weight_kg,
        beltRank = BeltRank.valueOf(belt_rank),
        birthDate = birth_date,
        gender = Gender.valueOf(gender),
        createdAt = created_at,
        updatedAt = updated_at
    )

fun DbDivision.toDomain(): DomainDivision =
    DomainDivision(
        id = id,
        tournamentId = tournament_id,
        name = name,
        bracketType = BracketType.valueOf(bracket_type),
        status = DivisionStatus.valueOf(status),
        ruleSetId = rule_set_id,
        weightClassKg = weight_class_kg,
        gender = gender?.let { Gender.valueOf(it) },
        beltRank = belt_rank?.let { BeltRank.valueOf(it) },
        ageCategory = age_category,
        displayOrder = display_order.toInt(),
        createdAt = created_at,
        updatedAt = updated_at
    )

fun DbMatchRecord.toDomain(): DomainMatchRecord =
    DomainMatchRecord(
        id = id,
        divisionId = division_id,
        round = round.toInt(),
        matchNumber = match_number.toInt(),
        bracketPosition = bracket_position,
        redAthleteId = red_athlete_id,
        blueAthleteId = blue_athlete_id,
        state = MatchState.valueOf(state),
        redScore = red_score.toInt(),
        blueScore = blue_score.toInt(),
        redAdvantages = red_advantages.toInt(),
        blueAdvantages = blue_advantages.toInt(),
        redPenalties = red_penalties.toInt(),
        bluePenalties = blue_penalties.toInt(),
        winnerId = winner_id,
        winMethod = win_method?.let { WinMethod.valueOf(it) },
        fightCardOrder = fight_card_order?.toInt(),
        matNumber = mat_number?.toInt(),
        matchConfigId = match_config_id,
        ruleSetId = rule_set_id,
        timeRemainingMs = time_remaining_ms,
        nextMatchId = next_match_id,
        nextMatchSlot = next_match_slot,
        loserNextMatchId = loser_next_match_id,
        loserNextMatchSlot = loser_next_match_slot,
        startedAt = started_at,
        endedAt = ended_at,
        createdAt = created_at,
        updatedAt = updated_at
    )

fun DbScoreEvent.toDomain(): DomainScoreEvent =
    DomainScoreEvent(
        id = id,
        matchId = match_id,
        athleteId = athlete_id,
        eventType = ScoreEventType.valueOf(event_type),
        points = points.toInt(),
        scoringAction = scoring_action,
        penaltyNumber = penalty_number?.toInt(),
        penaltyConsequence = penalty_consequence?.let { PenaltyConsequence.valueOf(it) },
        undoneEventId = undone_event_id,
        matchTimeRemainingMs = match_time_remaining_ms,
        timestamp = timestamp,
        isActive = is_active == 1L
    )

fun DbRuleSet.toDomain(): DomainRuleSet =
    DomainRuleSet(
        id = id,
        name = name,
        sportType = sport_type,
        federation = federation,
        matchDurationSeconds = match_duration_seconds.toInt(),
        rounds = rounds.toInt(),
        pointDefinitions = dbJson.decodeFromString(point_definitions),
        tiebreakerChain = dbJson.decodeFromString(tiebreaker_chain),
        penaltyEscalation = dbJson.decodeFromString(penalty_escalation),
        winConditions = dbJson.decodeFromString(win_conditions),
        usesAdvantages = uses_advantages == 1L,
        usesPenalties = uses_penalties == 1L,
        holdTimeRequired = hold_time_required == 1L,
        defaultHoldTimeSeconds = default_hold_time_seconds?.toInt(),
        hasOvertime = has_overtime == 1L,
        overtimeDurationSeconds = overtime_duration_seconds?.toInt() ?: 0,
        refereeDecisionPanelSize = referee_decision_panel_size.toInt(),
        allowScoringWhilePaused = allow_scoring_while_paused == 1L,
        isDefault = is_default == 1L,
        createdAt = created_at,
        updatedAt = updated_at
    )

fun DbFightCard.toDomain(): DomainFightCard =
    DomainFightCard(
        id = id,
        divisionId = division_id,
        name = name,
        status = FightCardStatus.valueOf(status),
        currentMatchOrder = current_match_order.toInt(),
        totalMatches = total_matches.toInt(),
        notes = notes,
        createdAt = created_at,
        updatedAt = updated_at
    )

fun DbMatchConfig.toDomain(): DomainMatchConfig =
    DomainMatchConfig(
        id = id,
        matchId = match_id,
        durationSeconds = duration_seconds.toInt(),
        overtimeSeconds = overtime_seconds.toInt(),
        rounds = rounds.toInt(),
        pointDefinitionsOverride = point_definitions_override?.let { dbJson.decodeFromString(it) },
        tiebreakerChainOverride = tiebreaker_chain_override?.let { dbJson.decodeFromString(it) },
        penaltyEscalationOverride = penalty_escalation_override?.let { dbJson.decodeFromString(it) },
        usesAdvantages = uses_advantages == 1L,
        usesPenalties = uses_penalties == 1L,
        allowScoringWhilePaused = allow_scoring_while_paused == 1L,
        holdTimeRequired = hold_time_required == 1L,
        defaultHoldTimeSeconds = default_hold_time_seconds?.toInt(),
        sourceRuleSetId = source_rule_set_id,
        isCustom = is_custom == 1L,
        createdAt = created_at,
        updatedAt = updated_at
    )

fun GetNextFightCardMatch.toDomain(): DomainMatchRecord =
    DomainMatchRecord(
        id = id,
        divisionId = division_id,
        round = round.toInt(),
        matchNumber = match_number.toInt(),
        bracketPosition = bracket_position,
        redAthleteId = red_athlete_id,
        blueAthleteId = blue_athlete_id,
        state = MatchState.valueOf(state),
        redScore = red_score.toInt(),
        blueScore = blue_score.toInt(),
        redAdvantages = red_advantages.toInt(),
        blueAdvantages = blue_advantages.toInt(),
        redPenalties = red_penalties.toInt(),
        bluePenalties = blue_penalties.toInt(),
        winnerId = winner_id,
        winMethod = win_method?.let { WinMethod.valueOf(it) },
        fightCardOrder = fight_card_order.toInt(),
        matNumber = mat_number?.toInt(),
        matchConfigId = match_config_id,
        ruleSetId = rule_set_id,
        timeRemainingMs = time_remaining_ms,
        nextMatchId = next_match_id,
        nextMatchSlot = next_match_slot,
        loserNextMatchId = loser_next_match_id,
        loserNextMatchSlot = loser_next_match_slot,
        startedAt = started_at,
        endedAt = ended_at,
        createdAt = created_at,
        updatedAt = updated_at
    )

fun GetFightCard.toFightCardMatch(): FightCardMatch {
    val match = DomainMatchRecord(
        id = id,
        divisionId = division_id,
        round = round.toInt(),
        matchNumber = match_number.toInt(),
        bracketPosition = bracket_position,
        redAthleteId = red_athlete_id,
        blueAthleteId = blue_athlete_id,
        state = MatchState.valueOf(state),
        redScore = red_score.toInt(),
        blueScore = blue_score.toInt(),
        redAdvantages = red_advantages.toInt(),
        blueAdvantages = blue_advantages.toInt(),
        redPenalties = red_penalties.toInt(),
        bluePenalties = blue_penalties.toInt(),
        winnerId = winner_id,
        winMethod = win_method?.let { WinMethod.valueOf(it) },
        fightCardOrder = fight_card_order.toInt(),
        matNumber = mat_number?.toInt(),
        matchConfigId = match_config_id,
        ruleSetId = rule_set_id,
        timeRemainingMs = time_remaining_ms,
        nextMatchId = next_match_id,
        nextMatchSlot = next_match_slot,
        loserNextMatchId = loser_next_match_id,
        loserNextMatchSlot = loser_next_match_slot,
        startedAt = started_at,
        endedAt = ended_at,
        createdAt = created_at,
        updatedAt = updated_at
    )
    return FightCardMatch(
        match = match,
        redFirstName = red_first_name,
        redLastName = red_last_name,
        redClub = red_club,
        blueFirstName = blue_first_name,
        blueLastName = blue_last_name,
        blueClub = blue_club
    )
}
