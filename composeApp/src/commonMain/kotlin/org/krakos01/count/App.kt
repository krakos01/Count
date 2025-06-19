package org.krakos01.count

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.BottomSheetScaffold
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Icon
import androidx.compose.material.ListItem
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel
import org.krakos01.count.UI.HomeScreen

@OptIn(ExperimentalMaterialApi::class)
@Composable
@Preview
fun App() {
    val countVM: CountViewModel = koinViewModel()
    val uiState by countVM.uiState.collectAsState()
    val bottomSheetState = rememberBottomSheetScaffoldState()
    val coroutineScope = rememberCoroutineScope()

    MaterialTheme {
        BottomSheetScaffold(
            scaffoldState = bottomSheetState,
            sheetContent = {
                // Something is wrong here - if I do this in outer scope it doesn't work
                if (uiState.items.count { it.isMarked } > 0) {
                    Column(Modifier.testTag("bottomSheet")) {
                        Text(
                            "Actions",
                            modifier = Modifier.height(56.dp).fillMaxSize().wrapContentSize()
                        )
                        LazyColumn {
                            items(5) {
                                ListItem(
                                    text = { Text("Item $it") },
                                    icon = {
                                        Icon(
                                            Icons.Default.Favorite,
                                            contentDescription = "Localized description"
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        ) {
            HomeScreen(
                countVM::increaseItemCount,
                //countVM::onItemHold,
                countVM::toggleSelection,
                uiState.items,
                //selectedItems.value.toList()
            )
        }
    }
}




/*
 *  Jeśli item/-y zaznaczony/e (np. poprzez przytrzymanie) -> count++
 *  Jeśli nic nie zaznaczone -> Co dodać? Item / Group
 *  Jeśli itemy zaznaczone i FAB przytrzymany -> Dodać czy odjąć? (count++/--)
 *  Zawsze można cofnąć zmianę (pojawi się ikonka przy fab), jeśli nie zostanie cofnięta, np.
 *  zaznaczjąc inny item, albo klikając na FAB, to zmiana zostaje zatwierdzona.


@Composable
fun FAB() {
    FloatingActionButton(
        onClick = {},
        backgroundColor = MaterialTheme.colors.primary
    ) {
        Icon(Plus, null)
    }
}
*/
