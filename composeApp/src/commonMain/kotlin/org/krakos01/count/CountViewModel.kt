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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.krakos01.count.Data.CsvRepository
import org.krakos01.count.Data.ItemRepository
import org.krakos01.count.Model.Item
import org.krakos01.count.Utils.SortOrder
import org.krakos01.count.Utils.nowDateTime
import java.io.InputStream
import kotlin.text.lowercase


data class CountUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    var items: List<Item> = emptyList(),
    val filterGroups: List<String> = emptyList(),
    val sortOrder: SortOrder = SortOrder.GROUP_ASC
)


class CountViewModel(
    private val itemRepository: ItemRepository,
    private val csvRepository: CsvRepository
) : ViewModel() {

    private val _sortOrder = MutableStateFlow(SortOrder.GROUP_ASC)
    private val _filterGroups = MutableStateFlow(emptyList<String>())
    val filterGroupsState = _filterGroups.asStateFlow()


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
            _filterGroups
        ) { allItems, currentSortOrder, currentFilterGroups ->
            val filteredItems = if (currentFilterGroups.isEmpty()) {
                allItems
            } else {
                allItems.filter { item ->
                    item.group != null && item.group in currentFilterGroups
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

    var allGroups: Set<String> = setOf()

    init {
        viewModelScope.launch {
            // Get all groups
            allGroups = allItemsSource
                .map { items -> items.mapNotNull { it.group }.toSet() }
                .stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(5000),
                    emptySet()
                )
                .value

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
     * Increase count on item click. Only works when no items are selected, otherwise shows toast.
     *
     * @param item The item that was clicked.
     */
    private fun increaseItemCount(item: Item) = viewModelScope.launch(Dispatchers.IO) {
        if (selectedItemIds.value.isEmpty()) {
            itemRepository.updateItemCount(item.id, item.count + 1)
            itemRepository.updateItemDateOfLastChange(item.id, nowDateTime())
        }
        else showSnackBar("Unselect items first.")
    }


    /**
     * Increase count onClick.
     * Select onHold
     */
    fun onItemClick(item: Item) {
        if (selectedItemIds.value.isEmpty()) increaseItemCount(item)
        else toggleSelection(item.id)
    }

    /**
     * Select item if no other item is selected.
     *
     * @param item The item that was clicked.
     */
    fun onItemHold(item: Item) {
        if (selectedItemIds.value.isEmpty()) {
            toggleSelection(item.id)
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

        // Sync with Item.isMarked
        val item = findItemBasedOnId(itemId)
        item?.setMarked(_selectedItemIds.value.contains(item.id))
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

            // Unselect item // todo: Niepotrzebne?
            toggleSelection(item.id)
    }


    /**
     * General function to update any property of an Item.
     */
    /*
    private fun updateItem(
        item: Item,
        update: (Item) -> Item
    ) {
        _uiState.update { state ->
            state.copy(
                items = state.items.map { currentItem ->
                    if (currentItem == item) update(currentItem)
                    else currentItem
                }
            )
        }
    }

     */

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

        // Sync with Item.isMarked
        currentlyDisplayedItemIds.forEach {
            val item = findItemBasedOnId(it)
            item?.setMarked(!allCurrentlyDisplayedSelected)
        }
    }

    private fun unselectAllItems() =
        _selectedItemIds.update { emptySet() }

    private fun selectAllItems() =
        _selectedItemIds.update {
            it.plus(uiState.value.items.map { item -> item.id })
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
        _sortOrder.value = newSortOrder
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

    fun toggleGroupInFilter(group: String) {
        _filterGroups.update { currentGroups ->
            if (currentGroups.contains(group)) {
                currentGroups - group
            } else {
                currentGroups + group
            }
        }
    }


}