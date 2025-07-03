package org.krakos01.count.UI.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import com.mohamedrejeb.calf.core.LocalPlatformContext
import com.mohamedrejeb.calf.io.readByteArray
import com.mohamedrejeb.calf.picker.FilePickerFileType
import com.mohamedrejeb.calf.picker.FilePickerSelectionMode
import com.mohamedrejeb.calf.picker.rememberFilePickerLauncher
import kotlinx.coroutines.launch
import java.io.InputStream


@Composable
fun FilePickerSetup(
    onFileSelected: (InputStream) -> Unit,
    onDismiss: () -> Unit,
    launchPicker: Boolean
){
    val scope = rememberCoroutineScope()
    val context = LocalPlatformContext.current

    val pickerLauncher = rememberFilePickerLauncher(
        type = FilePickerFileType.Text,
        selectionMode = FilePickerSelectionMode.Single,
        onResult = { files ->
            scope.launch {
                files.firstOrNull()?.let { file ->
                    onFileSelected(file.readByteArray(context).inputStream())
                }
                onDismiss()
            }
        }
    )

    LaunchedEffect(launchPicker) {
        if (launchPicker) {
            pickerLauncher.launch()
        }
    }
}

