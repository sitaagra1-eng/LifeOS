
package com.lifeos.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun InsightsScreen() {
    val weeklyData = listOf(0.45f, 0.75f, 0.60f, 0.90f, 0.55f, 0.82f, 0.70f)
    val days = listOf("M", "T", "W", "T", "F", "S", "S")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                "YOUR PERFORMANCE",
                color = PurplePrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Insights",
                color = TextPrimary,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "See how far you've come.",
                color = TextSecondary,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(22.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                InsightStat(
                    "PRODUCTIVITY",
                    "82%",
                    Icons.Default.TrendingUp,
                    Modifier.weight(1f)
                )
                InsightStat(
                    "TASKS DONE",
                    "24",
                    Icons.Default.TaskAlt,
                    Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                InsightStat(
                    "ACTIVE DAYS",
                    "6",
                    Icons.Default.CalendarMonth,
                    Modifier.weight(1f)
                )
                InsightStat(
                    "GOALS",
                    "4",
                    Icons.Default.Flag,
                    Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(22.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(NavyCard)
                    .padding(18.dp)
            ) {
                Text(
                    "Weekly activity",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    "Your productivity this week",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(24.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(135.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    weeklyData.forEachIndexed { index, value ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(24.dp)
                                    .fillMaxHeight(value)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (index == 3) PurplePrimary
                                        else PurpleSecondary.copy(alpha = 0.55f)
                                    )
                            )
                            Spacer(Modifier.height(9.dp))
                            Text(
                                days[index],
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(NavyCard)
                    .padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = PurplePrimary
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Your weekly highlight",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "You're building consistency. Keep setting realistic priorities " +
                        "and making steady progress every day.",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                "Statistics shown here are sample data until connected to your saved activity.",
                color = TextSecondary,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun InsightStat(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(NavyCard)
            .padding(15.dp)
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = PurplePrimary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text(
            value,
            color = TextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            label,
            color = TextSecondary,
            fontSize = 9.sp
        )
    }
}
