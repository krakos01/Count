package org.krakos01.count

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.krakos01.count.Data.CsvRepository
import org.krakos01.count.Data.ItemRepository
import org.krakos01.count.Data.datastore.UserPreferenceRepository
import org.krakos01.count.Model.Item
import org.krakos01.count.Utils.SortOrder
import org.krakos01.count.Utils.nowDateTime
import java.io.InputStream
import java.io.OutputStream


data class CountUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    var items: List<Item> = emptyList(),
    val filterGroups: List<String> = emptyList(),
    val sortOrder: SortOrder = SortOrder.COUNT_DESC
)


class CountViewModel(
    private val itemRepository: ItemRepository,
    private val csvRepository: CsvRepository,
    private val userPrefRepository: UserPreferenceRepository
) : ViewModel() {

    private val _sortOrder = userPrefRepository.sortOrderSetting
    private val _filterGroups = MutableStateFlow(emptyList<String>())
    val filterGroupsState = _filterGroups.asStateFlow()
    private val _itemSearch = MutableStateFlow("")
    val itemSearchState = _itemSearch.asStateFlow()


    // UI state of the app
    @OptIn(ExperimentalCoroutinesApi::class)
    private val allItemsSource: StateFlow<List<Item>> = itemRepository.getAllItemsStream()
        .catch { throwable ->
            emit(emptyList<Item>())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val uiState: StateFlow<CountUiState> =
        combine(
            allItemsSource,
            _sortOrder,
            _filterGroups,
            _itemSearch
        ) { allItems, currentSortOrder, currentFilterGroups, itemSearchFilter ->
            var filteredItems = allItems

            // Filter based on group
            if (currentFilterGroups.isNotEmpty()) {
                filteredItems = filteredItems.filter { item ->
                    item.group != null && item.group in currentFilterGroups
                }
            }

            // Filter based on search
            if (itemSearchFilter.isNotEmpty()) {
                filteredItems = filteredItems.filter { item ->
                    item.name.contains(itemSearchFilter, ignoreCase = true)
                }
            }

            val sortedAndFilteredItems = when (currentSortOrder) {
                SortOrder.NAME_ASC -> filteredItems.sortedBy { it.name.lowercase() }
                SortOrder.NAME_DESC -> filteredItems.sortedByDescending { it.name.lowercase() }
                SortOrder.COUNT_ASC -> filteredItems.sortedBy { it.count }
                SortOrder.COUNT_DESC -> filteredItems.sortedByDescending { it.count }
                SortOrder.GROUP_ASC -> filteredItems.sortedBy { it.group }
                SortOrder.GROUP_DESC -> filteredItems.sortedByDescending { it.group }
            }

            CountUiState(
                isLoading = false,
                items = sortedAndFilteredItems,
                filterGroups = currentFilterGroups,
                sortOrder = currentSortOrder
            )
        }.catch { throwable ->
            emit(CountUiState(
                isLoading = false,
                errorMessage = "Error processing UI state: ${throwable.message}"))
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = CountUiState(isLoading = true) // isLoading = true na początku
        )

    // Copy of the UI state for reverting changes
    private var initialItemsSnapshot: List<Item> = emptyList()

    private val _selectedItemIds = MutableStateFlow<Set<Int>>(emptySet())
    val selectedItemIds = _selectedItemIds.asStateFlow()

    private val _snackbarFlow = MutableSharedFlow<String>()
    val snackBarFlow = _snackbarFlow.asSharedFlow()

    private val _allGroups = MutableStateFlow<Set<String>>(emptySet())
    val allGroups = _allGroups.asStateFlow()

    init {
        viewModelScope.launch {
            // Collect from allItemsSource and update _allGroups
            allItemsSource.collect { items ->
                val groups = items.mapNotNull { it.group }.toSet()
                _allGroups.value = groups
            }
        }

        viewModelScope.launch {
            allItemsSource
                .filter { !uiState.value.isLoading }
                .first()
                .let { initialItems ->
                    initialItemsSnapshot = initialItems.map { it.copy() }
                    println("Initial items copy created. Count: ${initialItemsSnapshot.count()}")
                }
        }
    }



    /**
     * Increase count on item click only when no items are selected. Shows toast otherwise.
     *
     * @param itemId The id of the clicked item
     */
    private fun increaseItemCount(itemId: Int) = viewModelScope.launch(Dispatchers.IO) {
        if (selectedItemIds.value.isEmpty()) {
            val currentItem = itemRepository.getItemById(itemId).firstOrNull()
            if (currentItem != null) {
                itemRepository.updateItemCount(itemId, currentItem.count + 1)
                itemRepository.updateItemDateOfLastChange(itemId, nowDateTime())
            }
        }
        else showSnackBar("Unselect items first.")
    }


    /**
     * Increase count onClick by one or unselect item if selected
     */
    fun onItemClick(itemId: Int) {
        if (selectedItemIds.value.isEmpty()) increaseItemCount(itemId)
        else toggleSelection(itemId)
    }

    /**
     * Select item if no other item is selected.
     */
    fun onItemHold(itemId: Int) {
        if (selectedItemIds.value.isEmpty()) {
            toggleSelection(itemId)
        }
    }


    /**
     * Select / Unselect item.
     */
    fun toggleSelection(itemId: Int) {
        _selectedItemIds.update { ids ->
            if (ids.contains(itemId)) ids - itemId
            else ids + itemId
        }
    }



    /**
     * Edit item's name or group.
     */
    fun editItem(item: Item, name: String?, description: String?, group: String?) =
        viewModelScope.launch(Dispatchers.IO) {
            if (name != null) {
                itemRepository.updateItemName(item.id, name)
            }
            if (group != null) {
                itemRepository.updateItemGroup(item.id, group)
            }
            if (description != null) {
                itemRepository.updateItemDescription(item.id, description)
            }

            // Update date of last change
            itemRepository.updateItemDateOfLastChange(item.id, nowDateTime())

    }


    /**
     * If all items are selected, unselect all. Otherwise, select all.
     */
    fun selectUnselectAllItems() {
        val currentlyDisplayedItemIds = uiState.value.items.map { it.id }.toSet()
        val allCurrentlyDisplayedSelected =
            currentlyDisplayedItemIds.isNotEmpty() && selectedItemIds.value.containsAll(currentlyDisplayedItemIds)

        if (allCurrentlyDisplayedSelected) {
            _selectedItemIds.update { it - currentlyDisplayedItemIds }
        } else {
            _selectedItemIds.update { it + currentlyDisplayedItemIds }
        }
    }

    /**
     * Remove items.
     * @param itemIdsToRemove The ids of the items to remove. If none are provided,
     * the selected items will be removed.
     */
    fun removeItems(itemIdsToRemove: Set<Int> = selectedItemIds.value) {
        // Remove selected items
        viewModelScope.launch(Dispatchers.IO) {
            itemIdsToRemove.forEach { id -> itemRepository.deleteItemById(id) }
        }

        // Remove their ids from selectedItemIds
        _selectedItemIds.update { it.filterNot { id -> id in itemIdsToRemove }.toSet() }

    }


    /**
     * Add item.
     */
    fun addItem(item: Item) = viewModelScope.launch(Dispatchers.IO) {
        itemRepository.insertItem(item)
    }


    /**
     * Reset count for selected items.
     */
    fun resetCount() {
        viewModelScope.launch(Dispatchers.IO) {
            selectedItemIds.value.forEach { id ->
                itemRepository.updateItemCount(id, 0F)
                toggleSelection(id)
            }
        }
    }


    private fun findItemBasedOnId(id: Int, inCopy: Boolean = false): Item? {
        return if (!inCopy) uiState.value.items.find { it.id == id }
        else initialItemsSnapshot.find { it.id == id }
    }


    /**
     * Revert changes made during current session
     * todo: Warn user before reverting changes
     */
    fun revertChanges() {
        viewModelScope.launch(Dispatchers.IO) {
            selectedItemIds.value.forEach { id ->
                // Find item with given id
                val originalItem = findItemBasedOnId(id, inCopy = true)

                // Delete item if not found in copy (e.g. added in current session)
                if (originalItem == null) {
                    println("Item with id [$id] not found in copy. Deleting item...")
                    removeItems(setOf(id))
                    return@forEach
                }

                // Update database
                itemRepository.updateItemName(id, originalItem.name)
                itemRepository.updateItemDescription(id, originalItem.description)
                itemRepository.updateItemCount(id, originalItem.count)
                itemRepository.updateItemGroup(id, originalItem.group)
                itemRepository.updateItemDateOfLastChange(id, originalItem.dateOfLastChange)

                // Unselect item
                withContext(Dispatchers.Default) { toggleSelection(id) }
            }
        }
    }

    fun changeSortOrder(newSortOrder: SortOrder) {
        runBlocking(Dispatchers.IO) {
            userPrefRepository.setSortOrder(newSortOrder)
        }
    }


    fun showSnackBar(textToDisplay: String) =
        viewModelScope.launch { _snackbarFlow.emit(textToDisplay) }

    fun importFromCsv(inputStream: InputStream) = viewModelScope.launch(Dispatchers.IO) {
        try {
            val items = csvRepository.readItemsFromCsv(inputStream)
            items.forEach { item ->
                addItem(item)
            }
        } catch (e: Exception) {
            println("Error reading CSV: ${e.message}")
        }
    }

    fun exportToCsv(outputStream: OutputStream) = viewModelScope.launch(Dispatchers.IO) {
        try {
            val itemsToExport = allItemsSource.value.ifEmpty { uiState.value.items }
            csvRepository.writeItemsToCsv(outputStream, itemsToExport)
        } catch (e: Exception) {
            println("Error writing CSV: ${e.message}")
        }
    }

    fun toggleGroupInFilter(group: String) {
        _filterGroups.update { currentGroups ->
            if (currentGroups.contains(group)) {
                currentGroups - group
            } else {
                currentGroups + group
            }
        }
    }

    fun searchItem(search: String) {
        _itemSearch.value = search.trim()
    }


}