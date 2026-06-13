package com.example.myprofile.di

import org.koin.core.context.startKoin

/**
 * Called from iOS AppDelegate to initialise Koin.
 * On Android, Koin is started in MyApplication.
 */
fun initKoin() {
    startKoin {
        modules(appModules)
    }
}
