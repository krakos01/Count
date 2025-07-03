package org.krakos01.count.Model

import androidx.compose.runtime.mutableStateOf
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import kotlinx.datetime.LocalDateTime

@Entity(tableName = "items")
data class Item(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String?,
    val count: Float,
    @ColumnInfo(name = "date_of_last_change") val dateOfLastChange: LocalDateTime,
    @ColumnInfo(name = "group_id")
    val groupId: Int?
) {
    @Ignore
    val isMarked = mutableStateOf(false)
    fun setMarked(marked: Boolean) { isMarked.value = marked }


    // More trouble than it's worth
    //
    // Compare only by id, because dateOfLastChange sometimes introduces errors and
    // we assume that id is unique.
    //    override fun equals(other: Any?): Boolean {
    //        return other is Item && other.id == id
    //    }
    //
    //    override fun hashCode(): Int {
    //        return id.hashCode()
    //    }


    companion object {
        val SAMPLE_ITEM = Item(
            1,
            "Sample Item",
            "Lorem ipsum dolor sit amet, consectetur adipiscing elit.",
            0F,
            LocalDateTime(2024, 10, 27, 10, 30),
            null,
        )
    }
}