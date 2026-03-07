package com.abilash.gotcharacters

import androidx.compose.ui.window.ComposeUIViewController
import com.abilash.gotcharacters.di.initKoin
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController {
    initKoin()
    return ComposeUIViewController { App() }
}