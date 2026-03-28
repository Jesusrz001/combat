package com.jesusrodriguez.combatorganizer.database.di

import com.jesusrodriguez.combatorganizer.core.domain.bracket.AdvanceWinnerInBracket
import com.jesusrodriguez.combatorganizer.core.domain.bracket.BracketMatchPort
import com.jesusrodriguez.combatorganizer.core.domain.bracket.GenerateSingleEliminationBracket
import com.jesusrodriguez.combatorganizer.core.domain.model.*
import com.jesusrodriguez.combatorganizer.database.DatabaseDriverFactory
import com.jesusrodriguez.combatorganizer.database.repository.*
import com.jesusrodriguez.combatorganizer.database.repository.BracketMatchAdapter
import com.jesusrodriguez.combatorganizer.database.util.currentTimeMillis
import com.jesusrodriguez.combatorganizer.database.util.dbJson
import com.jesusrodriguez.combatorganizer.db.CombatBracketDatabase
import kotlinx.serialization.encodeToString
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import org.koin.dsl.module

@OptIn(ExperimentalUuidApi::class)
val databaseModule = module {
    single {
        val driverFactory: DatabaseDriverFactory = get()
        CombatBracketDatabase(driverFactory.createDriver())
    }

    single { TournamentRepository(get()) }
    single { AthleteRepository(get()) }
    single { DivisionRepository(get()) }
    single { MatchRepository(get()) }
    single { ScoreEventRepository(get()) }
    single { RuleSetRepository(get()) }
    single { FightCardRepository(get()) }
    single { MatchConfigRepository(get()) }

    // Bracket infrastructure
    single<BracketMatchPort> { BracketMatchAdapter(get()) }

    // Bracket use cases
    factory {
        GenerateSingleEliminationBracket(
            idGenerator = { Uuid.random().toString() },
            clock = { currentTimeMillis() }
        )
    }
    factory { AdvanceWinnerInBracket(get()) }
}

/**
 * Seeds the IBJJF default rule set on first launch.
 * Call this after Koin is started and the database is created.
 * Idempotent — checks for existing defaults before inserting.
 */
suspend fun seedDefaultRuleSets(ruleSetRepository: RuleSetRepository) {
    val existing = ruleSetRepository.getDefaultForSport("BJJ")
    if (existing.getOrNull() != null) return

    val ibjjfRuleSet = RuleSet(
        id = "ibjjf-default",
        name = "IBJJF Standard",
        sportType = "BJJ",
        federation = "IBJJF",
        matchDurationSeconds = 300,
        rounds = 1,
        pointDefinitions = listOf(
            PointDefinition(id = "takedown", name = "Takedown", points = 2, holdTimeSeconds = 3, category = "POSITION"),
            PointDefinition(id = "sweep", name = "Sweep", points = 2, holdTimeSeconds = 3, category = "POSITION"),
            PointDefinition(id = "knee-on-belly", name = "Knee on Belly", points = 2, holdTimeSeconds = 3, category = "POSITION"),
            PointDefinition(id = "guard-pass", name = "Guard Pass", points = 3, holdTimeSeconds = 3, category = "POSITION"),
            PointDefinition(id = "mount", name = "Mount", points = 4, holdTimeSeconds = 3, category = "POSITION"),
            PointDefinition(id = "back-control", name = "Back Control", points = 4, holdTimeSeconds = 3, category = "POSITION"),
            PointDefinition(id = "advantage", name = "Advantage", points = 0, isTiebreaker = true, category = "ADVANTAGE")
        ),
        tiebreakerChain = listOf(
            TiebreakerStep(priority = 1, metric = "POINTS", higherWins = true),
            TiebreakerStep(priority = 2, metric = "ADVANTAGES", higherWins = true),
            TiebreakerStep(priority = 3, metric = "PENALTIES", higherWins = false),
            TiebreakerStep(priority = 4, metric = "REFEREE_DECISION", higherWins = true)
        ),
        penaltyEscalation = listOf(
            PenaltyEscalationStep(penaltyNumber = 1, consequence = "WARNING"),
            PenaltyEscalationStep(penaltyNumber = 2, consequence = "OPPONENT_ADVANTAGE", opponentAdvantages = 1),
            PenaltyEscalationStep(penaltyNumber = 3, consequence = "OPPONENT_POINTS", opponentPoints = 2),
            PenaltyEscalationStep(penaltyNumber = 4, consequence = "DISQUALIFICATION")
        ),
        winConditions = listOf(
            WinCondition(id = "points", name = "Points", isInstant = false, requiresConfirmation = false, abbreviation = "PTS"),
            WinCondition(id = "submission", name = "Submission", isInstant = true, requiresConfirmation = true, abbreviation = "SUB"),
            WinCondition(id = "dq", name = "Disqualification", isInstant = true, requiresConfirmation = true, abbreviation = "DQ"),
            WinCondition(id = "referee-decision", name = "Referee Decision", isInstant = false, requiresConfirmation = true, abbreviation = "DEC"),
            WinCondition(id = "wo", name = "Walkover", isInstant = true, requiresConfirmation = true, abbreviation = "W.O."),
            WinCondition(id = "injury", name = "Injury", isInstant = true, requiresConfirmation = true, abbreviation = "INJ")
        ),
        usesAdvantages = true,
        usesPenalties = true,
        holdTimeRequired = true,
        defaultHoldTimeSeconds = 3,
        hasOvertime = false,
        overtimeDurationSeconds = 0,
        refereeDecisionPanelSize = 3,
        allowScoringWhilePaused = true,
        isDefault = true,
        createdAt = currentTimeMillis(),
        updatedAt = currentTimeMillis()
    )

    ruleSetRepository.insert(ibjjfRuleSet)
}
