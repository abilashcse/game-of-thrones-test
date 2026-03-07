package com.abilash.gotcharacters

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.abilash.gotcharacters.presentation.screen.characterlist.CharacterListScreen
import com.abilash.gotcharacters.presentation.theme.AppTheme

@Composable
@Preview
fun App() {
    AppTheme {
        CharacterListScreen()
    }
}
