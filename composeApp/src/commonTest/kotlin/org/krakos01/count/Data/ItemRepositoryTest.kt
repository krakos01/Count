package org.krakos01.count.Data


import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.toKotlinLocalDateTime
import org.junit.Test
import org.krakos01.count.Model.Item
import org.krakos01.count.Utils.SortOrder
import java.time.LocalDateTime
import kotlin.test.BeforeTest
import kotlin.test.assertEquals

@Suppress("NewApi")
class ItemRepositoryTest {
    private lateinit var fakeItemDao: ItemDao
    private lateinit var itemRepository: ItemRepositoryImpl

    // Sample data
    private val sampleItem1 = Item(
        id = 1,
        name = "Apple",
        count = 10F,
        dateOfLastChange = LocalDateTime.now().toKotlinLocalDateTime(),
        group = "",
        description = "")
    private val sampleItem2 = Item(
        id = 2,
        name = "Banana",
        count = 15F,
        dateOfLastChange = LocalDateTime.now().toKotlinLocalDateTime(),
        group = "",
        description = "")

    @BeforeTest
    fun setUp() {
        fakeItemDao = FakeItemDao()
        itemRepository = ItemRepositoryImpl(fakeItemDao)
    }

    @Test
    fun getAllItemsStreamWithNameAscReturnsItemsSortedByName() = runTest {
        // 1. Arrange: Add data to the fake DAO
        fakeItemDao.insert(sampleItem1)
        fakeItemDao.insert(sampleItem2)

        // 2. Act: Call the repository method
        val resultFlow = itemRepository.getAllItemsStream(SortOrder.NAME_ASC)
        val resultList = resultFlow.first() // Collect the first emission

        // 3. Assert: Verify the result
        assertEquals(listOf(sampleItem1, sampleItem2), resultList)
    }

    @Test
    fun getAllItemsStreamWithCountDescReturnsItemsSortedByCountDesc() = runTest {
        // Arrange
        fakeItemDao.insert(sampleItem1)
        fakeItemDao.insert(sampleItem2) // Apple (10), Banana (15)

        // Act
        val resultFlow = itemRepository.getAllItemsStream(SortOrder.COUNT_DESC)
        val resultList = resultFlow.first()

        // Assert
        assertEquals(listOf(sampleItem2, sampleItem1), resultList) // Banana, Apple
    }


    @Test
    fun insertItemAddsItemToDao() = runTest {
        // DAO is initially empty

        // Act
        itemRepository.insertItem(sampleItem1)

        // Assert: Check the state of the fake DAO
        val itemInDao = fakeItemDao.getAllItemsSortedByNameAsc().first().first()
        assertEquals(sampleItem1, itemInDao)
        assertEquals(1, fakeItemDao.getAllItemsSortedByNameAsc().first().size)
    }

    @Test
    fun updateItemModifiesItemInDao() = runTest {
        // Arrange
        fakeItemDao.insert(sampleItem1)
        val updatedItem = sampleItem1.copy(name = "Golden Apple", count = 12F)

        // Act
        itemRepository.updateItemName(1, updatedItem.name)
        itemRepository.updateItemCount(1, updatedItem.count)

        // Assert
        val itemInDao = fakeItemDao.getAllItemsSortedByNameAsc().first().first()
        assertEquals(updatedItem, itemInDao)
        assertEquals("Golden Apple", itemInDao.name)
        assertEquals(12F, itemInDao.count)
    }

    @Test
    fun deleteItemRemovesItemFromDao() = runTest {
        // Arrange
        fakeItemDao.insert(sampleItem1)
        fakeItemDao.insert(sampleItem2)

        // Act
        itemRepository.deleteItemById(1)

        // Assert
        assertEquals(1, fakeItemDao.getAllItemsSortedByNameAsc().first().size)
        assertEquals(sampleItem2, fakeItemDao.getAllItemsSortedByNameAsc().first().first())
    }

}