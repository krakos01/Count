package org.krakos01.count.Data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.krakos01.count.UI.theme.ThemeSettingOption
import org.krakos01.count.Utils.SortOrder
import java.io.IOException

class UserPreferenceRepository(
    private val dataStore: DataStore<Preferences>
) {
    val themeSetting: Flow<ThemeSettingOption> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                println("UserPreferencesRepo; Error reading preferences.; $exception")
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            ThemeSettingOption.valueOf(
                preferences[UserPreferenceKeys.THEME_SETTING] ?: ThemeSettingOption.LIGHT.name
            )
        }

    val sortOrderSetting: Flow<SortOrder> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                println("UserPreferencesRepo; Error reading preferences.; $exception")
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            SortOrder.valueOf(
                preferences[UserPreferenceKeys.SORT_ORDER] ?: SortOrder.COUNT_DESC.name
            )
        }

    suspend fun setThemeSetting(theme: ThemeSettingOption) {
        dataStore.edit { preferences ->
            preferences[UserPreferenceKeys.THEME_SETTING] = theme.name
        }
    }

    suspend fun setSortOrder(sortOrder: SortOrder) {
        dataStore.edit { preferences ->
            preferences[UserPreferenceKeys.SORT_ORDER] = sortOrder.name
        }
    }
}