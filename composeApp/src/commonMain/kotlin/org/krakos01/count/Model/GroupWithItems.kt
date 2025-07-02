package org.krakos01.count.Model

import androidx.room.Embedded
import androidx.room.Relation

data class GroupWithItems(
    @Embedded val group: Group,
    @Relation(
        parentColumn = "id",
        entityColumn = "group_id"
    )
    val items: List<Item>
)
