package com.abilash.gotcharacters.presentation.viewmodel

import androidx.lifecycle.ViewModel

/**
 * Minimal ViewModel to prove DI: Koin creates this and the UI shows [message].
 * Framework-agnostic; no platform types.
 */
class KoinCheckViewModel : ViewModel() {

    val message: String = "Koin works"
}
