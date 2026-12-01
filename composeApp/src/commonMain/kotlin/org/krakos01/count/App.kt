package org.krakos01.count

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.krakos01.count.Data.datastore.UserPreferenceRepository
import org.krakos01.count.UI.AddItemDialog
import org.krakos01.count.UI.ConfirmDialog
import org.krakos01.count.UI.EditItemDialog
import org.krakos01.count.UI.HomeScreen
import org.krakos01.count.UI.components.CountTopBar
import org.krakos01.count.UI.theme.ThemeSettingOption


@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview
fun App() {
    val countVM: CountViewModel = koinViewModel()
    val uiState by countVM.uiState.collectAsState()
    val searchQuery by countVM.itemSearchState.collectAsState()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    var showConfirmDialog by remember { mutableStateOf(false) }
    var showItemDialog by remember { mutableStateOf(false) }
    var showItemDialogTitle by remember { mutableStateOf("") }
    val selectedItemIds by countVM.selectedItemIds.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val existingGroups = uiState.items.map { it.group }.toSet()
    val userPreferenceRepository: UserPreferenceRepository = koinInject()
    val scope = rememberCoroutineScope()
    val currentTheme by
        userPreferenceRepository.themeSetting.collectAsState(initial = ThemeSettingOption.LIGHT)


    LaunchedEffect(countVM.snackBarFlow) {
        countVM.snackBarFlow.collect { message ->
            snackbarHostState.showSnackbar(message, withDismissAction = true)
        }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            CountTopBar(
                searchQuery = searchQuery,
                selectedCount = selectedItemIds.size,
                darkModeOn = when (currentTheme) {
                    ThemeSettingOption.LIGHT -> false
                    ThemeSettingOption.DARK -> true
                },
                scrollBehavior = scrollBehavior,
                onSearch = countVM::searchItem,
                onSort = countVM::changeSortOrder,
                onAddItem = {
                    showItemDialogTitle = "Add item"
                    showItemDialog = true
                },
                onSelectAll = countVM::selectUnselectAllItems,
                onEditItem = {
                    showItemDialogTitle = "Edit item"
                    showItemDialog = true
                },
                onDeleteItems = { showConfirmDialog = true },
                onReset = countVM::resetCount,
                onRevert = countVM::revertChanges,
                onPickerLauncher = countVM::importFromCsv,
                onSaverLauncher = countVM::exportToCsv,
                onThemeChange = {
                    scope.launch {
                        when (currentTheme) {
                            ThemeSettingOption.LIGHT -> userPreferenceRepository.setThemeSetting(
                                ThemeSettingOption.DARK
                            )

                            ThemeSettingOption.DARK -> userPreferenceRepository.setThemeSetting(
                                ThemeSettingOption.LIGHT
                            )
                        }
                    }
                }
            ) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { paddingValues ->
        Surface(
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(horizontal = 2.dp),
        ) {
            if (showItemDialog && showItemDialogTitle.contains("Add")) {
                AddItemDialog(
                    onDismiss = { showItemDialog = false },
                    onConfirm = countVM::addItem,
                    groups = existingGroups
                )
            }
            else if (showItemDialog && showItemDialogTitle.contains("Edit")) {
                EditItemDialog(
                    // This button is visible only when exactly one item is selected,
                    // so we're sure that it will find it.
                    item = uiState.items.find { it.id in selectedItemIds }!!,
                    onDismiss = { showItemDialog = false },
                    onConfirm = countVM::editItem,
                    groups = existingGroups
                )
            }
            else if (showConfirmDialog) {
                ConfirmDialog(
                    title = "Delete selected items?",
                    onDismiss = { showConfirmDialog = false },
                    onConfirm = countVM::removeItems)
            }
            val activeFilter = countVM.filterGroupsState.collectAsState().value
            val selectedItemsIds = countVM.selectedItemIds.collectAsState().value

            HomeScreen(
                onItemClick = countVM::onItemClick,
                onItemHold = countVM::onItemHold,
                items = uiState.items,
                selectedItemsId = selectedItemsIds,
                onChip = countVM::toggleGroupInFilter,
                activeFilters = activeFilter,
                allGroups = countVM.allGroups.collectAsState().value,
                onDateCard = countVM::showSnackBar
            )
        }
    }
}