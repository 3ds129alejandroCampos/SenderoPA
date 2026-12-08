package com.cta.pdrc.sendero.data.model

import androidx.compose.ui.graphics.Color

data class RegisterResponse(
    val id: Long,
    val feeling: String,
    val audio: String,
    val image: String?,
    val createdAt: String,
    val userId: String
)

enum class Feeling(
    val apiValue: String,
    val label: String,
    val color: Color
) {
    ALEGRE("ALEGRE", "Alegre", Color(0xFFDE9733)),
    ENOJADO("ENOJADO", "Enojado", Color(0xFFC8572B)),
    TRANQUILO("TRANQUILO", "En paz", Color(0xFF728C49)),
    SENSIBLE("SENSIBLE", "Sensible", Color(0xFFCF7274)),
    AGOTADO("AGOTADO", "Agotado", Color(0xFF946F3B));

    companion object {
        fun fromApiValue(value: String?): Feeling {
            return entries.firstOrNull {
                it.apiValue.equals(value?.trim(), ignoreCase = true)
            } ?: ALEGRE
        }
    }
}
