package org.krakos01.count.Model

import kotlinx.datetime.toKotlinLocalDateTime
import org.krakos01.count.Model.Item.Companion.SAMPLE_ITEM
import java.time.LocalDateTime
import kotlin.test.Test

class ItemTest {

    @Test
    fun isMarkedDefaultsToNotSet() {
        val item = SAMPLE_ITEM
        assert(!item.isMarked.value)
    }

    @Test
    fun setMarkedToTrue() {
        val item = SAMPLE_ITEM
        // Call setMarked(true) and then verify that isMarked.value is true.
        item.setMarked(true)
        assert(item.isMarked.value)
    }

    @Test
    fun setMarkedToFalse() {
        val item = SAMPLE_ITEM
        // Call setMarked(false) after it has been set to true, and then verify that isMarked.value is false.
        item.setMarked(false)
        assert(!item.isMarked.value)
    }


    @Suppress("NewApi")
    @Test
    fun multipleItemInstancesIndependentIsMarkedState() {
        // Create multiple Item instances, call setMarked on one, and verify that the isMarked state of other instances remains unaffected.
        val item1 = Item(0, "item1", "", 0F, LocalDateTime.now().toKotlinLocalDateTime(), group = "" )
        val item2 = Item(1, "item1", "", 0F, LocalDateTime.now().toKotlinLocalDateTime(), group = "" )

        item1.setMarked(true)
        assert(item1.isMarked.value)
        assert(!item2.isMarked.value)
    }
}