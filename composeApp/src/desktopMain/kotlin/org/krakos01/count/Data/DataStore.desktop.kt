package org.krakos01.count.Data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import org.krakos01.count.Data.datastore.dataStoreFileName
import org.krakos01.count.Data.datastore.getDataStorePreferences
import java.io.File

fun getDataStorePreferences(): DataStore<Preferences> = getDataStorePreferences(
    path = {
        val file = File(System.getProperty("~/Dokumenty/CountApp"), dataStoreFileName)
        file.absolutePath
    }
)