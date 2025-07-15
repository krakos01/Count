@file:JvmName("CountDatabaseCommon")
@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package org.krakos01.count.Data

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.TypeConverters
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.runBlocking
import org.krakos01.count.Model.Item
import org.krakos01.count.RoomConverters.DateTimeConverters

@Database(entities = [Item::class], version = 4)
@TypeConverters(DateTimeConverters::class)
@ConstructedBy(CountDatabaseConstructor::class)
abstract class CountDatabase : RoomDatabase() {
    abstract fun getItemDao(): ItemDao
}


@Suppress("NO_ACTUAL_FOR_EXPECT")
expect object CountDatabaseConstructor: RoomDatabaseConstructor<CountDatabase> {
    override fun initialize(): CountDatabase
}

private var INSTANCE: CountDatabase? = null

fun getDatabase(builder: RoomDatabase.Builder<CountDatabase>): CountDatabase {
    return INSTANCE ?: runBlocking {
        builder
            .fallbackToDestructiveMigration(true)
            .setDriver(BundledSQLiteDriver())
            .build()
            .also { INSTANCE = it }
    }
}