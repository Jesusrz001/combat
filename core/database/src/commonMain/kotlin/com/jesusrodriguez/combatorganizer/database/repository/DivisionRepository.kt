package com.jesusrodriguez.combatorganizer.database.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.jesusrodriguez.combatorganizer.core.domain.model.*
import com.jesusrodriguez.combatorganizer.database.util.*
import com.jesusrodriguez.combatorganizer.db.CombatBracketDatabase
import com.jesusrodriguez.combatorganizer.db.GetByDivision
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class DivisionRepository(
    private val database: CombatBracketDatabase
) {
    private val divisionQueries = database.divisionQueries
    private val daQueries = database.divisionAthleteQueries

    fun observeByTournament(tournamentId: String): Flow<List<Division>> =
        divisionQueries.getByTournament(tournamentId)
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { list -> list.map { it.toDomain() } }

    fun observeAthletesByDivision(divisionId: String): Flow<List<GetByDivision>> =
        daQueries.getByDivision(divisionId)
            .asFlow()
            .mapToList(Dispatchers.IO)

    fun observeById(id: String): Flow<Division?> =
        divisionQueries.getById(id)
            .asFlow()
            .mapToOneOrNull(Dispatchers.IO)
            .map { it?.toDomain() }

    suspend fun insert(division: Division): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val now = currentTimeMillis()
            divisionQueries.insert(
                id = division.id,
                tournament_id = division.tournamentId,
                name = division.name,
                bracket_type = division.bracketType.name,
                status = division.status.name,
                rule_set_id = division.ruleSetId,
                weight_class_kg = division.weightClassKg,
                gender = division.gender?.name,
                belt_rank = division.beltRank?.name,
                age_category = division.ageCategory,
                display_order = division.displayOrder.toLong(),
                created_at = now,
                updated_at = now
            )
        }
    }

    suspend fun addAthlete(
        divisionId: String,
        athleteId: String,
        seed: Int = 0
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val now = currentTimeMillis()
            daQueries.insert(
                division_id = divisionId,
                athlete_id = athleteId,
                seed = seed.toLong(),
                checked_in = 0,
                check_in_time = null,
                actual_weight_kg = null,
                weigh_in_status = WeighInStatus.PENDING.name,
                payment_status = PaymentStatus.UNPAID.name,
                created_at = now,
                updated_at = now
            )
        }
    }

    suspend fun checkInAthlete(divisionId: String, athleteId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val now = currentTimeMillis()
                daQueries.checkIn(
                    check_in_time = now,
                    updated_at = now,
                    division_id = divisionId,
                    athlete_id = athleteId
                )
            }
        }

    suspend fun undoCheckIn(divisionId: String, athleteId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                daQueries.undoCheckIn(
                    updated_at = currentTimeMillis(),
                    division_id = divisionId,
                    athlete_id = athleteId
                )
            }
        }

    suspend fun recordWeighIn(
        divisionId: String,
        athleteId: String,
        actualWeightKg: Double,
        status: WeighInStatus
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            daQueries.recordWeighIn(
                actual_weight_kg = actualWeightKg,
                weigh_in_status = status.name,
                updated_at = currentTimeMillis(),
                division_id = divisionId,
                athlete_id = athleteId
            )
        }
    }

    suspend fun updatePaymentStatus(
        divisionId: String,
        athleteId: String,
        status: PaymentStatus
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            daQueries.updatePaymentStatus(
                payment_status = status.name,
                updated_at = currentTimeMillis(),
                division_id = divisionId,
                athlete_id = athleteId
            )
        }
    }

    suspend fun getDivisionReadiness(divisionId: String): Result<DivisionReadiness?> =
        withContext(Dispatchers.IO) {
            runCatching {
                daQueries.divisionReadiness(divisionId).executeAsOneOrNull()?.let { row ->
                    DivisionReadiness(
                        divisionId = row.division_id,
                        totalAthletes = row.total_athletes,
                        checkedInCount = row.checked_in_count,
                        weighInPassedCount = row.weigh_in_passed_count,
                        weighInFailedCount = row.weigh_in_failed_count,
                        paidCount = row.paid_count
                    )
                }
            }
        }

    suspend fun isReadyForBracket(divisionId: String): Result<Boolean> =
        withContext(Dispatchers.IO) {
            runCatching {
                val row = daQueries.isReadyForBracket(divisionId).executeAsOneOrNull()
                    ?: return@runCatching false
                row.total > 0 && row.total == row.checked_in
            }
        }

    suspend fun removeAthlete(divisionId: String, athleteId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                daQueries.deleteByDivisionAndAthlete(divisionId, athleteId)
            }
        }
}
