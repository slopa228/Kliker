package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AchievementDefinition
import com.example.data.GameCatalog
import com.example.data.GameMath
import com.example.data.GameState
import com.example.data.NumberFormatter
import com.example.ui.components.CoinIcon
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldBright
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceStroke
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AchievementsScreen(
    state: GameState,
    onClaim: (AchievementDefinition) -> Unit,
    modifier: Modifier = Modifier
) {
    val claimedCount = state.claimedAchievementIds.size
    val totalCount = GameCatalog.achievements.size

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("achievements_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(bottom = 4.dp)) {
                Text(
                    text = "Достижения",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
                Text(
                    text = "Выполнено: $claimedCount из $totalCount • Забирайте бонусные монеты!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        items(GameCatalog.achievements, key = { it.id }) { def ->
            val current = GameMath.achievementProgress(def, state).coerceAtMost(def.targetValue)
            val isClaimed = def.id in state.claimedAchievementIds
            val isReady = GameMath.isAchievementReady(def, state)
            val progress = (current.toFloat() / def.targetValue.toFloat()).coerceIn(0f, 1f)

            AchievementCard(
                def = def,
                currentProgress = current,
                progressFraction = progress,
                isReady = isReady,
                isClaimed = isClaimed,
                onClaim = { onClaim(def) }
            )
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun AchievementCard(
    def: AchievementDefinition,
    currentProgress: Long,
    progressFraction: Float,
    isReady: Boolean,
    isClaimed: Boolean,
    onClaim: () -> Unit
) {
    val accent = when {
        isClaimed -> EmeraldAccent
        isReady -> CoinGold
        else -> SurfaceStroke
    }

    Surface(
        color = SurfaceCard,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isReady) 1.5.dp else 1.dp,
                color = if (isReady) CoinGold else accent.copy(alpha = if (isClaimed) 0.45f else 0.7f),
                shape = RoundedCornerShape(20.dp)
            )
            .testTag("achievement_card_${def.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isClaimed -> EmeraldAccent.copy(alpha = 0.16f)
                            isReady -> CoinGold.copy(alpha = 0.22f)
                            else -> ObsidianBg
                        }
                    )
                    .border(
                        1.dp,
                        when {
                            isClaimed -> EmeraldAccent
                            isReady -> CoinGold
                            else -> SurfaceStroke
                        },
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isClaimed) Icons.Rounded.CheckCircle else Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = when {
                        isClaimed -> EmeraldAccent
                        isReady -> CoinGoldBright
                        else -> TextMuted
                    },
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = def.titleRu,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (isClaimed) EmeraldAccent else TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = def.descriptionRu,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    maxLines = 2
                )
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = if (isClaimed) EmeraldAccent else CoinGold,
                    trackColor = ObsidianBg
                )
                Spacer(Modifier.height(3.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${NumberFormatter.formatLong(currentProgress)} / ${NumberFormatter.formatLong(def.targetValue)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CoinIcon(size = 12.dp)
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = "+${NumberFormatter.formatLong(def.bonusCoins)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CoinGoldBright
                        )
                    }
                }
            }

            if (isReady) {
                Spacer(Modifier.width(10.dp))
                Button(
                    onClick = onClaim,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CoinGold,
                        contentColor = ObsidianBg
                    ),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("claim_achievement_btn_${def.id}")
                ) {
                    Text(
                        text = "Забрать",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp)
                    )
                }
            }
        }
    }
}
