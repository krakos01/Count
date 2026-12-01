package org.krakos01.count.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import org.krakos01.count.UI.components.CountTopBar
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class, ExperimentalMaterial3Api::class)
class CountTopBarTest {
    @Test
    fun appTopBar_noItemsSelected_searchSortAndMenuOptionsAreDisplayed() = runComposeUiTest {
        setContent {
            CountTopBar(
                searchQuery = "",
                selectedCount = 0,
                scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(),
                onSearch = { },
                onSort = { },
                onAddItem = { },
                onSelectAll = { },
                onEditItem = { },
                onDeleteItems = { },
                onReset = { },
                onRevert = { },
                onPickerLauncher = { },
                darkModeOn = false,
                onThemeChange = { }
            )
        }

        // Assert that search button is displayed
        onNodeWithContentDescription("Search").assertExists()

        // Assert that sort button is displayed
        onNodeWithContentDescription("Sort").assertExists()

        // Assert that more button is displayed
        onNodeWithContentDescription("Dropdown menu").assertExists()
    }


    @Test
    fun appTopBar_itemsSelected_revertResetAndMenuOptionsAreDisplayed() =
        runComposeUiTest {
            setContent { CountTopBar(
                searchQuery = "",
                selectedCount = 1,
                scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(),
                onSearch = { },
                onSort = { },
                onAddItem = { },
                onSelectAll = { },
                onEditItem = { },
                onDeleteItems = { },
                onReset = { },
                onRevert = { },
                onPickerLauncher = { },
                darkModeOn = false,
                onThemeChange = { }
            ) }

            // Assert that revert button is displayed
            onNodeWithContentDescription("Revert changes").assertExists()

            // Reset is directly available; select all is inside the menu.
            onNodeWithContentDescription("Reset count").assertExists()
            onNodeWithContentDescription("Select/Unselect all").assertDoesNotExist()

            // Assert that more button is displayed
            onNodeWithContentDescription("Dropdown menu").assertExists()
        }

    @Test
    fun appTopBar_dropDownMenuClickedAndNoItemsSelected_dropDownMenuIsDisplayed() = runComposeUiTest {
        setContent { CountTopBar(
            searchQuery = "",
            selectedCount = 0,
            scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(),
            onSearch = { },
            onSort = { },
            onAddItem = { },
            onSelectAll = { },
            onEditItem = { },
            onDeleteItems = { },
            onReset = { },
            onRevert = { },
            onPickerLauncher = { },
            darkModeOn = false,
            onThemeChange = { }
        ) }

        // Perform click on menu button
        onNodeWithContentDescription("Dropdown menu").performClick()
        onNodeWithText("Add item").assertExists()
        onNodeWithText("Import data").assertExists()
        onNodeWithText("Export data").assertExists()
    }

    @Test
    fun appTopBar_dropDownMenuClickedAndOneItemSelected_dropDownMenuIsDisplayed() = runComposeUiTest {
        setContent { CountTopBar(
            searchQuery = "",
            selectedCount = 1,
            scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(),
            onSearch = { },
            onSort = { },
            onAddItem = { },
            onSelectAll = { },
            onEditItem = { },
            onDeleteItems = { },
            onReset = { },
            onRevert = { },
            onPickerLauncher = { },
            darkModeOn = false,
            onThemeChange = { }
        ) }

        // Perform click on menu button
        onNodeWithContentDescription("Dropdown menu").performClick()
        onNodeWithText("Edit").assertExists()
        onNodeWithText("Select all").assertExists()
        onNodeWithText("Reset count").assertDoesNotExist()
    }

    @Test
    fun appTopBar_dropDownMenuOpenAndButtonClicked_dropDownMenuCollapse() = runComposeUiTest {
        setContent { CountTopBar(
            searchQuery = "",
            selectedCount = 0,
            scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(),
            onSearch = { },
            onSort = { },
            onAddItem = { },
            onSelectAll = { },
            onEditItem = { },
            onDeleteItems = { },
            onReset = { },
            onRevert = { },
            onPickerLauncher = { },
            darkModeOn = false,
            onThemeChange = { }
        ) }

        // Open dropdown menu
        onNodeWithContentDescription("Dropdown menu").performClick()
        // Click on Add button
        onNodeWithText("Add item").performClick()
        // Assert that dropdown menu is not displayed
        onNodeWithText("Add item").assertDoesNotExist()
    }

    @Test
    fun appTopBar_sortButtonClicked_sortMenuOpen() = runComposeUiTest {
        setContent { CountTopBar(
            searchQuery = "",
            selectedCount = 0,
            scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(),
            onSearch = { },
            onSort = { },
            onAddItem = { },
            onSelectAll = { },
            onEditItem = { },
            onDeleteItems = { },
            onReset = { },
            onRevert = { },
            onPickerLauncher = { },
            darkModeOn = false,
            onThemeChange = { }
        ) }

        // Click on sort button
        onNodeWithContentDescription("Sort").performClick()
        // Assert that sort menu is displayed
        onNodeWithText("Name (A-Z)").assertExists()

    }
}