package org.krakos01.count.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import org.koin.core.module.Module
import org.koin.dsl.module
import org.krakos01.count.Data.CountDatabase
import org.krakos01.count.Data.ItemDao
import org.krakos01.count.Data.ItemRepository
import org.krakos01.count.Data.ItemRepositoryImpl
import org.krakos01.count.Data.getDataStorePreferences
import org.krakos01.count.Data.getDatabase
import org.krakos01.count.Data.getDatabaseBuilder

actual fun platformModule(): Module = module {
    single<CountDatabase> {
        val builder = getDatabaseBuilder(context = get())
        getDatabase(builder)
    }

    single<ItemDao> {
        get<CountDatabase>().getItemDao()
    }

    single<ItemRepository> {
        ItemRepositoryImpl(get())
    }

    single<DataStore<Preferences>> { getDataStorePreferences(context = get()) }
}

