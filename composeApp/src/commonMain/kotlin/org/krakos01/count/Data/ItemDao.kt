package org.krakos01.count.Data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDateTime
import org.krakos01.count.Model.Item


@Dao
interface ItemDao {
    // Add new item
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(item: Item)

    // Get all items
    @Query("SELECT * FROM items")
    fun getAllItems(): Flow<List<Item>>

    // Get item by id
    @Query("SELECT * FROM `items` WHERE `id` = :id")
    fun getItemById(id: Int): Flow<Item?>

    // Delete item based on id
    @Query("DELETE FROM `items` WHERE `id` = :id")
    suspend fun deleteItemById(id: Int)

    @Query("""UPDATE items SET count = count + 1, date_of_last_change = :dateTime,
        usage_dates = CASE WHEN instr(',' || usage_dates || ',', ',' || :date || ',') > 0
        THEN usage_dates WHEN usage_dates = '' THEN :date ELSE usage_dates || ',' || :date END
        WHERE id = :id""")
    suspend fun recordUsage(id: Int, dateTime: LocalDateTime, date: String)

    @Query("UPDATE items SET usage_dates = :dates WHERE id = :id")
    suspend fun updateUsageDates(id: Int, dates: String)

    // Update item
    @Query("UPDATE `items` SET `name` = :name WHERE `id` = :id")
    suspend fun updateItemName(id: Int, name: String)

    @Query("UPDATE `items` SET `count` = :count WHERE `id` = :id")
    suspend fun updateItemCount(id: Int, count: Float)

    @Query("UPDATE `items` SET `date_of_last_change` = :dateOfLastChange WHERE `id` = :id")
    suspend fun updateItemDateOfLastChange(id: Int, dateOfLastChange: LocalDateTime)

    @Query("UPDATE `items` SET `group` = :group WHERE `id` = :id")
    suspend fun updateItemGroup(id: Int, group: String?)

    @Query("UPDATE `items` SET `description` = :description WHERE `id` = :id")
    suspend fun updateItemDescription(id: Int, description: String?)
}
