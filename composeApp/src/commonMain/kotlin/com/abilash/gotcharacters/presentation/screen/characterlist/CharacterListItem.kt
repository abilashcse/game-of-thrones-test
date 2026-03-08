package com.abilash.gotcharacters.presentation.screen.characterlist

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.abilash.gotcharacters.domain.entity.Character
import com.abilash.gotcharacters.presentation.theme.GotBloodRed
import com.abilash.gotcharacters.presentation.theme.GotBrightGold
import com.abilash.gotcharacters.presentation.theme.GotDarkGrey
import com.abilash.gotcharacters.presentation.theme.GotDimGold
import com.abilash.gotcharacters.presentation.theme.GotGold
import com.abilash.gotcharacters.presentation.theme.GotParchment
import com.abilash.gotcharacters.presentation.theme.GotSilver

@Composable
fun CharacterListItem(
    character: Character,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = tween(150),
        label = "card_scale",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isPressed) GotBrightGold else GotDimGold,
        animationSpec = tween(200),
        label = "border_color",
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        shape = RoundedCornerShape(4.dp),
        colors = CardDefaults.cardColors(
            containerColor = GotDarkGrey,
        ),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp,
            pressedElevation = 8.dp,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // Name always on its own line so it is never squeezed or hidden
            Text(
                text = character.name.ifBlank { "—" },
                style = MaterialTheme.typography.titleMedium,
                color = GotGold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
            )

            if (character.tvSeries.isNotEmpty()) {
                val seasonList = character.tvSeries.joinToString(", ") { season ->
                    season.removePrefix("Season ").trim().ifBlank { season }
                }
                Text(
                    text = "Season: $seasonList",
                    style = MaterialTheme.typography.labelMedium,
                    color = GotSilver,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            character.culture?.let { culture ->
                Text(
                    text = culture,
                    style = MaterialTheme.typography.bodyMedium,
                    color = GotParchment.copy(alpha = 0.7f),
                    fontStyle = FontStyle.Italic,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            character.died?.let { died ->
                Text(
                    text = died,
                    style = MaterialTheme.typography.bodySmall,
                    color = GotBloodRed,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
