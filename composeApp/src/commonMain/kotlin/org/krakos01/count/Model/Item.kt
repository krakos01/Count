package org.krakos01.count.Model

import kotlinx.datetime.LocalDateTime


data class Item(
    val id: Int,
    val name: String,
    val group: Group?,
    val count: Int,
    val dateOfLastChange: LocalDateTime,
    val isMarked: Boolean
) {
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
            null,
            0,
            LocalDateTime(2023, 10, 27, 10, 30),
            false
        )
    }
}