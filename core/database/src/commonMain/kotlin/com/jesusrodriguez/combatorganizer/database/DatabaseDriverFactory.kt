package com.jesusrodriguez.combatorganizer.database

import app.cash.sqldelight.db.SqlDriver

expect class DatabaseDriverFactory {
    fun createDriver(): SqlDriver
}

object DatabaseConstants {
    const val DATABASE_NAME = "combatbracket.db"
    const val SCHEMA_VERSION = 1
}
