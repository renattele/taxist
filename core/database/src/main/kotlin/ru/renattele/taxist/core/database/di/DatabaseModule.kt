package ru.renattele.taxist.core.database.di

import android.content.Context
import androidx.room.Room
import org.koin.dsl.module
import ru.renattele.taxist.core.database.MIGRATION_3_4
import ru.renattele.taxist.core.database.MIGRATION_4_5
import ru.renattele.taxist.core.database.TaxistDatabase

fun databaseModule(applicationContext: Context) = module {
  single {
    Room.databaseBuilder(
      applicationContext,
      TaxistDatabase::class.java,
      "taxist_database"
    )
      .addMigrations(MIGRATION_3_4, MIGRATION_4_5)
      .fallbackToDestructiveMigration(dropAllTables = true)
      .build()
  }

  single { get<TaxistDatabase>().aiProviderDao() }
  single { get<TaxistDatabase>().mcpServerDao() }
}
