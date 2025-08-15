package org.krakos01.count.Data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import org.krakos01.count.Data.datastore.dataStoreFileName
import org.krakos01.count.Data.datastore.getDataStorePreferences

fun getDataStorePreferences(context: Context): DataStore<Preferences> = getDataStorePreferences(
    path = { context.filesDir.resolve(dataStoreFileName).absolutePath }
)