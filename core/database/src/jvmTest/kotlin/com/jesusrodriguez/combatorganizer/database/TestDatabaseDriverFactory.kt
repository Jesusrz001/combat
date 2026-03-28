package com.jesusrodriguez.combatorganizer.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.jesusrodriguez.combatorganizer.db.CombatBracketDatabase

object TestDatabaseDriverFactory {
    fun createInMemoryDriver(): SqlDriver {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        CombatBracketDatabase.Schema.create(driver)
        return driver
    }
}

fun createTestDatabase(): CombatBracketDatabase {
    return CombatBracketDatabase(TestDatabaseDriverFactory.createInMemoryDriver())
}
