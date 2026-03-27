package com.jesusrodriguez.combatorganizer.core.domain.model

enum class TournamentStatus {
    CREATED, REGISTRATION, CHECK_IN, IN_PROGRESS, COMPLETED, CANCELLED
}

enum class BracketType {
    SUPERFIGHT, SINGLE_ELIMINATION, DOUBLE_ELIMINATION
}

enum class DivisionStatus {
    CREATED, CHECK_IN, READY, IN_PROGRESS, COMPLETED
}

enum class MatchState {
    PENDING, READY, RUNNING, PAUSED, ENDED, BYE, CANCELLED
}

enum class WinMethod {
    POINTS, SUBMISSION, DQ, REFEREE_DECISION, WO, INJURY
}

enum class BeltRank {
    WHITE, BLUE, PURPLE, BROWN, BLACK
}

enum class Gender {
    MALE, FEMALE
}

enum class WeighInStatus {
    PENDING, PASSED, FAILED, MOVED
}

enum class PaymentStatus {
    UNPAID, PAID, WAIVED, REFUNDED
}

enum class ScoreEventType {
    POINT, ADVANTAGE, PENALTY, UNDO
}

enum class PenaltyConsequence {
    WARNING, OPPONENT_ADVANTAGE, OPPONENT_POINTS, DISQUALIFICATION
}

enum class FightCardStatus {
    DRAFT, FINALIZED, IN_PROGRESS, COMPLETED
}
