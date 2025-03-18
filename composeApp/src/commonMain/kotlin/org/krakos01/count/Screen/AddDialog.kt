package org.krakos01.count.Screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Divider
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

@Composable
fun AddItemDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = MaterialTheme.shapes.medium,
        ) {
            var itemName by remember { mutableStateOf("") }
            var itemGroup by remember { mutableStateOf("") }

            Column(
                modifier = Modifier
                    .padding(4.dp)
            ) {
                Text("Add Item", style = MaterialTheme.typography.h5)
                Divider()

                Text("Name", style = MaterialTheme.typography.subtitle1)
                OutlinedTextField(
                    value = itemName,
                    onValueChange = { itemName = it },
                    modifier = Modifier.fillMaxWidth()
                )

                // todo: Automatically search for existing groups + add new at the bottom
                Text("Group", style = MaterialTheme.typography.subtitle1)
                OutlinedTextField(
                    value = itemGroup,
                    onValueChange = { itemGroup = it },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}