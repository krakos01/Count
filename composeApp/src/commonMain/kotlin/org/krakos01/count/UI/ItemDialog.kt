@file:OptIn(ExperimentalMaterial3Api::class)

package org.krakos01.count.UI

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.krakos01.count.Model.Group
import org.krakos01.count.Model.Item
import org.krakos01.count.Utils.nowDateTime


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
    onConfirm: (Item, String, String?, Group?) -> Unit
) {
    ItemDialog(
        title = "Edit item",
        item = item,
        onDismiss = onDismiss,
        onEditItem = onConfirm,
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDialog(
    title: String,
    item: Item?,
    onDismiss: () -> Unit,
    onAddItem: (Item) -> Unit? = {},
    onEditItem: (Item, String, String?, Group?) -> Unit? = { _,_,_,_ -> }
) {
    BasicAlertDialog(
        onDismissRequest = onDismiss,
    ) {
        var itemName by remember { mutableStateOf("") }
        var itemGroup by remember { mutableStateOf("") }
        var itemDescription by remember { mutableStateOf("") }

        // Pre-fill fields with item data
        if (item != null) {
            itemName = item.name;
            itemGroup = item.groupId.toString()
            itemDescription = item.description ?: ""
        }

        ElevatedCard {
            Column(
                modifier = Modifier.padding(24.dp)
            ) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = itemName,
                    onValueChange = { itemName = it },
                    label = { Text("Name", style = MaterialTheme.typography.bodySmall) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                )

                // todo: Automatically search for existing groups + add new at the bottom
                OutlinedTextField(
                    value = itemGroup,
                    onValueChange = { itemGroup = it },
                    label = { Text("Group", style = MaterialTheme.typography.bodySmall) },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
                )

                OutlinedTextField(
                    value = itemDescription,
                    onValueChange = { itemDescription = it },
                    label = { Text("Description", style = MaterialTheme.typography.bodySmall) },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
                )

                CancelConfirmButtons(onDismiss) {
                    // ADD ITEM: Find group and create item
                    if (item == null) {
                        val group = Group.findByName(itemGroup)
                        val newItem = Item(
                            name = itemName,
                            description = itemDescription,
                            count = 0F,
                            dateOfLastChange = nowDateTime(),
                            groupId = group?.id
                        )
                        onAddItem(newItem)
                    }
                    // EDIT ITEM
                    else {
                        onEditItem(item, itemName, itemDescription, Group.findByName(itemGroup))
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
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        TextButton(
            onClick = onDismiss,
        ) {
            Text("Cancel")
        }
        Spacer(modifier = Modifier.width(8.dp))
        TextButton(
            onClick = { onConfirm(); onDismiss() }, // onDismiss hides dialog
        ) {
            Text("Confirm")
        }
    }
}