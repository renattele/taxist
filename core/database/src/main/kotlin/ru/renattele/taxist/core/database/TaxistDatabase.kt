package ru.renattele.taxist.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import ru.renattele.taxist.core.database.dao.AiProviderDao
import ru.renattele.taxist.core.database.dao.McpServerDao
import ru.renattele.taxist.core.database.entity.AiProviderEntity
import ru.renattele.taxist.core.database.entity.McpServerEntity

@Database(
  entities = [
    AiProviderEntity::class,
    McpServerEntity::class
  ],
  version = 5,
  exportSchema = false
)
@TypeConverters(TransportTypeConverter::class)
abstract class TaxistDatabase : RoomDatabase() {
  abstract fun aiProviderDao(): AiProviderDao
  abstract fun mcpServerDao(): McpServerDao
}
