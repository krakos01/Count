package org.krakos01.count.UI

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.ui.tooling.preview.Preview

@Preview
@Composable
fun ConfirmDialogPreview() {
    ConfirmDialog(
        title = "Title",
        description = "Description",
        onDismiss = {},
        onConfirm = {}
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmDialog(
    title: String,
    description: String? = "",
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    BasicAlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier
    ) {
        ElevatedCard {
            Column(
                modifier = Modifier.padding(24.dp)
            ) {
                // Title
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                // Description
                if (!description.isNullOrEmpty())
                    Text(description, style = MaterialTheme.typography.bodyMedium)


                // todo: Remember user's decision checkbutton

                // Buttons
                CancelConfirmButtons(onDismiss) {
                    onConfirm()
                    onDismiss()
                }
            }
        }
    }
}
