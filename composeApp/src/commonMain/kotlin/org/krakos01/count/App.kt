package org.krakos01.count

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.BottomSheetScaffold
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.Icon
import androidx.compose.material.ListItem
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.krakos01.count.IconUtils.Plus
import org.krakos01.count.Screen.HomeScreen

@OptIn(ExperimentalMaterialApi::class)
@Composable
@Preview
fun App() {
    val countVM = CountViewModel()
    val state = rememberBottomSheetScaffoldState()
    val scope = rememberCoroutineScope()

    val selectedItems = countVM.selectedItems.collectAsState()

    MaterialTheme {
        BottomSheetScaffold(
            scaffoldState = state,
            sheetContent = {
                if (selectedItems.value.count() > 0) {
                   Column {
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
                countVM::onItemClick,
                //countVM::onItemHold,
                countVM::onCheckboxClick,
                selectedItems.value.toList()
            )
        }
    }
}

/*
 * todo: Jeśli item/-y zaznaczony/e (np. poprzez przytrzymanie) -> count++
 *       Jeśli nic nie zaznaczone -> Co dodać? Item / Group
 *       Jeśli itemy zaznaczone i FAB przytrzymany -> Dodać czy odjąć? (count++/--)
 *       Zawsze można cofnąć zmianę (pojawi się ikonka przy fab), jeśli nie zostanie cofnięta, np.
 *       zaznaczjąc inny item, albo klikając na FAB, to zmiana zostaje zatwierdzona.
 */
@Composable
fun FAB() {
    FloatingActionButton(
        onClick = {},
        backgroundColor = MaterialTheme.colors.primary
    ) {
        Icon(Plus, null)
    }
}