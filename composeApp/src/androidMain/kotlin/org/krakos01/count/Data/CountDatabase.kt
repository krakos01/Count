@file:JvmName("CountDatabaseAndroid")

package org.krakos01.count.Data

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase

fun getDatabaseBuilder(context: Context): RoomDatabase.Builder<CountDatabase> {
    val appContext = context.applicationContext
    val dbFile = appContext.getDatabasePath("count_database.db")

    return Room.databaseBuilder<CountDatabase>(
        context = appContext,
        name = dbFile.absolutePath
    )
}