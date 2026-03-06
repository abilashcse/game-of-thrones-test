package com.abilash.gotcharacters.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTO for character API response.
 */
@Serializable
data class CharacterDto(
    val name: String = "",
    val gender: String = "",
    val culture: String = "",
    val born: String = "",
    val died: String = "",
    val titles: List<String> = emptyList(),
    val aliases: List<String> = emptyList(),
    @SerialName("tvSeries") val tvSeries: List<String> = emptyList(),
    @SerialName("playedBy") val playedBy: List<String> = emptyList(),
)
