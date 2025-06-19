package org.krakos01.count

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.krakos01.count.Data.ItemDao
import org.krakos01.count.Model.Item


data class CountUiState(
    val isLoading: Boolean = false,
    val items: List<Item> = emptyList(),
    val errorMessage: String? = null,
)


class CountViewModel(private val itemDao: ItemDao) : ViewModel() {

    // UI state of the app
    val uiState: StateFlow<CountUiState> =
        itemDao.getAllItems()
            .map { itemList ->
                CountUiState(isLoading = false, items = itemList)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = CountUiState()
            )

    // Represents selected items
    private val _selectedItems = MutableStateFlow<List<Item>>(emptyList())
    val selectedItems: StateFlow<List<Item>> = _selectedItems.asStateFlow()


    /**
     * Increase count on item click.
     *
     * @param item The item that was clicked.
     */
    fun increaseItemCount(item: Item) = viewModelScope.launch(Dispatchers.IO) {
        itemDao.updateItemCount(item.id, item.count + 1)
    }


    /**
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
    fun toggleSelection(item: Item) {
        _selectedItems.update {
            if (it.contains(item)) {
                it - item
            } else {
                it + item
            }
        }
      //  updateItem(item) { it.toggleMarked() }
    }


    /**
     * General function to update any property of an Item.
     */
    /*
    private fun updateItem(
        item: Item,
        update: (Item) -> Item
    ) {
        _uiState.update { currentState ->
            currentState.copy(
                items = currentState.items.map { currentItem ->
                    if (currentItem == item) update(currentItem)
                    else currentItem
                }
            )
        }
    }

     */


    /**
     * Unselect all items.
     */
    fun unselectItems() = _selectedItems.update { emptyList() }

}