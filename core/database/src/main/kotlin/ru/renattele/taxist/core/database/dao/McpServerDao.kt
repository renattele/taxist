package ru.renattele.taxist.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import ru.renattele.taxist.core.database.entity.McpServerEntity

@Dao
interface McpServerDao {
  @Query("SELECT * FROM mcp_servers ORDER BY name ASC")
  fun getAllServers(): Flow<List<McpServerEntity>>

  @Query("SELECT * FROM mcp_servers WHERE isEnabled = 1 ORDER BY name ASC")
  fun getEnabledServers(): Flow<List<McpServerEntity>>

  @Query("SELECT * FROM mcp_servers WHERE id = :id")
  suspend fun getServerById(id: String): McpServerEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertServer(server: McpServerEntity)

  @Update
  suspend fun updateServer(server: McpServerEntity)

  @Delete
  suspend fun deleteServer(server: McpServerEntity)
}
