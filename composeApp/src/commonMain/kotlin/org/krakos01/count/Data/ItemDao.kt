package org.krakos01.count.Data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDateTime
import org.krakos01.count.Model.GroupWithItems
import org.krakos01.count.Model.Item


@Dao
interface ItemDao {
    // Add new item
    @Insert
    suspend fun insert(item: Item)

    // Get all items
    @Query("SELECT * FROM `items`")
    fun getAllItems(): Flow<List<Item>>

    // Delete item based on id
    @Query("DELETE FROM `items` WHERE `id` = :id")
    suspend fun deleteItemById(id: Int)

    // Get all groups with items, required for relationship between item and group
    @Transaction
    @Query("SELECT * FROM `groups`")
    fun getGroupsWithItems(): Flow<List<GroupWithItems>>

    // Update item
    @Query("UPDATE `items` SET `name` = :name WHERE `id` = :id")
    fun updateItemName(id: Int, name: String)

    @Query("UPDATE `items` SET `count` = :count WHERE `id` = :id")
    fun updateItemCount(id: Int, count: Int)

    @Query("UPDATE `items` SET `date_of_last_change` = :dateOfLastChange WHERE `id` = :id")
    fun updateItemDateOfLastChange(id: Int, dateOfLastChange: LocalDateTime)

    @Query("UPDATE `items` SET `groupId` = :groupId WHERE `id` = :id")
    fun updateItemGroup(id: Int, groupId: Int)
}
