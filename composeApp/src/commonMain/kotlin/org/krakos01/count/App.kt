package org.krakos01.count

import androidx.compose.material.FloatingActionButton
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.runtime.Composable
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.krakos01.count.IconUtils.Plus
import org.krakos01.count.Screen.HomeScreen

@Composable
@Preview
fun App() {
    MaterialTheme {
        Scaffold(
            floatingActionButton = { FAB() }
        ) {
            HomeScreen()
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