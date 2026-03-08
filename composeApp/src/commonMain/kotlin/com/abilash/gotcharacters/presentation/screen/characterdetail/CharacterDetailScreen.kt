package com.abilash.gotcharacters.presentation.screen.characterdetail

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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.abilash.gotcharacters.domain.entity.Character
import com.abilash.gotcharacters.presentation.theme.GotBlack
import com.abilash.gotcharacters.presentation.theme.GotBloodRed
import com.abilash.gotcharacters.presentation.theme.GotCharcoal
import com.abilash.gotcharacters.presentation.theme.GotDarkGrey
import com.abilash.gotcharacters.presentation.theme.GotDimGold
import com.abilash.gotcharacters.presentation.theme.GotGold
import com.abilash.gotcharacters.presentation.theme.GotParchment
import com.abilash.gotcharacters.presentation.theme.GotSteel
import com.abilash.gotcharacters.presentation.viewmodel.CharacterDetailViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun CharacterDetailScreen(
    characterId: Int,
    onBack: () -> Unit,
    viewModel: CharacterDetailViewModel = koinViewModel(
        key = "CharacterDetail_$characterId",
    ) { parametersOf(characterId) },
) {
    BackHandler(onBack = onBack)
    val state by viewModel.state.collectAsState()

    Scaffold(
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
            DetailTopBar(onBack = onBack)

            when {
                state.isLoading && state.character == null -> {
                    DetailLoading()
                }
                state.error != null && state.character == null -> {
                    DetailError(
                        message = state.error ?: "Unknown error",
                        onBack = onBack,
                        onRetry = { viewModel.retry() },
                    )
                }
                state.character != null -> {
                    CharacterDetailContent(character = state.character!!)
                }
            }
        }
    }
}

@Composable
private fun DetailTopBar(onBack: () -> Unit) {
    val shimmerAnim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        shimmerAnim.animateTo(
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(4000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .drawBehind {
                val shimmerX = shimmerAnim.value * size.width * 2 - size.width * 0.5f
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, GotGold.copy(alpha = 0.3f), Color.Transparent),
                        startX = shimmerX - 100f,
                        endX = shimmerX + 100f,
                    ),
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 1.dp.toPx(),
                )
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "\u2190 BACK",
            style = MaterialTheme.typography.labelLarge,
            color = GotGold,
            modifier = Modifier.clickable(onClick = onBack),
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = "CHARACTER",
            style = MaterialTheme.typography.labelMedium,
            color = GotDimGold,
        )
    }
}

@Composable
private fun CharacterDetailContent(character: Character) {
    val scrollState = rememberScrollState()
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(character) { visible = true }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        Spacer(Modifier.height(8.dp))

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(600)) + slideInVertically(
                spring(dampingRatio = Spring.DampingRatioMediumBouncy),
            ) { it / 3 },
        ) {
            HeroSection(character)
        }

        Spacer(Modifier.height(16.dp))

        val sections = buildDetailSections(character)
        sections.forEachIndexed { index, (label, value) ->
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(400, delayMillis = 200 + index * 80)) + slideInVertically(
                    spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
                ) { it / 2 },
            ) {
                DetailRow(label, value)
            }
        }

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun HeroSection(character: Character) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(6.dp),
        colors = CardDefaults.cardColors(containerColor = GotDarkGrey),
        border = BorderStroke(1.dp, GotDimGold),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = character.name.ifBlank { "—" },
                style = MaterialTheme.typography.headlineLarge,
                color = GotGold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            character.culture?.let {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyLarge,
                    color = GotParchment.copy(alpha = 0.7f),
                    fontStyle = FontStyle.Italic,
                    textAlign = TextAlign.Center,
                )
            }

            if (character.tvSeries.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(thickness = 0.5.dp, color = GotSteel)
                Spacer(Modifier.height(12.dp))
                val seasonList = character.tvSeries.joinToString(", ") { season ->
                    season.removePrefix("Season ").trim().ifBlank { season }
                }
                Text(
                    text = "Season: $seasonList",
                    style = MaterialTheme.typography.bodyLarge,
                    color = GotParchment,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (character.died != null) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "\u2620 ${character.died}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GotBloodRed,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(thickness = 0.5.dp, color = GotSteel.copy(alpha = 0.3f))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = GotDimGold,
                modifier = Modifier.widthIn(min = 90.dp),
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = GotParchment,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

private fun buildDetailSections(character: Character): List<Pair<String, String>> {
    return buildList {
        character.gender?.let { add("Gender" to it) }
        character.born?.let { add("Born" to it) }
        character.died?.let { add("Died" to it) }
        if (character.titles.isNotEmpty()) add("Titles" to character.titles.joinToString("\n"))
        if (character.aliases.isNotEmpty()) add("Aliases" to character.aliases.joinToString(", "))
        if (character.playedBy.isNotEmpty()) add("Played by" to character.playedBy.joinToString(", "))
    }
}

@Composable
private fun DetailLoading() {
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
        Text(
            text = "Unrolling the scroll...",
            style = MaterialTheme.typography.titleMedium,
            color = GotGold.copy(alpha = pulseAlpha.value),
        )
    }
}

@Composable
private fun DetailError(message: String, onBack: () -> Unit, onRetry: () -> Unit) {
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
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GotDimGold,
                        contentColor = GotBlack,
                    ),
                    shape = RoundedCornerShape(4.dp),
                ) {
                    Text("TRY AGAIN", style = MaterialTheme.typography.labelLarge)
                }
                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GotCharcoal,
                        contentColor = GotParchment,
                    ),
                    shape = RoundedCornerShape(4.dp),
                ) {
                    Text("RETREAT", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
