package org.krakos01.count

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import count.composeapp.generated.resources.Res
import count.composeapp.generated.resources.select_all
import count.composeapp.generated.resources.sort
import count.composeapp.generated.resources.undo
import org.jetbrains.compose.resources.vectorResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel
import org.krakos01.count.UI.AddItemDialog
import org.krakos01.count.UI.ConfirmDialog
import org.krakos01.count.UI.EditItemDialog
import org.krakos01.count.UI.HomeScreen
import org.krakos01.count.Utils.SortOrder


@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview
fun App() {
    val countVM: CountViewModel = koinViewModel()
    val uiState by countVM.uiState.collectAsState()
    val state = rememberBottomSheetScaffoldState()
    val scope = rememberCoroutineScope()
    val topBarTitle by remember { mutableStateOf("Test") }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    var showConfirmDialog by remember { mutableStateOf(false) }
    var showItemDialog by remember { mutableStateOf(false) }
    var showItemDialogTitle by remember { mutableStateOf("") }
    val selectedItemIds by countVM.selectedItemIds.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }


    LaunchedEffect(countVM.snackBarFlow) {
        countVM.snackBarFlow.collect { message ->
            snackbarHostState.showSnackbar(message, withDismissAction = true)
        }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            CountTopBar(
                topBarTitle,
                scrollBehavior,
                onSearch = {}, //todo
                onSort = countVM::changeSortOrder,
                onAddItem = {
                    showItemDialogTitle = "Add item"
                    showItemDialog = true },
                onSelectAll = countVM::selectUnselectAllItems,
                onEditItem = {
                    showItemDialogTitle = "Edit item"
                    showItemDialog = true },
                onDeleteItems = { showConfirmDialog = true },
                onReset = countVM::resetCount,
                onRevert = countVM::revertChanges,
                selectedCount = selectedItemIds.size,
            ) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { paddingValues ->
        Surface(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
        ) {
            if (showItemDialog && showItemDialogTitle.contains("Add")) {
                AddItemDialog(
                    onDismiss = { showItemDialog = false },
                    onConfirm = countVM::addItem)
            }
            else if (showItemDialog && showItemDialogTitle.contains("Edit")) {
                EditItemDialog(
                    // This button is visible only when exactly one item is selected,
                    // so we're sure that it will find it.
                    item = uiState.items.find { it.id in selectedItemIds }!!,
                    onDismiss = { showItemDialog = false },
                    onConfirm = countVM::editItem)
            }
            else if (showConfirmDialog) {
                ConfirmDialog(
                    title = "Delete selected items?",
                    onDismiss = { showConfirmDialog = false },
                    onConfirm = countVM::removeItems)
            }
            HomeScreen(
                countVM::increaseItemCount,
                //countVM::onItemHold,
                countVM::toggleSelection,
                uiState.items,
                //selectedItems.value.toList()
            )
        }
    }
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CountTopBar(
    title: String,
    scrollBehavior: TopAppBarScrollBehavior,
    onSearch: () -> Unit,
    onSort: (SortOrder) -> Unit,
    onAddItem: () -> Unit,
    onSelectAll: () -> Unit,
    onEditItem: () -> Unit,
    onDeleteItems: () -> Unit,
    onReset: () -> Unit,
    onRevert: () -> Unit,
    selectedCount: Int,
    modifier: Modifier = Modifier,
) {
    TopAppBar(
        title = { Text(title) },
        scrollBehavior = scrollBehavior,
        actions = {
            TopAppBarActions(
                onSearch = onSearch,
                onSort = onSort,
                onAddItem = onAddItem,
                onSelectAll = onSelectAll,
                onEditItem = onEditItem,
                onDeleteItem = onDeleteItems,
                selectedCount = selectedCount,
                onReset = onReset,
                onRevert = onRevert
            )
        }
    )
}

@Composable
fun TopAppBarActions(
    onSearch: () -> Unit,
    onSort: (SortOrder) -> Unit,
    onAddItem: () -> Unit,
    onSelectAll: () -> Unit,
    onEditItem: () -> Unit,
    onDeleteItem: () -> Unit,
    onReset: () -> Unit,
    onRevert: () -> Unit,
    selectedCount: Int
) {
    var expandedActionsMenu by remember { mutableStateOf(false) }
    var expandedSortMenu by remember { mutableStateOf(false) }

    Row {
        // Actions shown when no items are selected
        if (selectedCount == 0) {
            // Search button
            IconButton(onClick = onSearch) {
                Icon(Icons.Default.Search, "Search")
            }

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
                        onClick = onAddItem)
                    DropdownMenuItem(
                        text = { Text("Select all") },
                        leadingIcon = { Icon(vectorResource(Res.drawable.select_all), "Select all") },
                        onClick = {
                            onSelectAll()
                            expandedActionsMenu = false
                        }) // todo: Unselect on back gesture
                }
            }
        }
        // Actions shown when at least one item is selected
        else {
            IconButton(onClick = onRevert) {
                Icon(vectorResource(Res.drawable.undo), "Revert changes made to selected items")
            }

            IconButton(onClick = onSelectAll) {
                Icon(
                    vectorResource(Res.drawable.select_all),
                    "Select all or unselect all if all items are already selected")
            }

            // More actions
            Box {
                IconButton(onClick = { expandedActionsMenu = true }) {
                    Icon(Icons.Default.Menu, "Open menu") }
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
                        text = { Text("Reset count") },
                        leadingIcon = { Icon(Icons.Default.Refresh, "Reset count") },
                        onClick = {
                            onReset()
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


/*
 *  Jeśli item/-y zaznaczony/e (np. poprzez przytrzymanie) -> count++
 *  Jeśli nic nie zaznaczone -> Co dodać? Item / Group
 *  Jeśli itemy zaznaczone i FAB przytrzymany -> Dodać czy odjąć? (count++/--)
 *  Zawsze można cofnąć zmianę (pojawi się ikonka przy fab), jeśli nie zostanie cofnięta, np.
 *  zaznaczjąc inny item, albo klikając na FAB, to zmiana zostaje zatwierdzona.


@Composable
fun FAB() {
    FloatingActionButton(
        onClick = {},
        backgroundColor = MaterialTheme.colors.primary
    ) {
        Icon(Plus, null)
    }
}
*/
