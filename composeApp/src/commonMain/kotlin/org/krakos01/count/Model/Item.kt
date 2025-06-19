package org.krakos01.count.Model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import kotlinx.datetime.LocalDateTime
import org.krakos01.count.Utils.nowDateTime
import java.util.concurrent.atomic.AtomicInteger

@Entity(tableName = "items")
data class Item(
    @PrimaryKey(autoGenerate = true) val id: Int,
    val name: String,
    val count: Int,
    @ColumnInfo(name = "date_of_last_change") val dateOfLastChange: LocalDateTime,
    val groupId: Int?
) {

    @Ignore
    var isMarked: Boolean = false

    fun toggleMarked(): Item {
        return this.copy().apply { this.isMarked = !this@Item.isMarked }
    }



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
            0,
            LocalDateTime(2023, 10, 27, 10, 30),
            null,
        ).apply { isMarked = false }
    }
}