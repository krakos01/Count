import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.krakos01.count.CountViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CountViewModelTest {

    @OptIn(ExperimentalCoroutinesApi::class)
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val viewModel = CountViewModel()
    private var uiState = viewModel.uiState.value

    @Test
    fun countViewModel_CheckboxClick_IsMarkedPropertyChanges() = runTest {
        viewModel.loadData()
        uiState = viewModel.uiState.value
        var item = uiState.items.first()

        // Assert that clicking on checkbox changed isMarked property in both ways
        viewModel.toggleSelection(item)
        uiState = viewModel.uiState.value
        item = uiState.items.first()
        assertTrue(item.isMarked)

        // Assert that clicking again decreases selected items list size
        viewModel.toggleSelection(item)
        uiState = viewModel.uiState.value
        item = uiState.items.first()
        assertFalse(item.isMarked)
    }


    @Test
    fun countViewModel_ListItemClick_CountIncreases() = runTest {
        viewModel.loadData()
        uiState = viewModel.uiState.value
        var item = uiState.items.first()
        val currentCount = item.count

        viewModel.increaseItemCount(item)

        uiState = viewModel.uiState.value
        item = uiState.items.first()
        // Assert that item's count increases after clicking on it
        assertEquals(currentCount+1, item.count)
    }

}