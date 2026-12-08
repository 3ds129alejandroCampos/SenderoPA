package com.cta.pdrc.sendero.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cta.pdrc.sendero.data.model.Feeling
import com.cta.pdrc.sendero.data.model.RegisterResponse
import com.cta.pdrc.sendero.ui.theme.SenderoBorder
import com.cta.pdrc.sendero.ui.theme.SenderoCardWhite
import com.cta.pdrc.sendero.ui.theme.SenderoEmptyTile
import com.cta.pdrc.sendero.ui.theme.SenderoTextPrimary
import com.cta.pdrc.sendero.ui.theme.SenderoTextSecondary
import com.cta.pdrc.sendero.util.DateUtils

@Composable
fun CalendarHeatmapCard(
    registersByDate: Map<String, RegisterResponse>,
    selectedDate: String,
    onSelectDate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val grid = remember { DateUtils.buildHeatmapGrid(numWeeks = 12) }
    val monthByWeek = remember(grid) {
        grid.monthLabels.associate { it.weekIndex to it.label }
    }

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
            Text(
                text = "Toca cualquier cuadro para escuchar ese día",
                style = MaterialTheme.typography.bodyMedium,
                color = SenderoTextSecondary
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Month headers aligned with week columns
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                for (weekIdx in grid.weeks.indices) {
                    Box(modifier = Modifier.weight(1f)) {
                        val monthLabel = monthByWeek[weekIdx]
                        if (monthLabel != null) {
                            Text(
                                text = monthLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = SenderoTextPrimary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 7 rows x 12 columns heatmap grid
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                for (dayOfWeek in 0 until 7) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        for (weekIdx in grid.weeks.indices) {
                            val day = grid.weeks[weekIdx][dayOfWeek]
                            val register = registersByDate[day.isoDate]
                            val isSelected = day.isoDate == selectedDate

                            val tileColor = when {
                                day.isFuture -> SenderoEmptyTile.copy(alpha = 0.45f)
                                register != null -> Feeling.fromApiValue(register.feeling).color
                                else -> SenderoEmptyTile
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(tileColor)
                                    .then(
                                        if (isSelected) {
                                            Modifier.border(
                                                width = 2.dp,
                                                color = SenderoTextPrimary,
                                                shape = RoundedCornerShape(4.dp)
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable(enabled = !day.isFuture) {
                                        onSelectDate(day.isoDate)
                                    }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Legend row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(SenderoEmptyTile)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Sin nota",
                        style = MaterialTheme.typography.labelSmall,
                        color = SenderoTextSecondary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Feeling.entries.forEach { feeling ->
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(feeling.color)
                        )
                    }
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "Colores del día",
                        style = MaterialTheme.typography.labelSmall,
                        color = SenderoTextSecondary
                    )
                }
            }
        }
    }
}
