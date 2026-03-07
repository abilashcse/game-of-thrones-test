package com.abilash.gotcharacters.presentation.screen.characterlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.abilash.gotcharacters.domain.entity.Character
import com.abilash.gotcharacters.presentation.theme.AppTheme
import com.abilash.gotcharacters.presentation.viewmodel.CharacterListViewModel
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterListScreen(
    viewModel: CharacterListViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    CharacterListScreenContent(
        state = state,
        onSearchQueryChange = viewModel::setSearchQuery,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CharacterListScreenContent(
    state: CharacterListState,
    onSearchQueryChange: (String) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Characters") })
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Search by name or culture") },
                singleLine = true,
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    state.isLoading && state.characters.isEmpty() -> {
                        CircularProgressIndicator()
                    }
                    state.error != null -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(state.error ?: "")
                        }
                    }
                    state.characters.isEmpty() -> {
                        Text(
                            if (state.searchQuery.isNotBlank()) "No results" else "No characters",
                        )
                    }
                    else -> {
                        LazyColumn(
                            contentPadding = PaddingValues(vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(
                                items = state.characters,
                                key = { it.id },
                            ) { character ->
                                CharacterListItem(character = character)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun CharacterListItem(
    character: Character,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(),
        elevation = CardDefaults.cardElevation(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
        ) {
            Text(
                text = character.name.ifBlank { "—" },
                style = MaterialTheme.typography.titleMedium,
            )
            if (character.culture.isNotBlank()) {
                Text(
                    text = character.culture,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (character.tvSeries.isNotEmpty()) {
                Text(
                    text = "Seasons: ${character.tvSeries.joinToString(", ")}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (character.died.isNotBlank()) {
                Text(
                    text = "Died: ${character.died}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Preview
@Composable
private fun CharacterListItemPreview() {
    AppTheme {
        CharacterListItem(
            character = Character(
                id = "1",
                name = "Eddard Stark",
                culture = "Northmen",
                died = "In 299 AC, at Great Sept of Baelor in King's Landing",
                tvSeries = listOf("Season I", "Season VI"),
            ),
        )
    }
}

@Preview
@Composable
private fun CharacterListScreenPreview() {
    val sampleCharacters = listOf(
        Character(
            id = "1",
            name = "Eddard Stark",
            culture = "Northmen",
            died = "In 299 AC, at Great Sept of Baelor in King's Landing",
            tvSeries = listOf("Season I", "Season VI"),
        ),
        Character(
            id = "2",
            name = "Tyrion Lannister",
            culture = "",
            tvSeries = listOf("Season I", "Season II", "Season VI"),
        ),
    )
    var searchQuery by remember { mutableStateOf("") }
    val filtered = remember(sampleCharacters, searchQuery) {
        if (searchQuery.isBlank()) sampleCharacters
        else sampleCharacters.filter { char ->
            char.name.lowercase().contains(searchQuery.lowercase()) ||
                char.culture.lowercase().contains(searchQuery.lowercase())
        }
    }
    val state = CharacterListState(
        characters = filtered,
        isLoading = false,
        error = null,
        searchQuery = searchQuery,
    )
    AppTheme {
        CharacterListScreenContent(
            state = state,
            onSearchQueryChange = { searchQuery = it },
        )
    }
}
