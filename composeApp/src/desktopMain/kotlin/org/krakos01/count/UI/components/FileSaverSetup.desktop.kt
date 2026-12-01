package org.krakos01.count.UI.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

@Composable
actual fun FileSaverSetup(
    onSave: (OutputStream) -> Unit,
    onDismiss: () -> Unit,
    launchSaver: Boolean,
    fileName: String
) {
    LaunchedEffect(launchSaver) {
        if (launchSaver) {
            try {
                val dialog = FileDialog(null as Frame?, "Export CSV", FileDialog.SAVE).apply {
                    file = fileName
                    isVisible = true
                }
                if (dialog.directory != null && dialog.file != null) {
                    val file = File(dialog.directory, dialog.file)
                    FileOutputStream(file).use { outputStream ->
                        onSave(outputStream)
                    }
                }
            } catch (e: Exception) {
                println("Error saving file: ${e.message}")
            } finally {
                onDismiss()
            }
        }
    }
}
