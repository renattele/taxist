package ru.renattele.taxist.core.datastore.di

import org.koin.dsl.module
import ru.renattele.taxist.core.datastore.PreferencesDataSource
import ru.renattele.taxist.core.datastore.PreferencesRepositoryImpl
import ru.renattele.taxist.core.domain.repository.PreferencesRepository

/**
 * Koin module for preferences layer dependencies.
 */
fun preferencesModule() = module {
  // DataSource
  single {
    PreferencesDataSource(
      context = get()
    )
  }

  // Repository
  single<PreferencesRepository> {
    PreferencesRepositoryImpl(
      dataSource = get()
    )
  }
}
