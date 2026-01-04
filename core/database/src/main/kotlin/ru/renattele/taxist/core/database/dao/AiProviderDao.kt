package ru.renattele.taxist.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import ru.renattele.taxist.core.database.entity.AiProviderEntity

@Dao
interface AiProviderDao {
  @Query("SELECT * FROM ai_providers ORDER BY displayName ASC")
  fun getAllProviders(): Flow<List<AiProviderEntity>>

  @Query("SELECT * FROM ai_providers WHERE isActive = 1 LIMIT 1")
  suspend fun getActiveProvider(): AiProviderEntity?

  @Query("SELECT * FROM ai_providers WHERE id = :id")
  suspend fun getProviderById(id: String): AiProviderEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertProvider(provider: AiProviderEntity)

  @Update
  suspend fun updateProvider(provider: AiProviderEntity)

  @Delete
  suspend fun deleteProvider(provider: AiProviderEntity)

  @Query("UPDATE ai_providers SET isActive = 0")
  suspend fun deactivateAllProviders()
}
