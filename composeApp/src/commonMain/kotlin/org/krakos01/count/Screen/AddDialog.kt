@file:OptIn(ExperimentalMaterial3Api::class)

package org.krakos01.count.Screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.krakos01.count.Model.Group
import org.krakos01.count.Model.Item

@Composable
fun AddItemDialog(
    onDismiss: () -> Unit,
    onConfirm: (Item) -> Unit
) {
    BasicAlertDialog(
        onDismissRequest = onDismiss,
    ) {
        var itemName by remember { mutableStateOf("") }
        var itemGroup by remember { mutableStateOf("") }

        ElevatedCard(
            modifier = Modifier.padding(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(4.dp)
            ) {
                Text("Add Item", style = MaterialTheme.typography.bodyLarge)
                HorizontalDivider()

                OutlinedTextField(
                    value = itemName,
                    onValueChange = { itemName = it },
                    label = { Text("Name", style = MaterialTheme.typography.bodySmall) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                )

                // todo: Automatically search for existing groups + add new at the bottom
                OutlinedTextField(
                    value = itemGroup,
                    onValueChange = { itemGroup = it },
                    label = { Text("Group", style = MaterialTheme.typography.bodySmall) },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                )

                CancelAddButtonsEqualWidth(onDismiss) {
                    val group = Group.findByName(itemGroup)
                    // Create new item
                    val newItem = Item(name = itemName, group = group)
                    // Add item
                    onConfirm(newItem)
                    onDismiss()
                }
            }
        }
    }
}


@Composable
fun CancelAddButtonsEqualWidth(onCancel: () -> Unit, onAdd: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.End
    ) {
        OutlinedButton(
            onClick = onCancel,
            modifier = Modifier.weight(1f)
        ) {
            Text("Cancel")
        }
        Spacer(modifier = Modifier.width(8.dp))
        Button(
            onClick = onAdd,
            modifier = Modifier.weight(1f)
        ) {
            Text("Add")
        }
    }
}