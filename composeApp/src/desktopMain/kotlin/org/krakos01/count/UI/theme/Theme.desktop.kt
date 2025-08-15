package org.krakos01.count.UI.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import org.koin.compose.koinInject


@Composable
actual fun AppTheme(
    dynamicColor: Boolean,
    content: @Composable (() -> Unit)
) {
    val themeStateHolder: ThemeStateHolder = koinInject()
    val useDarkTheme = themeStateHolder.isDarkThemeEnabled()

    val colorScheme = when {
        useDarkTheme -> darkScheme
        else -> lightScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}