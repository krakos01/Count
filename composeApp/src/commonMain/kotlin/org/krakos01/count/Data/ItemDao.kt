package org.krakos01.count.Data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDateTime
import org.krakos01.count.Model.GroupWithItems
import org.krakos01.count.Model.Item


@Dao
interface ItemDao {
    // Add new item
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(item: Item)

    // Get all items
    @Query("SELECT * FROM items")
    fun getAllItems(): Flow<List<Item>>

    // Get all items
    @Query("SELECT * FROM items ORDER BY lower(name) ASC")
    fun getAllItemsSortedByNameAsc(): Flow<List<Item>>

    @Query("SELECT * FROM items ORDER BY lower(name) DESC")
    fun getAllItemsSortedByNameDesc(): Flow<List<Item>>

    @Query("SELECT * FROM items ORDER BY count ASC") // Assuming 'count' is a column name
    fun getAllItemsSortedByCountAsc(): Flow<List<Item>>

    @Query("SELECT * FROM items ORDER BY count DESC") // Assuming 'count' is a column name
    fun getAllItemsSortedByCountDesc(): Flow<List<Item>>

    @Query("SELECT * FROM items ORDER BY group_id ASC")
    fun getAllItemsSortedByGroupAsc(): Flow<List<Item>>

    @Query("SELECT * FROM items ORDER BY group_id DESC")
    fun getAllItemsSortedByGroupDesc(): Flow<List<Item>>

    // Delete item based on id
    @Query("DELETE FROM `items` WHERE `id` = :id")
    suspend fun deleteItemById(id: Int)

    // Get all groups with items, required for relationship between item and group
    @Transaction
    @Query("SELECT * FROM `groups`")
    fun getGroupsWithItems(): Flow<List<GroupWithItems>>

    // Update item
    @Query("UPDATE `items` SET `name` = :name WHERE `id` = :id")
    suspend fun updateItemName(id: Int, name: String)

    @Query("UPDATE `items` SET `count` = :count WHERE `id` = :id")
    suspend fun updateItemCount(id: Int, count: Float)

    @Query("UPDATE `items` SET `date_of_last_change` = :dateOfLastChange WHERE `id` = :id")
    suspend fun updateItemDateOfLastChange(id: Int, dateOfLastChange: LocalDateTime)

    @Query("UPDATE `items` SET `group_id` = :groupId WHERE `id` = :id")
    suspend fun updateItemGroup(id: Int, groupId: Int?)

    @Query("UPDATE `items` SET `description` = :description WHERE `id` = :id")
    suspend fun updateItemDescription(id: Int, description: String?)
}
