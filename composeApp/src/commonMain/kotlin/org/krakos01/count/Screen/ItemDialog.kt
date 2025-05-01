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
    ItemDialog(
        title = "Add item",
        item = null,
        onDismiss = onDismiss,
        onAddItem = onConfirm
    )
}


@Composable
fun EditItemDialog(
    item: Item,
    onDismiss: () -> Unit,
    onConfirm: (Item, String, Group?) -> Unit
) {
    ItemDialog(
        title = "Edit item",
        item = item,
        onDismiss = onDismiss,
        onEditItem = onConfirm,
    )
}


@Composable
fun ItemDialog(
    title: String,
    item: Item?,
    onDismiss: () -> Unit,
    onAddItem: (Item) -> Unit? = {},
    onEditItem: (Item, String, Group?) -> Unit? = { _,_,_ -> }
) {
    BasicAlertDialog(
        onDismissRequest = onDismiss,
    ) {
        var itemName by remember { mutableStateOf("") }
        var itemGroup by remember { mutableStateOf("") }

        // Pre-fill fields with item data
        if (item != null) { itemName = item.name; itemGroup = item.group?.name ?: "" }

        ElevatedCard(
            modifier = Modifier.padding(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(4.dp)
            ) {
                Text(title, style = MaterialTheme.typography.bodyLarge)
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

                CancelConfirmButtons(onDismiss) {
                    // Find group and create item if user is adding new item
                    if (item == null) {
                        val group = Group.findByName(itemGroup)
                        val newItem = Item(name = itemName, group = group)
                        onAddItem(newItem)
                    }
                    // Edit item if user is editing item
                    else {
                        onEditItem(item, itemName, Group.findByName(itemGroup))
                    }
                    // Dismiss dialog
                    onDismiss()
                }
            }
        }
    }
}


@Composable
fun CancelConfirmButtons(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.End
    ) {
        OutlinedButton(
            onClick = onDismiss,
            modifier = Modifier.weight(1f)
        ) {
            Text("Cancel")
        }
        Spacer(modifier = Modifier.width(8.dp))
        Button(
            onClick = { onConfirm(); onDismiss() }, // onDismiss hides dialog
            modifier = Modifier.weight(1f)
        ) {
            Text("Confirm")
        }
    }
}