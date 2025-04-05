
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import org.krakos01.count.App
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class AppTest {

    @Test
    fun bottomSheet_ListItemSelected_bottomSheetAppears() = runComposeUiTest {

        setContent {
            App()
        }

        // Assert that initially bottomSheet is not displayed
        onNodeWithTag("bottomSheet").assertDoesNotExist()

        // Select item
        onAllNodesWithTag("checkbox").onFirst().assertExists()
        onAllNodesWithTag("checkbox").onFirst().performClick()

        // Assert that after selecting item bottomSheet is displayed
        onNodeWithTag("bottomSheet").assertExists()
    }


    @Test
    fun bottomSheet_NoItemsSelected_bottomSheetNotAppears() = runComposeUiTest {
        setContent {
            App()
        }

        // Assert that initially bottomSheet is not displayed
        onNodeWithTag("bottomSheet").assertDoesNotExist()
    }

}