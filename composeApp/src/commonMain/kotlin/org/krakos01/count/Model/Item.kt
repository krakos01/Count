package org.krakos01.count.Model

import kotlinx.datetime.LocalDateTime


data class Item(
    val id: Int,
    val name: String,
    val group: Group?,
    var count: Int,
    var dateOfLastChange: LocalDateTime,
    var marked: Boolean
)