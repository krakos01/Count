package org.krakos01.count.Data


import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.toKotlinLocalDateTime
import org.junit.Test
import org.krakos01.count.Model.Item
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
    fun insertItemAddsItemToDao() = runTest {
        // Act
        itemRepository.insertItem(sampleItem1)

        // Assert: Check the state of the fake DAO
        val itemInDao = fakeItemDao.getAllItems().first().first()
        assertEquals(sampleItem1, itemInDao)
        assertEquals(1, fakeItemDao.getAllItems().first().size)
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
        val itemInDao = fakeItemDao.getAllItems().first().first()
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
        assertEquals(1, fakeItemDao.getAllItems().first().size)
        assertEquals(sampleItem2, fakeItemDao.getAllItems().first().first())
    }

}