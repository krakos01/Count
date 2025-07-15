@file:OptIn(ExperimentalMaterial3Api::class)

package org.krakos01.count.UI

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.DockedSearchBar
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.krakos01.count.Model.Item
import org.krakos01.count.Utils.nowDateTime
import java.util.SortedSet


@Composable
fun AddItemDialog(
    onDismiss: () -> Unit,
    onConfirm: (Item) -> Unit,
    groups: Set<String?>
) {
    ItemDialog(
        title = "Add item",
        item = null,
        groups = groups,
        onDismiss = onDismiss,
        onAddItem = onConfirm
    )
}


@Composable
fun EditItemDialog(
    item: Item,
    groups: Set<String?>,
    onDismiss: () -> Unit,
    onConfirm: (Item, String, String?, String?) -> Unit
) {
    ItemDialog(
        title = "Edit item",
        item = item,
        groups = groups,
        onDismiss = onDismiss,
        onEditItem = onConfirm,
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDialog(
    title: String,
    item: Item?,
    groups: Set<String?>,
    onDismiss: () -> Unit,
    onAddItem: (Item) -> Unit? = {},
    onEditItem: (Item, String, String?, String?) -> Unit? = { _,_,_,_ -> },
    onAddGroup: (String) -> Unit? = {},
) {
    BasicAlertDialog(
        onDismissRequest = onDismiss,
    ) {
        var itemName by remember { mutableStateOf("") }
        var itemGroup by remember { mutableStateOf("") }
        var itemDescription by remember { mutableStateOf("") }
        var expanded by rememberSaveable { mutableStateOf(false) }

        // Pre-fill fields with item data
        if (item != null) {
            itemName = item.name
            itemGroup = item.group.toString()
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


                var query by rememberSaveable { mutableStateOf(itemGroup) }
                val filteredGroups by remember {
                    derivedStateOf {
                        if (query.isEmpty()) { groups.toSet() }
                        else {
                            groups
                                .filter { name -> name?.contains(query, ignoreCase = true)
                                    ?: false }
                                .toSet()
                        }
                    }
                }

                var showGroupNoFoundDialog by remember { mutableStateOf(false) }
                var createGroup by remember { mutableStateOf(true) }
                if (showGroupNoFoundDialog)
                    ConfirmDialog(
                        title = "Group not found",
                        description = "Group with name '$query' does not exist. Create it?",
                        onDismiss = {
                            showGroupNoFoundDialog = false
                            createGroup = false },
                        onConfirm = {
                            onAddGroup(query)
                            showGroupNoFoundDialog = false
                        }
                    )

                // Description text field
                OutlinedTextField(
                    value = itemDescription,
                    onValueChange = { itemDescription = it },
                    label = { Text("Description", style = MaterialTheme.typography.bodySmall) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp)
                        .onFocusEvent { expanded = false }
                )

                GroupSearchBar(
                    query = query,
                    search = { query = it },
                    searchResults = filteredGroups,
                    expanded = expanded,
                    setExpanded = { expanded = it },
                    modifier = Modifier.fillMaxWidth()
                )


                CancelConfirmButtons(onDismiss) {
                    // ADD ITEM: Find group and create item
                    if (item == null) {
                        val newItem = Item(
                            name = itemName,
                            description = itemDescription,
                            count = 0F,
                            dateOfLastChange = nowDateTime(),
                            group = query
                        )

                        // Ask user to create group if it doesn't exist
                        if (query !in groups && createGroup) {
                            showGroupNoFoundDialog = true
                            onAddItem(newItem.copy(group = query))
                        }
                        else onAddItem(newItem)
                    }
                    // EDIT ITEM
                    else {
                        if (groups.find { name -> name == query }.isNullOrEmpty() && createGroup) {
                            showGroupNoFoundDialog = true
                        }
                        onEditItem(
                            item,
                            itemName,
                            itemDescription,
                            query)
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
        modifier = Modifier.fillMaxWidth(),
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


/**
 * Composable with bar and search results.
 */
@Composable
fun GroupSearchBar(
    query: String,
    search: (String) -> Unit,
    searchResults: Set<String?>,
    expanded: Boolean,
    setExpanded: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        DockedSearchBar(
            inputField = {
                SearchBarDefaults.InputField(
                    query = query,
                    onQueryChange = { search(it); setExpanded(true) },
                    onSearch = { search(it); setExpanded(false) },
                    expanded = expanded,
                    onExpandedChange = { setExpanded(it) },
                    placeholder = { Text("Group") },
                )
            },
            expanded = expanded,
            onExpandedChange = { setExpanded(it) },
            shape = OutlinedTextFieldDefaults.shape,
            modifier = modifier
        ) {
            LazyColumn(
                modifier = Modifier.heightIn(max = 220.dp)
            ) {
                items(count = searchResults.size) { index ->
                    val resultText = searchResults.elementAt(index)
                    ListItem(
                        headlineContent = { Text(resultText ?: "") },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier
                            .clickable { search(resultText ?: ""); setExpanded(false) }
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                    )
                }
            }
        }
    }
}
