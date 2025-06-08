package org.krakos01.count.Data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import org.krakos01.count.Model.GroupWithItems
import org.krakos01.count.Model.Item


@Dao
interface ItemDao {
    @Insert
    suspend fun insert(item: Item)

    @Query("SELECT * FROM items")
    fun getAllItems(): Flow<List<Item>>

    @Query("DELETE FROM items WHERE id = :id")
    suspend fun deleteItemById(id: Int)

    @Transaction
    @Query("SELECT * FROM groups")
    fun getGroupsWithItems(): Flow<List<GroupWithItems>>
}
