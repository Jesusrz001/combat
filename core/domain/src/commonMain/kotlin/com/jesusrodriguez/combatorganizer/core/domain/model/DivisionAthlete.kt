package com.jesusrodriguez.combatorganizer.core.domain.model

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

data class DivisionAthleteWithDetails(
    val divisionAthlete: DivisionAthlete,
    val firstName: String,
    val lastName: String,
    val club: String,
    val registeredWeightKg: Double?,
    val beltRank: BeltRank,
    val gender: Gender
) {
    val fullName: String get() = "$firstName $lastName"
}

data class DivisionReadiness(
    val divisionId: String,
    val totalAthletes: Long,
    val checkedInCount: Long,
    val weighInPassedCount: Long,
    val weighInFailedCount: Long,
    val paidCount: Long
) {
    val allCheckedIn: Boolean get() = totalAthletes > 0 && checkedInCount == totalAthletes
    val isReadyForBracket: Boolean get() = allCheckedIn  // D-021: gated on check-in only
    val checkInPercentage: Float get() =
        if (totalAthletes > 0) (checkedInCount.toFloat() / totalAthletes) else 0f
}
