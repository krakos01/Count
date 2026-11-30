package org.krakos01.count.UI.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import java.io.OutputStream

@Composable
actual fun FileSaverSetup(
    onSave: (OutputStream) -> Unit,
    onDismiss: () -> Unit,
    launchSaver: Boolean,
    fileName: String
) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                onSave(outputStream)
            }
        }
        onDismiss()
    }

    LaunchedEffect(launchSaver) {
        if (launchSaver) {
            launcher.launch(fileName)
        }
    }
}
