package io.github.epicarchitect.calendar.compose.sample.desktop

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import io.github.epicarchitect.calendar.compose.sample.App

fun main() = application {
    Window(
        title = "Compose Calendar",
        onCloseRequest = ::exitApplication,
    ) {
        App()
    }
}
