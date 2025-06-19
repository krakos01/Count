package org.krakos01.count.di

import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import org.krakos01.count.Data.CountDatabase
import org.krakos01.count.Data.ItemDao
import org.krakos01.count.CountViewModel

fun commonModule(): Module = module {
    single<ItemDao> { get<CountDatabase>().getItemDao() }
    singleOf(::CountViewModel)
}