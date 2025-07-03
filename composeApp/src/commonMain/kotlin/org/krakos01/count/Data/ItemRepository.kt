package org.krakos01.count.Data

import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDateTime
import org.krakos01.count.Model.Item
import org.krakos01.count.Utils.SortOrder

interface ItemRepository {
    fun getAllItemsStream(sortOrder: SortOrder = SortOrder.NAME_ASC): Flow<List<Item>>
    suspend fun deleteItemById(id: Int)
    suspend fun insertItem(item: Item)
    suspend fun updateItemName(id: Int, name: String)
    suspend fun updateItemCount(id: Int, count: Float)
    suspend fun updateItemGroup(id: Int, groupId: Int?)
    suspend fun updateItemDateOfLastChange(id: Int, dateOfLastChange: LocalDateTime)
    suspend fun updateItemDescription(id: Int, description: String?)
}

class ItemRepositoryImpl(private val itemDao: ItemDao): ItemRepository {
    override fun getAllItemsStream(sortOrder: SortOrder): Flow<List<Item>> {
        return when (sortOrder) {
            SortOrder.NAME_ASC -> itemDao.getAllItemsSortedByNameAsc()
            SortOrder.NAME_DESC -> itemDao.getAllItemsSortedByNameDesc()
            SortOrder.COUNT_ASC -> itemDao.getAllItemsSortedByCountAsc()
            SortOrder.COUNT_DESC -> itemDao.getAllItemsSortedByCountDesc()
            SortOrder.GROUP_ASC -> itemDao.getAllItemsSortedByGroupAsc()
            SortOrder.GROUP_DESC -> itemDao.getAllItemsSortedByGroupDesc()
        }
    }

    override suspend fun deleteItemById(id: Int) {
        itemDao.deleteItemById(id)
    }

    override suspend fun insertItem(item: Item) {
        itemDao.insert(item)
    }

    override suspend fun updateItemName(id: Int, name: String) {
        itemDao.updateItemName(id, name)
    }

    override suspend fun updateItemCount(id: Int, count: Float) {
        itemDao.updateItemCount(id, count)
    }

    override suspend fun updateItemGroup(id: Int, groupId: Int?) {
        itemDao.updateItemGroup(id, groupId)
    }

    override suspend fun updateItemDateOfLastChange(id: Int, dateOfLastChange: LocalDateTime) {
        itemDao.updateItemDateOfLastChange(id, dateOfLastChange)
    }

    override suspend fun updateItemDescription(id: Int, description: String?) {
        itemDao.updateItemDescription(id, description)
    }

}