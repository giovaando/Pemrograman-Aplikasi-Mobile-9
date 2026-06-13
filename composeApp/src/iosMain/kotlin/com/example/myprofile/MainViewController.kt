package com.example.myprofile

import androidx.compose.ui.window.ComposeUIViewController
import com.example.myprofile.di.initKoin

fun MainViewController() = ComposeUIViewController(
    configure = { initKoin() }
) {
    App()
}
