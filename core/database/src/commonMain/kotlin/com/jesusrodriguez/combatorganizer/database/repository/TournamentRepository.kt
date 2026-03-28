package com.jesusrodriguez.combatorganizer.database.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.jesusrodriguez.combatorganizer.core.domain.model.Tournament
import com.jesusrodriguez.combatorganizer.core.domain.model.TournamentStatus
import com.jesusrodriguez.combatorganizer.database.util.*
import com.jesusrodriguez.combatorganizer.db.CombatBracketDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class TournamentRepository(
    private val database: CombatBracketDatabase
) {
    private val queries = database.tournamentQueries

    fun observeAll(): Flow<List<Tournament>> =
        queries.selectAll()
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { list -> list.map { it.toDomain() } }

    fun observeById(id: String): Flow<Tournament?> =
        queries.getById(id)
            .asFlow()
            .mapToOneOrNull(Dispatchers.IO)
            .map { it?.toDomain() }

    suspend fun getById(id: String): Result<Tournament?> = withContext(Dispatchers.IO) {
        runCatching {
            queries.getById(id).executeAsOneOrNull()?.toDomain()
        }
    }

    suspend fun insert(tournament: Tournament): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val now = currentTimeMillis()
            queries.insert(
                id = tournament.id,
                name = tournament.name,
                sport_type = tournament.sportType,
                date = tournament.date,
                venue = tournament.venue,
                status = tournament.status.name,
                default_rule_set_id = tournament.defaultRuleSetId,
                default_bracket_type = tournament.defaultBracketType.name,
                fee_amount = tournament.feeAmount,
                created_at = now,
                updated_at = now
            )
        }
    }

    suspend fun update(tournament: Tournament): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            queries.update(
                name = tournament.name,
                sport_type = tournament.sportType,
                date = tournament.date,
                venue = tournament.venue,
                status = tournament.status.name,
                default_rule_set_id = tournament.defaultRuleSetId,
                default_bracket_type = tournament.defaultBracketType.name,
                fee_amount = tournament.feeAmount,
                updated_at = currentTimeMillis(),
                id = tournament.id
            )
        }
    }

    suspend fun updateStatus(id: String, status: TournamentStatus): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                queries.updateStatus(
                    status = status.name,
                    updated_at = currentTimeMillis(),
                    id = id
                )
            }
        }

    suspend fun delete(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching { queries.deleteById(id) }
    }
}
