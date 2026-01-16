package org.krakos01.count.Data.datastore

import androidx.datastore.preferences.core.stringPreferencesKey

object UserPreferenceKeys {
    val THEME_SETTING = stringPreferencesKey("theme_setting")
    val SORT_ORDER = stringPreferencesKey("sort_order")
}