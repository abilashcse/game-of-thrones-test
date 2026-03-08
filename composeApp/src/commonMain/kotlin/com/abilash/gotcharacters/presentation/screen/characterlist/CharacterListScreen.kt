package com.abilash.gotcharacters.presentation.screen.characterlist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.abilash.gotcharacters.presentation.theme.GotBlack
import com.abilash.gotcharacters.presentation.theme.GotBloodRed
import com.abilash.gotcharacters.presentation.theme.GotCharcoal
import com.abilash.gotcharacters.presentation.theme.GotDimGold
import com.abilash.gotcharacters.presentation.theme.GotGold
import com.abilash.gotcharacters.presentation.theme.GotParchment
import com.abilash.gotcharacters.presentation.theme.GotSilver
import com.abilash.gotcharacters.presentation.theme.GotSteel
import com.abilash.gotcharacters.presentation.viewmodel.CharacterListViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CharacterListScreen(
    onCharacterClick: (Int) -> Unit,
    viewModel: CharacterListViewModel = koinViewModel(),
) {
    val state = viewModel.state.collectAsState().value
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.error) {
        state.error?.let { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = GotBlack,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(GotCharcoal, GotBlack, GotBlack),
                    )
                )
                .padding(paddingValues),
        ) {
            GotHeader()

            val keyboardController = LocalSoftwareKeyboardController.current
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                label = { Text("Search the realm...", color = GotDimGold) },
                singleLine = true,
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                viewModel.onSearchQueryChange("")
                                keyboardController?.hide()
                            },
                        ) {
                            Text(
                                text = "×",
                                style = MaterialTheme.typography.titleLarge,
                                color = GotDimGold,
                            )
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = GotParchment,
                    unfocusedTextColor = GotSilver,
                    cursorColor = GotGold,
                    focusedBorderColor = GotGold,
                    unfocusedBorderColor = GotSteel,
                    focusedLabelColor = GotGold,
                    unfocusedLabelColor = GotDimGold,
                ),
                shape = RoundedCornerShape(4.dp),
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                thickness = 0.5.dp,
                color = GotDimGold.copy(alpha = 0.4f),
            )

            when {
                state.isLoading && state.characters.isEmpty() -> {
                    LoadingContent()
                }
                state.error != null && state.characters.isEmpty() -> {
                    ErrorContent(
                        message = state.error,
                        onRetry = { viewModel.loadCharacters() },
                    )
                }
                state.filteredCharacters.isEmpty() && state.searchQuery.isNotEmpty() -> {
                    EmptySearchContent(state.searchQuery)
                }
                else -> {
                    Text(
                        text = if (state.searchQuery.isNotEmpty()) {
                            "${state.filteredCharacters.size} of ${state.characters.size} characters"
                        } else {
                            "${state.characters.size} characters loaded"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = GotDimGold.copy(alpha = 0.9f),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    )
                    val listState = rememberLazyListState()
                    LaunchedEffect(listState, state.hasNextPage, state.isLoadingMore, state.searchQuery) {
                        if (state.searchQuery.isNotEmpty()) return@LaunchedEffect
                        snapshotFlow { listState.layoutInfo }
                            .collect { layoutInfo ->
                                val lastIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                                val total = layoutInfo.totalItemsCount
                                if (total > 0 && lastIndex >= total - 3 && state.hasNextPage && !state.isLoadingMore) {
                                    viewModel.loadMoreCharacters()
                                }
                            }
                    }
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(
                            top = 12.dp,
                            bottom = 24.dp,
                        ),
                    ) {
                        items(
                            count = state.filteredCharacters.size,
                            key = { index -> state.filteredCharacters[index].id },
                        ) { index ->
                            val character = state.filteredCharacters[index]
                            AnimatedVisibility(
                                visible = true,
                                enter = fadeIn(tween(400, delayMillis = index.coerceAtMost(15) * 50)) +
                                        slideInVertically(
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioLowBouncy,
                                                stiffness = Spring.StiffnessLow,
                                            ),
                                            initialOffsetY = { it / 2 },
                                        ),
                            ) {
                                CharacterListItem(
                                    character = character,
                                    onClick = { onCharacterClick(character.id) },
                                )
                            }
                        }
                        if (state.isLoadingMore) {
                            item(key = "loading_more") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    CircularProgressIndicator(color = GotDimGold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GotHeader() {
    val shimmerAnim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        shimmerAnim.animateTo(
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(3000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 4.dp)
            .drawBehind {
                val shimmerX = shimmerAnim.value * size.width * 2 - size.width * 0.5f
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, GotGold.copy(alpha = 0.3f), Color.Transparent),
                        startX = shimmerX - 120f,
                        endX = shimmerX + 120f,
                    ),
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 1.dp.toPx(),
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "GAME OF THRONES",
                style = MaterialTheme.typography.labelMedium,
                color = GotDimGold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "CHARACTERS",
                style = MaterialTheme.typography.headlineMedium,
                color = GotGold,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun LoadingContent() {
    val pulseAlpha = remember { Animatable(0.3f) }
    LaunchedEffect(Unit) {
        pulseAlpha.animateTo(
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1000),
                repeatMode = RepeatMode.Reverse,
            ),
        )
    }
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Summoning the realm...",
                style = MaterialTheme.typography.titleMedium,
                color = GotGold.copy(alpha = pulseAlpha.value),
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(3) { i ->
                    val dotAlpha = remember { Animatable(0.2f) }
                    LaunchedEffect(Unit) {
                        kotlinx.coroutines.delay(i * 300L)
                        dotAlpha.animateTo(
                            targetValue = 1f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(600),
                                repeatMode = RepeatMode.Reverse,
                            ),
                        )
                    }
                    Text(
                        text = "\u2694",
                        style = MaterialTheme.typography.titleLarge,
                        color = GotGold.copy(alpha = dotAlpha.value),
                    )
                }
            }
        }
    }
}

@Composable
private fun ErrorContent(message: String, onRetry: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "\u2620",
                style = MaterialTheme.typography.displayLarge,
                color = GotBloodRed,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = GotParchment,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp),
            )
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GotDimGold,
                    contentColor = GotBlack,
                ),
                shape = RoundedCornerShape(4.dp),
            ) {
                Text("SEND ANOTHER RAVEN", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun EmptySearchContent(query: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "\uD83D\uDD0D",
                style = MaterialTheme.typography.displayLarge,
            )
            Text(
                text = "No characters match \"$query\"",
                style = MaterialTheme.typography.bodyLarge,
                color = GotSilver,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp),
            )
        }
    }
}
