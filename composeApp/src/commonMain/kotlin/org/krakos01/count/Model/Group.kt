package org.krakos01.count.Model

data class Group(
    val id: Int,
    val name: String,
    var items: List<Item>
)
