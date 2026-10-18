package org.krakos01.count.Data

import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDateTime
import org.krakos01.count.Model.Item

interface ItemRepository {
    suspend fun recordUsage(id: Int, dateTime: LocalDateTime)
    suspend fun updateUsageDates(id: Int, dates: String)
    fun getAllItemsStream(): Flow<List<Item>>
    fun getItemById(id: Int): Flow<Item?>
    suspend fun deleteItemById(id: Int)
    suspend fun insertItem(item: Item)
    suspend fun updateItemName(id: Int, name: String)
    suspend fun updateItemCount(id: Int, count: Float)
    suspend fun updateItemGroup(id: Int, group: String?)
    suspend fun updateItemDateOfLastChange(id: Int, dateOfLastChange: LocalDateTime)
    suspend fun updateItemDescription(id: Int, description: String?)
}

class ItemRepositoryImpl(private val itemDao: ItemDao): ItemRepository {
    override suspend fun recordUsage(id: Int, dateTime: LocalDateTime) =
        itemDao.recordUsage(id, dateTime, dateTime.date.toString())

    override suspend fun updateUsageDates(id: Int, dates: String) = itemDao.updateUsageDates(id, dates)


    override fun getAllItemsStream(): Flow<List<Item>> = itemDao.getAllItems()

    override fun getItemById(id: Int): Flow<Item?> = itemDao.getItemById(id)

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

    override suspend fun updateItemGroup(id: Int, group: String?) {
        itemDao.updateItemGroup(id, group)
    }

    override suspend fun updateItemDateOfLastChange(id: Int, dateOfLastChange: LocalDateTime) {
        itemDao.updateItemDateOfLastChange(id, dateOfLastChange)
    }

    override suspend fun updateItemDescription(id: Int, description: String?) {
        itemDao.updateItemDescription(id, description)
    }

}