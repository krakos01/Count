package org.krakos01.count.Model

import kotlinx.datetime.LocalDateTime
import org.krakos01.count.Utils.nowDateTime
import java.util.concurrent.atomic.AtomicInteger


data class Item(
    val id: Int = generateId(),
    val name: String,
    val group: Group?,
    val count: Int = 0,
    val dateOfLastChange: LocalDateTime = nowDateTime(),
    val isMarked: Boolean = false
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
        private val idCounter = AtomicInteger(0)

        fun generateId(): Int {
            return idCounter.incrementAndGet()
        }

        val SAMPLE_ITEM = Item(
            0,
            "Sample Item",
            null,
            0,
            LocalDateTime(2023, 10, 27, 10, 30),
            false
        )
    }
}