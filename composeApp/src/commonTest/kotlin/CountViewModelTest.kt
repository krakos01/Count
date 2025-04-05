import org.krakos01.count.CountViewModel
import org.krakos01.count.Model.Item
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CountViewModelTest {
    private val viewModel = CountViewModel()

    @Test
    fun countViewModel_CheckboxClick_SelectedItemsSizeChanges() {
        val initialSize = viewModel.selectedItems.value.size

        // Assert that clicking on checkbox increases selected items list size
        viewModel.onCheckboxClick(Item.SAMPLE_ITEM)
        assertEquals(initialSize+1, viewModel.selectedItems.value.size)

        // Assert that clicking again decreases selected items list size
        viewModel.onCheckboxClick(Item.SAMPLE_ITEM)
        assertEquals(initialSize, viewModel.selectedItems.value.size)
    }

    @Test
    fun countViewModel_CheckboxClickWhenItemNotInList_SelectedItemsContainsItem() {
        viewModel.onCheckboxClick(Item.SAMPLE_ITEM)

        // Assert that clicking on checkbox adds item to selected items list
        assertTrue(viewModel.selectedItems.value.contains(Item.SAMPLE_ITEM))
    }

    @Test
    fun countViewModel_CheckboxClickWhenItemAlreadyInList_SelectedItemsDoesNotContainItem() {
        viewModel.onCheckboxClick(Item.SAMPLE_ITEM)

        // Assert that item is in list
        assertTrue(viewModel.selectedItems.value.contains(Item.SAMPLE_ITEM))

        viewModel.onCheckboxClick(Item.SAMPLE_ITEM)
        // Assert that clicking on unchecking checkbox removes item from selected items list
        assertTrue(!viewModel.selectedItems.value.contains(Item.SAMPLE_ITEM))

    }


    @Test
    fun countViewModel_ListItemClick_CountIncreases() {
        val currentCount = Item.SAMPLE_ITEM.count
        viewModel.onItemClick(Item.SAMPLE_ITEM)

        // Assert that item's count increases after clicking on it
        assertEquals(currentCount+1, Item.SAMPLE_ITEM.count)
    }

}