package com.jesusrodriguez.combatorganizer.database.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.jesusrodriguez.combatorganizer.core.domain.model.Athlete
import com.jesusrodriguez.combatorganizer.database.util.*
import com.jesusrodriguez.combatorganizer.db.CombatBracketDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class AthleteRepository(
    private val database: CombatBracketDatabase
) {
    private val queries = database.athleteQueries

    fun observeAll(): Flow<List<Athlete>> =
        queries.selectAll()
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { list -> list.map { it.toDomain() } }

    fun observeById(id: String): Flow<Athlete?> =
        queries.getById(id)
            .asFlow()
            .mapToOneOrNull(Dispatchers.IO)
            .map { it?.toDomain() }

    fun searchByName(query: String): Flow<List<Athlete>> =
        queries.searchByName(query, query)
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { list -> list.map { it.toDomain() } }

    suspend fun getById(id: String): Result<Athlete?> = withContext(Dispatchers.IO) {
        runCatching { queries.getById(id).executeAsOneOrNull()?.toDomain() }
    }

    suspend fun insert(athlete: Athlete): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val now = currentTimeMillis()
            queries.insert(
                id = athlete.id,
                first_name = athlete.firstName,
                last_name = athlete.lastName,
                club = athlete.club,
                weight_kg = athlete.weightKg,
                belt_rank = athlete.beltRank.name,
                birth_date = athlete.birthDate,
                gender = athlete.gender.name,
                created_at = now,
                updated_at = now
            )
        }
    }

    suspend fun insertAll(athletes: List<Athlete>): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val now = currentTimeMillis()
            database.transaction {
                athletes.forEach { athlete ->
                    queries.insert(
                        id = athlete.id,
                        first_name = athlete.firstName,
                        last_name = athlete.lastName,
                        club = athlete.club,
                        weight_kg = athlete.weightKg,
                        belt_rank = athlete.beltRank.name,
                        birth_date = athlete.birthDate,
                        gender = athlete.gender.name,
                        created_at = now,
                        updated_at = now
                    )
                }
            }
        }
    }

    suspend fun update(athlete: Athlete): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            queries.update(
                first_name = athlete.firstName,
                last_name = athlete.lastName,
                club = athlete.club,
                weight_kg = athlete.weightKg,
                belt_rank = athlete.beltRank.name,
                birth_date = athlete.birthDate,
                gender = athlete.gender.name,
                updated_at = currentTimeMillis(),
                id = athlete.id
            )
        }
    }

    suspend fun delete(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching { queries.deleteById(id) }
    }
}
