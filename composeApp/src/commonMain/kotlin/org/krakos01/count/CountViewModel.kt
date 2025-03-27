package org.krakos01.count

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.krakos01.count.Model.Item

/**
 * Represents the UI state for a screen.
 *
 * @property isLoading Indicates if data is currently being loaded.
 * @property items The list of items displayed on the screen.
 * @property errorMessage An optional error message to display.
 */
data class CountUiState(
    val isLoading: Boolean = false,
    val items: List<String> = emptyList(),
    val errorMessage: String? = null,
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

    // Represents selected items
    private val _selectedItems = MutableStateFlow<List<Item>>(emptyList())
    val selectedItems: StateFlow<List<Item>> = _selectedItems.asStateFlow()
   // val selectedItemsCount = _selectedItems.asStateFlow().value.count()


    /**
     * Loads data from the repository.
     *
     * Updates the UI state to reflect loading, success, or error conditions.
     */
    fun loadData() {
        // Indicate that data loading has started
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                // Simulate loading data from a repository (replace with your actual logic)
                val data = fetchDataFromRepository()

                // Update the UI state with the loaded data
                _uiState.update { it.copy(isLoading = false, items = data) }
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
    private suspend fun fetchDataFromRepository(): List<String> {
        // Simulate a network call or database operation
        delay(2000) // Simulate a 2-second delay
        //return (1..10).map { "Item $it" } // Simulate success case
        throw Exception("Simulated network error") // Simulate error case
    }

    /**
     * Select / Unselect item if at least one is selected.
     * Increase count otherwise.
     *
     * @param item The item that was clicked.
     */
    fun onItemClick(item: Item) {
        if (_selectedItems.value.isNotEmpty()) {
            _selectedItems.update {
                if (it.contains(item)) {
                    it - item
                } else {
                    it + item
                }
            }

        }
        else {
            item.count++
        }
    }

    /**
     * Select item if no other item is selected.
     *
     * @param item The item that was clicked.
     */
    fun onItemHold(item: Item) {
        if (_selectedItems.value.isEmpty()) {
            _selectedItems.update { it + item }
        }
    }

    /**
     * Unselect all items.
     */
    fun unselectItems() = _selectedItems.update { emptyList() }


    /**
     * Clears the error message.
     */
    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}