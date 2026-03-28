package com.jesusrodriguez.combatorganizer.database.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.jesusrodriguez.combatorganizer.core.domain.model.FightCard
import com.jesusrodriguez.combatorganizer.database.util.*
import com.jesusrodriguez.combatorganizer.db.CombatBracketDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class FightCardRepository(
    private val database: CombatBracketDatabase
) {
    private val queries = database.fightCardQueries

    fun observeByDivision(divisionId: String): Flow<FightCard?> =
        queries.getByDivision(divisionId)
            .asFlow()
            .mapToOneOrNull(Dispatchers.IO)
            .map { it?.toDomain() }

    suspend fun getById(id: String): Result<FightCard?> = withContext(Dispatchers.IO) {
        runCatching { queries.getById(id).executeAsOneOrNull()?.toDomain() }
    }

    suspend fun insert(fightCard: FightCard): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val now = currentTimeMillis()
            queries.insert(
                id = fightCard.id,
                division_id = fightCard.divisionId,
                name = fightCard.name,
                status = fightCard.status.name,
                current_match_order = fightCard.currentMatchOrder.toLong(),
                total_matches = fightCard.totalMatches.toLong(),
                notes = fightCard.notes,
                created_at = now,
                updated_at = now
            )
        }
    }

    suspend fun update(fightCard: FightCard): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            queries.update(
                name = fightCard.name,
                status = fightCard.status.name,
                current_match_order = fightCard.currentMatchOrder.toLong(),
                total_matches = fightCard.totalMatches.toLong(),
                notes = fightCard.notes,
                updated_at = currentTimeMillis(),
                id = fightCard.id
            )
        }
    }

    suspend fun advanceToNextMatch(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            queries.advanceToNextMatch(currentTimeMillis(), id)
        }
    }

    suspend fun delete(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching { queries.deleteById(id) }
    }
}
