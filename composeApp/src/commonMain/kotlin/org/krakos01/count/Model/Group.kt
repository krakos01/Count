package org.krakos01.count.Model

import java.util.concurrent.atomic.AtomicInteger

data class Group(
    val id: Int = generateId(),
    val name: String,
    var items: List<Item> = emptyList()
) {
    companion object {
        private val allGroups = mutableMapOf<Int, Group>() // Map to store objects

        private val idCounter = AtomicInteger(0)

        fun generateId(): Int {
            return idCounter.incrementAndGet()
        }

        fun add(group: Group) {
            allGroups[group.id] = group
        }

        fun remove(id: Int) {
            allGroups.remove(id)
        }

        fun findById(id: Int): Group? {
            return allGroups[id]
        }

        fun findByName(name: String): Group? {
            return allGroups.values.find { it.name == name }
        }

        fun update(group: Group) {
            allGroups[group.id] = group
        }

        fun getAll(): List<Group> {
            return allGroups.values.toList()
        }
    }
}