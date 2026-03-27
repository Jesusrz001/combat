package com.jesusrodriguez.combatorganizer.model

data class Tournament(
    val id: String,
    val name: String,
    val date: String,
    val venue: String,
    val athletes: Int,
    val divisions: Int,
    val status: TournamentStatus,
)

enum class TournamentStatus { IN_PROGRESS, UPCOMING }

data class Division(
    val id: String,
    val name: String,
    val rounds: List<Round>,
)

data class Round(
    val name: String,
    val matches: List<Match>,
)

data class Match(
    val id: Int,
    val redCorner: String,
    val redGym: String? = null,
    val blueCorner: String,
    val blueGym: String? = null,
    val status: MatchStatus,
    val redScore: String? = null,
    val blueScore: String? = null,
    val winner: Corner? = null,
    val timeRemaining: String? = null,
    val note: String? = null,
)

enum class MatchStatus { COMPLETED, IN_PROGRESS, PENDING, WAITING, BYE }

enum class Corner { RED, BLUE }

data class Score(
    val points: Int = 0,
    val advantages: Int = 0,
    val penalties: Int = 0,
)

data class HistoryEntry(
    val corner: Corner,
    val type: ScoreType,
    val action: String = "",
    val value: Int,
)

enum class ScoreType { POINTS, ADVANTAGE, PENALTY }

enum class MatchState { RUNNING, PAUSED, PENDING }

enum class WinMethod {
    POINTS, SUBMISSION, DQ, REFEREE_DECISION, WALKOVER, INJURY;

    val displayName: String
        get() = when (this) {
            POINTS -> "Points"
            SUBMISSION -> "Submission"
            DQ -> "Disqualification"
            REFEREE_DECISION -> "Referee Decision"
            WALKOVER -> "Walkover"
            INJURY -> "Injury"
        }
}

data class BJJAction(
    val label: String,
    val points: Int,
)

val DEFAULT_BJJ_ACTIONS = listOf(
    BJJAction("Takedown", 2),
    BJJAction("Sweep", 2),
    BJJAction("Guard Pass", 3),
    BJJAction("Mount", 4),
    BJJAction("Back Control", 4),
    BJJAction("Advantage", 0),
)

data class ScoringAction(
    val name: String,
    val points: Int,
    val enabled: Boolean = true,
)

data class MatchConfig(
    val preset: String = "ibjjf-white",
    val duration: Int = 300,
    val actions: List<ScoringAction> = DEFAULT_SCORING_ACTIONS,
    val tiebreakerOrder: List<String> = DEFAULT_TIEBREAKER_ORDER,
    val penaltyEscalation: List<String> = DEFAULT_PENALTY_ESCALATION,
)

data class Preset(
    val id: String,
    val label: String,
    val duration: Int,
)

val MATCH_PRESETS = listOf(
    Preset("ibjjf-white", "IBJJF White Belt", 300),
    Preset("ibjjf-blue", "IBJJF Blue Belt", 300),
    Preset("ibjjf-black", "IBJJF Black Belt", 600),
    Preset("custom", "Custom", 300),
)

val DEFAULT_SCORING_ACTIONS = listOf(
    ScoringAction("Takedown", 2),
    ScoringAction("Sweep", 2),
    ScoringAction("Guard Pass", 3),
    ScoringAction("Mount", 4),
    ScoringAction("Back Control", 4),
    ScoringAction("Knee on Belly", 2, enabled = false),
)

val DEFAULT_TIEBREAKER_ORDER = listOf("Points", "Advantages", "Penalties", "Referee Decision")

val DEFAULT_PENALTY_ESCALATION = listOf(
    "1st: Warning",
    "2nd: Opp Advantage",
    "3rd: Opp 2pts",
    "4th: DQ",
)

data class WinnerResult(
    val winner: Corner?,
    val reason: String,
) {
    val isTied: Boolean get() = winner == null
}

fun determineWinner(redScore: Score, blueScore: Score): WinnerResult {
    if (redScore.points > blueScore.points) return WinnerResult(Corner.RED, "Points")
    if (blueScore.points > redScore.points) return WinnerResult(Corner.BLUE, "Points")
    if (redScore.advantages > blueScore.advantages) return WinnerResult(Corner.RED, "Advantages")
    if (blueScore.advantages > redScore.advantages) return WinnerResult(Corner.BLUE, "Advantages")
    if (redScore.penalties < blueScore.penalties) return WinnerResult(Corner.RED, "Penalties")
    if (blueScore.penalties < redScore.penalties) return WinnerResult(Corner.BLUE, "Penalties")
    return WinnerResult(null, "Referee Decision Required")
}

data class DivisionResult(
    val place: Int,
    val name: String,
    val club: String,
    val medal: Medal? = null,
)

enum class Medal { GOLD, SILVER, BRONZE }
