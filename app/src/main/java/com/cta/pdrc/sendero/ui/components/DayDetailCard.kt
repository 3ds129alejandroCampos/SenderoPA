package com.cta.pdrc.sendero.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.cta.pdrc.sendero.data.model.Feeling
import com.cta.pdrc.sendero.data.model.RegisterResponse
import com.cta.pdrc.sendero.ui.theme.SenderoBorder
import com.cta.pdrc.sendero.ui.theme.SenderoCardCream
import com.cta.pdrc.sendero.ui.theme.SenderoCardWhite
import com.cta.pdrc.sendero.ui.theme.SenderoPrimary
import com.cta.pdrc.sendero.ui.theme.SenderoTextPrimary
import com.cta.pdrc.sendero.ui.theme.SenderoTextSecondary
import com.cta.pdrc.sendero.ui.theme.SenderoTrackBg
import com.cta.pdrc.sendero.util.DateUtils

@Composable
fun DayDetailCard(
    selectedDate: String,
    register: RegisterResponse?,
    isPlaying: Boolean,
    isBuffering: Boolean,
    currentSeconds: Int,
    totalSeconds: Int,
    playbackProgress: Float,
    onTogglePlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = SenderoCardWhite,
        border = BorderStroke(1.dp, SenderoBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            if (register == null) {
                Text(
                    text = DateUtils.formatFullSpanishDate(selectedDate),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "No hay una nota guardada para este día. Toca un cuadro de color o graba tu día en la pestaña Hoy.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SenderoTextSecondary
                )
                return@Column
            }

            val feeling = Feeling.fromApiValue(register.feeling)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = DateUtils.formatFullSpanishDate(register.createdAt.take(10)),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(feeling.color.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(feeling.color)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = feeling.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = SenderoTextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Voice note player box
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SenderoCardCream
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(SenderoPrimary)
                            .clickable(enabled = !isBuffering, onClick = onTogglePlay),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isBuffering) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Pausar nota" else "Reproducir nota",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Nota de voz",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = SenderoTextPrimary
                            )
                            val totalLabel = if (totalSeconds > 0) {
                                DateUtils.formatDurationSeconds(totalSeconds)
                            } else {
                                "0:15"
                            }
                            Text(
                                text = "${DateUtils.formatDurationSeconds(currentSeconds)} / $totalLabel",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                color = SenderoTextSecondary
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        LinearProgressIndicator(
                            progress = { playbackProgress.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = SenderoPrimary,
                            trackColor = SenderoTrackBg,
                            drawStopIndicator = {}
                        )
                    }
                }
            }

            if (!register.image.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                AsyncImage(
                    model = register.image,
                    contentDescription = "Foto del día",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(195.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(SenderoCardCream)
                )
            }
        }
    }
}
