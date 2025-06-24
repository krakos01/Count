package org.krakos01.count

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import org.krakos01.count.di.initKoin

fun main() {
    initKoin {}
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Count",
        ) {
            App()
        }
    }
}