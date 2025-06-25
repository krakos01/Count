package org.krakos01.count.Data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDateTime
import org.krakos01.count.Model.GroupWithItems
import org.krakos01.count.Model.Item

class FakeItemDao : ItemDao {
    private val itemsFlow = MutableStateFlow<List<Item>>(emptyList())
    private var currentItems: MutableList<Item> = mutableListOf()

    override suspend fun insert(item: Item) {
        val existingIndex = currentItems.indexOfFirst { it.id == item.id }
        if (existingIndex != -1) {
            currentItems[existingIndex] = item // Replace if ID exists
        } else {
            currentItems.add(item)
        }
        updateData(currentItems)
    }

    override fun getAllItemsSortedByNameAsc(): Flow<List<Item>> {
        return itemsFlow.map { list -> list.sortedBy { it.name } }
    }

    override fun getAllItemsSortedByNameDesc(): Flow<List<Item>> {
        return itemsFlow.map { list -> list.sortedByDescending { it.name } }
    }

    override fun getAllItemsSortedByCountAsc(): Flow<List<Item>> {
        return itemsFlow.map { list -> list.sortedBy { it.count } }
    }

    override fun getAllItemsSortedByCountDesc(): Flow<List<Item>> {
        return itemsFlow.map { list -> list.sortedByDescending { it.count } }
    }

    override fun getAllItemsSortedByGroupAsc(): Flow<List<Item>> {
        return itemsFlow.map { list -> list.sortedBy { it.groupId } }
    }

    override fun getAllItemsSortedByGroupDesc(): Flow<List<Item>> {
        return itemsFlow.map { list -> list.sortedByDescending { it.groupId } }
    }

    override suspend fun deleteItemById(id: Int) {
        currentItems.removeIf { it.id == id }
        updateData(currentItems)
    }

    override fun getGroupsWithItems(): Flow<List<GroupWithItems>> {
        TODO("Not yet implemented")
    }

    override suspend fun updateItemName(id: Int, name: String) {
        val itemIndex = currentItems.indexOfFirst { it.id == id }
        if (itemIndex != -1) {
            val oldItem = currentItems[itemIndex]
            currentItems[itemIndex] = oldItem.copy(name = name)
            updateData(currentItems)
        }
    }

    override suspend fun updateItemCount(id: Int, count: Int) {
        val itemIndex = currentItems.indexOfFirst { it.id == id }
        if (itemIndex != -1) {
            val oldItem = currentItems[itemIndex]
            currentItems[itemIndex] = oldItem.copy(count = count)
            updateData(currentItems)
        }
    }

    override suspend fun updateItemDateOfLastChange(id: Int, dateOfLastChange: LocalDateTime) {
        val itemIndex = currentItems.indexOfFirst { it.id == id }
        if (itemIndex != -1) {
            val oldItem = currentItems[itemIndex]
            currentItems[itemIndex] = oldItem.copy(dateOfLastChange = dateOfLastChange)
            updateData(currentItems)
        }
    }

    override suspend fun updateItemGroup(id: Int, groupId: Int?) {
        val itemIndex = currentItems.indexOfFirst { it.id == id }
        if (itemIndex != -1) {
            val oldItem = currentItems[itemIndex]
            currentItems[itemIndex] = oldItem.copy(groupId = groupId)
            updateData(currentItems)
        }
    }

    // --- Utility methods for test setup ---
    suspend fun addItems(vararg itemsToAdd: Item) {
        itemsToAdd.forEach { insert(it) } // Use existing insert logic for consistency
    }

    // Helper to update the flow and the list
    private fun updateData(newItems: List<Item>) {
        currentItems = newItems.toMutableList()
        itemsFlow.value = currentItems.toList() // Emit a new immutable list
    }

    fun clearAll() {
        updateData(emptyList())
    }
}