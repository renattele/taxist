package ru.renattele.taxist.core.data.di

import android.content.Context
import org.koin.dsl.module
import ru.renattele.taxist.core.data.repository.di.repositoryModule
import ru.renattele.taxist.core.database.di.databaseModule
import ru.renattele.taxist.core.datastore.di.preferencesModule

/**
 * Unified data module that includes all data layer dependencies.
 */
fun dataModule(applicationContext: Context) = module {
  includes(
    databaseModule(applicationContext),
    repositoryModule(),
    preferencesModule()
  )
}
