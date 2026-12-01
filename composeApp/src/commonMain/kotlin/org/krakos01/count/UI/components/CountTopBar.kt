package org.krakos01.count.UI.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import count.composeapp.generated.resources.Res
import count.composeapp.generated.resources.select_all
import count.composeapp.generated.resources.sort
import count.composeapp.generated.resources.undo
import org.jetbrains.compose.resources.vectorResource
import org.krakos01.count.Utils.Dark_mode
import org.krakos01.count.Utils.Light_mode
import org.krakos01.count.Utils.SortOrder
import java.io.InputStream
import java.io.OutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CountTopBar(
    searchQuery: String,
    selectedCount: Int,
    darkModeOn: Boolean,
    scrollBehavior: TopAppBarScrollBehavior,
    onSearch: (String) -> Unit,
    onSort: (SortOrder) -> Unit,
    onAddItem: () -> Unit,
    onSelectAll: () -> Unit,
    onEditItem: () -> Unit,
    onDeleteItems: () -> Unit,
    onReset: () -> Unit,
    onRevert: () -> Unit,
    onPickerLauncher: (InputStream) -> Unit,
    onSaverLauncher: (OutputStream) -> Unit = {},
    onThemeChange: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    TopAppBar(
        title = {
            TextField(
                value = searchQuery,
                onValueChange = { onSearch(it) },
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, "Search") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = OutlinedTextFieldDefaults.colors().focusedContainerColor,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                ),
            )
        },
        scrollBehavior = scrollBehavior,
        actions = {
            TopAppBarActions(
                onSort = onSort,
                onAddItem = onAddItem,
                onSelectAll = onSelectAll,
                onEditItem = onEditItem,
                onDeleteItem = onDeleteItems,
                selectedCount = selectedCount,
                onReset = onReset,
                onRevert = onRevert,
                onImportCsv = onPickerLauncher,
                onExportCsv = onSaverLauncher,
                onThemeChange = onThemeChange,
                darkModeOn = darkModeOn
            )
        }
    )
}

@Composable
fun TopAppBarActions(
    onSort: (SortOrder) -> Unit,
    onAddItem: () -> Unit,
    onSelectAll: () -> Unit,
    onEditItem: () -> Unit,
    onDeleteItem: () -> Unit,
    onReset: () -> Unit,
    onRevert: () -> Unit,
    selectedCount: Int,
    onImportCsv: (InputStream) -> Unit,
    onExportCsv: (OutputStream) -> Unit = {},
    onThemeChange: () -> Unit,
    darkModeOn: Boolean
) {
    var expandedActionsMenu by remember { mutableStateOf(false) }
    var expandedSortMenu by remember { mutableStateOf(false) }
    var displayPickerLauncher by remember { mutableStateOf(false) }
    var displaySaverLauncher by remember { mutableStateOf(false) }


    if (displayPickerLauncher) {
        FilePickerSetup(
            onFileSelected = onImportCsv,
            onDismiss = { displayPickerLauncher = false },
            launchPicker = true
        )
    }

    if (displaySaverLauncher) {
        FileSaverSetup(
            onSave = onExportCsv,
            onDismiss = { displaySaverLauncher = false },
            launchSaver = true
        )
    }

    Row {
        // Actions shown when no items are selected
        if (selectedCount == 0) {
            // Search button
//            IconButton(onClick = onSearch) {
//                Icon(Icons.Default.Search, "Search")
//            }

            // Sort button
            Box {
                IconButton(onClick = {
                    expandedSortMenu = true
                }) {
                    Icon(vectorResource(Res.drawable.sort), "Sort")
                }
                DropdownMenu(
                    expanded = expandedSortMenu,
                    onDismissRequest = { expandedSortMenu = false },
                ) {
                    DropdownMenuItem(
                        text = { Text("Name (A-Z)") },
                        onClick = { onSort(SortOrder.NAME_ASC) })
                    DropdownMenuItem(
                        text = { Text("Name (Z-A)") },
                        onClick = { onSort(SortOrder.NAME_DESC) })
                    DropdownMenuItem(
                        text = { Text("Count (low to high)") },
                        onClick = { onSort(SortOrder.COUNT_ASC) })
                    DropdownMenuItem(
                        text = { Text("Count (high to low)") },
                        onClick = { onSort(SortOrder.COUNT_DESC) })
                    DropdownMenuItem(
                        text = { Text("Group (A-Z)") },
                        onClick = { onSort(SortOrder.GROUP_ASC) })
                    DropdownMenuItem(
                        text = { Text("Group (Z-A)") },
                        onClick = { onSort(SortOrder.GROUP_DESC) })
                }
            }
            // More actions
            Box {
                IconButton(onClick = { expandedActionsMenu = true }) {
                    Icon(Icons.Default.Menu, "Dropdown menu") }

                DropdownMenu(
                    expanded = expandedActionsMenu,
                    onDismissRequest = { expandedActionsMenu = false },
                ) {
                    DropdownMenuItem(
                        text = { Text("Add item") },
                        leadingIcon = { Icon(Icons.Default.Add, "Add item") },
                        onClick = {
                            onAddItem()
                            expandedActionsMenu = false
                        })
                    DropdownMenuItem(
                        text = { Text("Select all") },
                        leadingIcon = { Icon(vectorResource(Res.drawable.select_all), "Select all") },
                        onClick = {
                            onSelectAll()
                            expandedActionsMenu = false
                        }) // todo: Unselect on back gesture
                    DropdownMenuItem(
                        text = { Text("Import data") },
                        leadingIcon = { Icon(Icons.Default.Create, "Import data") },
                        onClick = {
                            displayPickerLauncher = true
                            expandedActionsMenu = false
                        })
                    DropdownMenuItem(
                        text = { Text("Export data") },
                        leadingIcon = { Icon(Icons.Default.Share, "Export data") },
                        onClick = {
                            displaySaverLauncher = true
                            expandedActionsMenu = false
                        })
                    DropdownMenuItem(
                        text = { Text("Change theme") },
                        leadingIcon = {
                            if (darkModeOn)
                                Icon(Light_mode, "Light mode")
                            else
                                Icon(Dark_mode, "Dark mode")
                        },
                        onClick = {
                            onThemeChange()
                            expandedActionsMenu = false
                        })
                }
            }
        }
        // Actions shown when at least one item is selected
        else {
            IconButton(onClick = onRevert) {
                Icon(vectorResource(Res.drawable.undo), "Revert changes")
            }

            IconButton(onClick = onReset) {
                Icon(Icons.Default.Refresh, "Reset count")
            }

            // More actions
            Box {
                IconButton(onClick = { expandedActionsMenu = true }) {
                    Icon(Icons.Default.Menu, "Dropdown menu") }

                DropdownMenu(
                    expanded = expandedActionsMenu,
                    onDismissRequest = { expandedActionsMenu = false },
                ) {
                    DropdownMenuItem(
                        text = { Text("Edit") },
                        leadingIcon = { Icon(Icons.Default.Edit, "Edit") },
                        onClick = {
                            onEditItem()
                            expandedActionsMenu = false
                        })
                    DropdownMenuItem(
                        text = { Text("Delete") },
                        leadingIcon = { Icon(Icons.Default.Delete, "Delete") },
                        onClick = {
                            onDeleteItem()
                            expandedActionsMenu = false
                        }) // todo: Unselect on back gesture
                    DropdownMenuItem(
                        text = { Text("Select all") },
                        leadingIcon = { Icon(vectorResource(Res.drawable.select_all), "Select/Unselect all") },
                        onClick = {
                            onSelectAll()
                            expandedActionsMenu = false
                        })
                }
            }
        }
    }
}


@Composable
fun DropdownMenuItems() {
// todo
}