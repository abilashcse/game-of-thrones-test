package com.abilash.gotcharacters.presentation.screen.characterdetail

import androidx.compose.runtime.Composable

/**
 * Platform-specific back handling. Android: intercepts system back; iOS: no-op (top bar handles back).
 */
@Composable
expect fun BackHandler(onBack: () -> Unit)
