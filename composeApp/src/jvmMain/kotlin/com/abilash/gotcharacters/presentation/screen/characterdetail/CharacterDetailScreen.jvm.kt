package com.abilash.gotcharacters.presentation.screen.characterdetail

import androidx.compose.runtime.Composable

@Composable
actual fun BackHandler(onBack: () -> Unit) {
    // JVM: no system back; used for tests / desktop.
}
