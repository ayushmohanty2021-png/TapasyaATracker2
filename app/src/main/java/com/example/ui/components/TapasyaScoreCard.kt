package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TapasyaScoreDetail
import com.example.ui.theme.*

@Composable
fun TapasyaScoreCard(
    detail: TapasyaScoreDetail,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, TapasyaGold.copy(alpha = 0.4f), RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            TapasyaGold.copy(alpha = 0.15f),
                            Color.Transparent
                        )
                    )
                )
                .padding(20.dp)
        ) {
            // Header: Tapasya Title & Grade Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "TODAY'S TAPASYA SCORE",
                        style = MaterialTheme.typography.labelMedium,
                        color = TapasyaGold,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${detail.score}",
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "/100",
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                }

                // Grade Badge (A+, A, B...)
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(TapasyaGold.copy(alpha = 0.2f))
                        .border(2.dp, TapasyaGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = detail.grade,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = TapasyaGold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Three Pillars: Discipline, Consistency, Focus
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.6f))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                PillarStarRating(title = "Discipline", stars = detail.disciplineStars)
                PillarStarRating(title = "Consistency", stars = detail.consistencyStars)
                PillarStarRating(title = "Focus", stars = detail.focusStars)
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Rank comparison badge (against own last 30 days)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🏆 ", fontSize = 16.sp)
                Text(
                    text = detail.rankText,
                    style = MaterialTheme.typography.labelMedium,
                    color = TapasyaAmber,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun PillarStarRating(title: String, stars: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row {
            for (i in 1..5) {
                Text(
                    text = if (i <= stars) "★" else "☆",
                    color = if (i <= stars) TapasyaGold else MaterialTheme.colorScheme.outline,
                    fontSize = 14.sp
                )
            }
        }
    }
}
