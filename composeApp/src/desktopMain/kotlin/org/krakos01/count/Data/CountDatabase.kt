package org.krakos01.count.Data

import androidx.room.Room
import androidx.room.RoomDatabase
import java.io.File

fun getDatabaseBuilder(): RoomDatabase.Builder<CountDatabase> {
    // Create the database directory if it doesn't exist
    val dataHome = System.getenv("XDG_DATA_HOME")
        ?: (System.getProperty("user.home") + "/.local/share")
    val dbDir = File(dataHome, "Count")
    if (!dbDir.exists()) dbDir.mkdirs()

    val dbFile = File(dbDir, "count_database.db")

    return Room.databaseBuilder<CountDatabase>(
        name = dbFile.absolutePath
    )
}