package org.krakos01.count

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.krakos01.count.Model.Group
import org.krakos01.count.Model.Item
import org.krakos01.count.Utils.SortOrder


/**
 * Represents the UI state for a screen.
 *
 * @property isLoading Indicates if data is currently being loaded.
 * @property items The list of items displayed on the screen.
 * @property errorMessage An optional error message to display.
 */
data class CountUiState(
    val isLoading: Boolean = false,
    val items: List<Item> = emptyList(),
    val errorMessage: String? = null,
    val sortOrder: SortOrder = SortOrder.GROUP // todo: Change to whatever user selected previous time
)

/**
 * CountViewModel is a ViewModel class responsible for managing UI-related data and state.
 *
 * It interacts with a repository (not shown in this example) to fetch and manipulate data.
 */
class CountViewModel : ViewModel() {

    // UI state of the app
    private val _uiState = MutableStateFlow(CountUiState())
    val uiState: StateFlow<CountUiState> = _uiState.asStateFlow()

    // Copy of the UI state for reverting changes
    private var _uiStateCopy: CountUiState


    init {
        loadData()
        _uiStateCopy = _uiState.value
    }


    /**
     * Loads data from the repository.
     *
     * Updates the UI state to reflect loading, success, or error conditions.
     */
    fun loadData() {
        println("Loading data...")

        // Indicate that data loading has started
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                // Simulate loading data from a repository (replace with your actual logic)
                val data = fetchDataFromRepository()

                // Update the UI state with the loaded data
                _uiState.update { it.copy(isLoading = false, items = data) }
                println("Data loaded successfully.")
            } catch (e: Exception) {
                // Handle errors by updating the UI state
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Error loading data: ${e.message}")
                }
            }
        }
    }


    /**
     * Simulates fetching data from a repository.
     *
     * This function is for demonstration purposes and should be replaced with actual data retrieval.
     *
     * @return A list of strings, representing fetched data.
     */
    private suspend fun fetchDataFromRepository(): List<Item> {
        // Simulate a network call or database operation
        //delay(2000) // Simulate a 2-second delay

        return listOf(Item.SAMPLE_ITEM) // Simulate success case
        throw Exception("Simulated network error") // Simulate error case
    }


    /**
     * Function to change sort order
     */
    fun changeSortOrder(newSortOrder: SortOrder) {
        _uiState.update { currentState ->
            val sortedItems = when (newSortOrder) {
                SortOrder.NAME_ASC -> currentState.items.sortedBy { it.name }
                SortOrder.NAME_DESC -> currentState.items.sortedByDescending { it.name }
                SortOrder.COUNT_ASC -> currentState.items.sortedBy { it.count }
                SortOrder.COUNT_DESC -> currentState.items.sortedByDescending { it.count }
                SortOrder.GROUP -> currentState.items.sortedBy { it.group?.name }
            }
            currentState.copy(items = sortedItems, sortOrder = newSortOrder)
        }
    }


    /**
     * Increase count on item click.
     *
     * @param item The item that was clicked.
     */
    fun increaseItemCount(item: Item) {
        updateItem(item) { it.copy(count = it.count + 1) }
    }


    /*
     * todo: Remove
     * Select item if no other item is selected.
     *
     * @param item The item that was clicked.
     */
    /*fun onItemHold(item: Item) {
        if (_selectedItems.value.isEmpty()) {
            _selectedItems.update { it + item }
        }
    }*/


    /**
     * Select / Unselect item.
     */
    fun toggleSelection(item: Item) = updateItem(item) { it.copy(isMarked = !it.isMarked) }


    /**
     * Edit item's name or group.
     */
    fun editItem(item: Item, name: String?, group: Group?) {
        updateItem(item) {
            it.copy(name = name ?: it.name, group = group)
        }
        unselectAllItems()
    }


    /**
     * General function to update any property of an Item.
     */
    fun updateItem(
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

    /**
     * Unselect all items.
     */
    fun unselectAllItems() = _uiState.update { state ->
        state.copy(items = state.items.map { it.copy(isMarked = false) })
    }

    /**
     * Select all items.
     */
    fun selectAllItems() = _uiState.update { state ->
        state.copy(items = state.items.map { it.copy(isMarked = true) })
    }

    /**
     * If all items are selected, unselect all. Otherwise, select all.
     */
    fun selectUnselectAllItems() {
        val allSelected = _uiState.value.items.all { it.isMarked }

        if (allSelected) unselectAllItems() else selectAllItems()
    }


    /**
     * Remove items.
     */
    fun removeItems() {
        // Find selected items
        val selectedItems = _uiState.value.items.filter { it.isMarked }

        // Remove them
        _uiState.update { state ->
            state.copy(items = state.items.filterNot { it in selectedItems })
        }
    }


    /**
     * Add item.
     */
    fun addItem(item: Item) {
        _uiState.update { state ->
            state.copy(items = state.items + item)
        }
    }


    /**
     * Reset count for items in list.
     */
    fun resetCount() {
        // Find selected items
        val selectedItems = _uiState.value.items.filter { it.isMarked }

        _uiState.update { state ->
            state.copy(items = state.items.map { item ->
                if (item in selectedItems) item.copy(count = 0)
                else item
            })
        }
    }

    /**
     * Revert changes made during current session
     */
    fun revertChanges() {
        // Find selected items
        val selectedItems = _uiState.value.items.filter { it.isMarked }

        // Switch items values with data from _uiStateCopy
        _uiState.update { state ->
            state.copy(items = state.items.map { item ->
                if (item in selectedItems) _uiStateCopy.items.find { it.id == item.id }!!
                else item
            })
        }

    }

}