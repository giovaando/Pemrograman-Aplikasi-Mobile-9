package com.example.myprofile

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.myprofile.di.appModules
import org.koin.core.context.startKoin

fun main() {
    startKoin {
        modules(appModules)
    }
    application {
        Window(onCloseRequest = ::exitApplication, title = "Notes App") {
            App()
        }
    }
}
