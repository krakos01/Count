package org.krakos01.count.Model

import androidx.compose.runtime.Immutable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.datetime.LocalDateTime

@Immutable
@Entity(tableName = "items")
data class Item(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String?,
    val count: Float,
    @ColumnInfo(name = "date_of_last_change") val dateOfLastChange: LocalDateTime,
    val group: String?,
    @ColumnInfo(name = "usage_dates", defaultValue = "''") val usageDates: String = ""
) {
    companion object {
        val SAMPLE_ITEM = Item(
            1,
            "Sample Item",
            "Lorem ipsum dolor sit amet, consectetur adipiscing elit.",
            0F,
            LocalDateTime(2024, 10, 27, 10, 30),
            "Bluzka",
        )

        val SAMPLE_ITEM_NO_DESCRIPTION = Item(
            1,
            "Sample Item",
            "",
            0F,
            LocalDateTime(2024, 10, 27, 10, 30),
            "Bluzka",
        )
    }
}