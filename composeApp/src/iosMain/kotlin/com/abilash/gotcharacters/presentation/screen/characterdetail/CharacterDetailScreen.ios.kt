package com.abilash.gotcharacters.presentation.screen.characterdetail

import androidx.compose.runtime.Composable

@Composable
actual fun BackHandler(onBack: () -> Unit) {
    // iOS: system back gesture / navigation is handled by the host; onBack is still used by the top bar button.
}
