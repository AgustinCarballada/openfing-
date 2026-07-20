package me.ragus.openfing_plus

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import me.ragus.openfing_plus.App

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "OpenFing+",
        state = WindowState(size = DpSize(1200.dp, 800.dp)),
        undecorated = true,
        transparent = true
    ) {
        App()
    }
}
