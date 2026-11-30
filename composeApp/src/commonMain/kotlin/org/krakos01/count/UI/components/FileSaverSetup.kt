package org.krakos01.count.UI.components

import androidx.compose.runtime.Composable
import java.io.OutputStream

@Composable
expect fun FileSaverSetup(
    onSave: (OutputStream) -> Unit,
    onDismiss: () -> Unit,
    launchSaver: Boolean,
    fileName: String = "count_export.csv"
)
