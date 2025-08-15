package org.krakos01.count.UI.theme


import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import org.krakos01.count.Data.datastore.UserPreferenceRepository

class ThemeStateHolder(private val userPreferenceRepository: UserPreferenceRepository) {
    @Composable
    fun isDarkThemeEnabled(): Boolean {
        val currentThemeSetting by userPreferenceRepository.themeSetting.collectAsState(
            ThemeSettingOption.LIGHT)

        return when (currentThemeSetting) {
            ThemeSettingOption.LIGHT -> false
            ThemeSettingOption.DARK -> true
        }

    }
}