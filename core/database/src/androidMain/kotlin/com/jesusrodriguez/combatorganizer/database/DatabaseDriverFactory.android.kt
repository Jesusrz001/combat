package com.jesusrodriguez.combatorganizer.database

import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.jesusrodriguez.combatorganizer.db.CombatBracketDatabase

actual class DatabaseDriverFactory(
    private val context: Context
) {
    actual fun createDriver(): SqlDriver {
        return AndroidSqliteDriver(
            schema = CombatBracketDatabase.Schema,
            context = context,
            name = DatabaseConstants.DATABASE_NAME,
            callback = object : AndroidSqliteDriver.Callback(CombatBracketDatabase.Schema) {
                override fun onOpen(db: SupportSQLiteDatabase) {
                    db.execSQL("PRAGMA foreign_keys = ON;")
                }
            }
        )
    }
}
