package com.jesusrodriguez.combatorganizer.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.jesusrodriguez.combatorganizer.db.CombatBracketDatabase
import java.io.File
import java.util.Properties

actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver {
        val dbDir = File(System.getProperty("user.home"), ".combatbracket")
        dbDir.mkdirs()
        val dbFile = File(dbDir, DatabaseConstants.DATABASE_NAME)
        val isNewDb = !dbFile.exists()

        val driver = JdbcSqliteDriver(
            url = "jdbc:sqlite:${dbFile.absolutePath}",
            properties = Properties().apply {
                put("journal_mode", "wal")
                put("foreign_keys", "true")
            }
        )

        if (isNewDb) {
            CombatBracketDatabase.Schema.create(driver)
        }

        return driver
    }
}
