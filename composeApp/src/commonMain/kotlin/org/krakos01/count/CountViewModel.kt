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
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.krakos01.count.Data.CsvRepository
import org.krakos01.count.Data.ItemRepository
import org.krakos01.count.Model.Group
import org.krakos01.count.Model.Item
import org.krakos01.count.Utils.SortOrder
import org.krakos01.count.Utils.nowDateTime
import java.io.InputStream


data class CountUiState(
    val isLoading: Boolean = true,
    val items: List<Item> = emptyList(),
    val errorMessage: String? = null,
)


class CountViewModel(
    private val itemRepository: ItemRepository,
    private val csvRepository: CsvRepository
) : ViewModel() {

    private val _sortOrder = MutableStateFlow(SortOrder.GROUP_ASC)

    // UI state of the app
    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<CountUiState> = _sortOrder.flatMapLatest { currentSortOrder ->
        itemRepository.getAllItemsStream(currentSortOrder)
            .map { items ->
                CountUiState(items = items, isLoading = false)
            }
            .catch { throwable ->
                // Important: Handle errors from the Flow
                emit(CountUiState(isLoading = false, errorMessage = throwable.message))
            }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CountUiState(isLoading = true)
    )

    // Copy of the UI state for reverting changes
    private lateinit var _uiStateCopy: CountUiState

    private val _selectedItemIds = MutableStateFlow<Set<Int>>(emptySet())
    val selectedItemIds = _selectedItemIds.asStateFlow()

    private val _snackbarFlow = MutableSharedFlow<String>()
    val snackBarFlow = _snackbarFlow.asSharedFlow()

    init {
        viewModelScope.launch {
            uiState
                .filter { state -> !state.isLoading }  // Wait until items load
                .first()
                .let {
                    _uiStateCopy = it.copy()
                    println("Copy created. Items count: ${it.items.size}")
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
        item!!.setMarked(_selectedItemIds.value.contains(item.id))
    }



    /**
     * Edit item's name or group.
     */
    fun editItem(item: Item, name: String?, description: String?, group: Group?) =
        viewModelScope.launch(Dispatchers.IO) {
            if (name != null) {
                itemRepository.updateItemName(item.id, name)
                itemRepository.updateItemDateOfLastChange(item.id, nowDateTime())
            }
            if (group != null) {
                itemRepository.updateItemGroup(item.id, group.id)
                itemRepository.updateItemDateOfLastChange(item.id, nowDateTime())
            }
            if (description != null) {
                itemRepository.updateItemDescription(item.id, description)
                itemRepository.updateItemDateOfLastChange(item.id, nowDateTime())
            }

            // Unselect item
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
        val allSelected = uiState.value.items.all { it.id in selectedItemIds.value }
        if (allSelected) unselectAllItems() else selectAllItems()

        // Sync with Item.isMarked
        uiState.value.items.forEach { item ->
            item.setMarked(!allSelected)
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
        _selectedItemIds.update { it.minus(itemIdsToRemove) }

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
        else _uiStateCopy.items.find { it.id == id }
    }


    /**
     * Revert changes made during current session
     * todo: Warn user before reverting changes
     */
    fun revertChanges() {
        viewModelScope.launch(Dispatchers.IO) {
            selectedItemIds.value.forEach { id ->
                // Find item with given id
                val item = findItemBasedOnId(id, inCopy = true)

                // Delete item if not found in copy (e.g. added in current session)
                if (item == null) {
                    println("Item with id [$id] not found in copy. Deleting item...")
                    removeItems(setOf(id))
                    return@forEach
                }

                // Update database
                itemRepository.updateItemName(id, item.name)
                itemRepository.updateItemCount(id, item.count)
                itemRepository.updateItemGroup(id, item.groupId)

                // Unselect item
                toggleSelection(id)
            }
        }
    }


    fun changeSortOrder(newSortOrder: SortOrder) {
        println("Changing sort order to $newSortOrder")
        _sortOrder.value = newSortOrder
        println("Sort order: ${_sortOrder.value}")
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

}