package org.krakos01.count.di

import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import org.krakos01.count.CountViewModel
import org.krakos01.count.Data.CsvRepository
import org.krakos01.count.Data.ItemRepository
import org.krakos01.count.Data.ItemRepositoryImpl
import org.krakos01.count.Data.datastore.UserPreferenceRepository
import org.krakos01.count.UI.theme.ThemeStateHolder

fun commonModule(): Module = module {
    single<ItemRepository> { ItemRepositoryImpl(get()) }
    single<CsvRepository> { CsvRepository() }
    singleOf(::CountViewModel)
    singleOf(::UserPreferenceRepository)
    singleOf(::ThemeStateHolder)
}
