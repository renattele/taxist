package ru.renattele.taxist.core.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_3_4 = object : Migration(3, 4) {
  override fun migrate(db: SupportSQLiteDatabase) {
    db.execSQL(
      "ALTER TABLE ai_providers ADD COLUMN supportsTools INTEGER NOT NULL DEFAULT 0"
    )

    db.execSQL(
      """
      CREATE TABLE IF NOT EXISTS mcp_servers (
        id TEXT PRIMARY KEY NOT NULL,
        name TEXT NOT NULL,
        url TEXT NOT NULL,
        transportType TEXT NOT NULL,
        commandPath TEXT,
        commandArgs TEXT,
        isEnabled INTEGER NOT NULL,
        timeoutMs INTEGER NOT NULL,
        createdAt INTEGER NOT NULL
      )
      """.trimIndent()
    )

    db.execSQL(
      "CREATE INDEX IF NOT EXISTS idx_mcp_servers_enabled ON mcp_servers(isEnabled)"
    )
  }
}

val MIGRATION_4_5 = object : Migration(4, 5) {
  override fun migrate(db: SupportSQLiteDatabase) {
    db.execSQL(
      "ALTER TABLE mcp_servers ADD COLUMN headers TEXT DEFAULT NULL"
    )
  }
}
