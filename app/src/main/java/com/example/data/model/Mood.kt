package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class Mood(
    val label: String,
    val emoji: String,
    val colorHex: String,
    val composeColor: Color
) {
    JOYFUL("Joyful", "😊", "#FFB74D", Color(0xFFFFB74D)),
    CALM("Calm", "🌿", "#81C784", Color(0xFF81C784)),
    GRATEFUL("Grateful", "✨", "#BA68C8", Color(0xFFBA68C8)),
    INSPIRED("Inspired", "🌟", "#64B5F6", Color(0xFF64B5F6)),
    ENERGETIC("Energetic", "⚡", "#FF8A65", Color(0xFFFF8A65)),
    NOSTALGIC("Nostalgic", "🌅", "#F06292", Color(0xFFF06292)),
    PEACEFUL("Peaceful", "🕊️", "#4DB6AC", Color(0xFF4DB6AC)),
    MELANCHOLY("Melancholy", "🌧️", "#90A4AE", Color(0xFF90A4AE));

    companion object {
        fun fromLabel(label: String): Mood {
            return entries.firstOrNull { it.label.equals(label, ignoreCase = true) } ?: JOYFUL
        }
    }
}
