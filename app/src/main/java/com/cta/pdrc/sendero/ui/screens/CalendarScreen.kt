package com.cta.pdrc.sendero.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cta.pdrc.sendero.data.model.UserSession
import com.cta.pdrc.sendero.ui.components.CalendarHeatmapCard
import com.cta.pdrc.sendero.ui.components.DayDetailCard
import com.cta.pdrc.sendero.ui.theme.SenderoBackground
import com.cta.pdrc.sendero.ui.theme.SenderoError
import com.cta.pdrc.sendero.ui.theme.SenderoPrimary
import com.cta.pdrc.sendero.ui.theme.SenderoSageBadgeBg
import com.cta.pdrc.sendero.ui.theme.SenderoSageBadgeText
import com.cta.pdrc.sendero.ui.theme.SenderoTextSecondary
import com.cta.pdrc.sendero.viewmodel.CalendarUiState

@Composable
fun CalendarScreen(
    user: UserSession,
    uiState: CalendarUiState,
    onRefresh: () -> Unit,
    onSelectDate: (String) -> Unit,
    onTogglePlayAudio: () -> Unit,
    onStopAudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(user.id) {
        onRefresh()
    }

    DisposableEffect(Unit) {
        onDispose {
            onStopAudio()
        }
    }

    val daysLabel = if (uiState.totalDays == 1) "1 día" else "${uiState.totalDays} días"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SenderoBackground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tu calendario",
                style = MaterialTheme.typography.headlineMedium
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onRefresh,
                    enabled = !uiState.isLoading
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            color = SenderoPrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Actualizar calendario",
                            tint = SenderoTextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(SenderoSageBadgeBg)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = daysLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = SenderoSageBadgeText
                    )
                }
            }
        }

        if (!uiState.errorMessage.isNullOrBlank()) {
            Surface(
                color = SenderoError.copy(alpha = 0.10f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = uiState.errorMessage,
                    color = SenderoError,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }

        // Card 1: Mood Heatmap Grid
        CalendarHeatmapCard(
            registersByDate = uiState.registersByDate,
            selectedDate = uiState.selectedDate,
            onSelectDate = onSelectDate
        )

        // Card 2: Selected day voice note + photo
        DayDetailCard(
            selectedDate = uiState.selectedDate,
            register = uiState.selectedRegister,
            isPlaying = uiState.isPlaying,
            isBuffering = uiState.isBuffering,
            currentSeconds = uiState.currentSeconds,
            totalSeconds = uiState.totalSeconds,
            playbackProgress = uiState.playbackProgress,
            onTogglePlay = onTogglePlayAudio
        )

        Spacer(modifier = Modifier.height(6.dp))
    }
}
