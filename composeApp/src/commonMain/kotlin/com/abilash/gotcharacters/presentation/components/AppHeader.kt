package com.abilash.gotcharacters.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.abilash.gotcharacters.presentation.theme.GotDimGold
import com.abilash.gotcharacters.presentation.theme.GotGold

/**
 * Constant app header shown at the top of all screens ("GAME OF THRONES / CHARACTERS").
 */
@Composable
fun GotHeader() {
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
