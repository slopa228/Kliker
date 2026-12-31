package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.TrendingUp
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AnimalDefinition
import com.example.data.GameCatalog
import com.example.data.GameMath
import com.example.data.GameState
import com.example.data.NumberFormatter
import com.example.data.UpgradeDefinition
import com.example.data.UpgradeType
import com.example.ui.components.CoinIcon
import com.example.ui.rememberAnimalImage
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldBright
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceStroke
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletAccent

@Composable
fun UpgradesScreen(
    state: GameState,
    onBuyUpgrade: (UpgradeDefinition) -> Unit,
    onLevelUpAnimal: (AnimalDefinition) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeAnimal = GameCatalog.animalById(state.selectedAnimalId)
    val animalLevel = state.levelOf(activeAnimal.id)
    val animalMax = animalLevel >= activeAnimal.maxLevel
    val animalCost = GameMath.animalLevelUpCost(activeAnimal, animalLevel)
    val canLevelAnimal = !animalMax && state.coins >= animalCost

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("upgrades_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Прокачка и улучшения",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
                Text(
                    text = "Множитель заработка: ×${NumberFormatter.format(GameMath.globalMultiplier(state))}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CoinGoldBright
                )
            }
        }

        // Featured Current Animal Level-Up Card
        item {
            ActiveAnimalLevelCard(
                animal = activeAnimal,
                level = animalLevel,
                isMax = animalMax,
                cost = animalCost,
                canAfford = canLevelAnimal,
                onLevelUp = { onLevelUpAnimal(activeAnimal) }
            )
        }

        item {
            Text(
                text = "Глобальные улучшения",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(GameCatalog.upgrades, key = { it.id }) { upgrade ->
            val currentLevel = state.upgradeLevel(upgrade.id)
            val isMax = currentLevel >= upgrade.maxLevel
            val cost = GameMath.upgradeCost(upgrade, currentLevel)
            val canAfford = !isMax && state.coins >= cost

            UpgradeCard(
                upgrade = upgrade,
                currentLevel = currentLevel,
                isMax = isMax,
                cost = cost,
                canAfford = canAfford,
                onBuy = { onBuyUpgrade(upgrade) }
            )
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun ActiveAnimalLevelCard(
    animal: AnimalDefinition,
    level: Int,
    isMax: Boolean,
    cost: Long,
    canAfford: Boolean,
    onLevelUp: () -> Unit
) {
    val thumb = rememberAnimalImage(animal.assetPath)
    val progress = (level.toFloat() / animal.maxLevel.toFloat()).coerceIn(0f, 1f)

    Surface(
        color = SurfaceCard,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, animal.auraColor.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(ObsidianBg)
                    .border(1.dp, animal.auraColor.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (thumb != null) {
                    Image(
                        bitmap = thumb,
                        contentDescription = animal.nameRu,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(56.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Уровень: ${animal.nameRu}",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 16.sp),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "+28% клик и +22% пассив за уровень",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = animal.auraColor,
                    trackColor = ObsidianBg
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "Уровень $level / ${animal.maxLevel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = animal.auraColor
                )
            }

            Spacer(Modifier.width(10.dp))

            Button(
                onClick = onLevelUp,
                enabled = canAfford,
                colors = ButtonDefaults.buttonColors(
                    containerColor = animal.auraColor,
                    contentColor = ObsidianBg,
                    disabledContainerColor = SurfaceStroke.copy(alpha = 0.55f),
                    disabledContentColor = TextSecondary
                ),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("upgrade_active_animal_btn")
            ) {
                Text(
                    text = if (isMax) "МАКС" else NumberFormatter.formatLong(cost),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun UpgradeCard(
    upgrade: UpgradeDefinition,
    currentLevel: Int,
    isMax: Boolean,
    cost: Long,
    canAfford: Boolean,
    onBuy: () -> Unit
) {
    val (icon: ImageVector, accent: Color) = when (upgrade.type) {
        UpgradeType.TAP_POWER -> Icons.Rounded.Bolt to CoinGold
        UpgradeType.AUTO_INCOME -> Icons.Rounded.AutoAwesome to EmeraldAccent
        UpgradeType.ANIMAL_STRENGTH -> Icons.Rounded.Pets to CyanAccent
        UpgradeType.GLOBAL_MULTIPLIER -> Icons.Rounded.TrendingUp to VioletAccent
    }
    val progress = (currentLevel.toFloat() / upgrade.maxLevel.toFloat()).coerceIn(0f, 1f)

    Surface(
        color = SurfaceCard,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (canAfford) 1.5.dp else 1.dp,
                color = if (canAfford) accent.copy(alpha = 0.75f) else SurfaceStroke,
                shape = RoundedCornerShape(20.dp)
            )
            .testTag("upgrade_card_${upgrade.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.16f))
                    .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = upgrade.titleRu,
                    tint = accent,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = upgrade.titleRu,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Ур.$currentLevel",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = accent
                    )
                }
                Text(
                    text = upgrade.descriptionRu,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    maxLines = 2
                )
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = accent,
                    trackColor = ObsidianBg
                )
            }

            Spacer(Modifier.width(10.dp))

            Button(
                onClick = onBuy,
                enabled = canAfford,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = ObsidianBg,
                    disabledContainerColor = SurfaceStroke.copy(alpha = 0.55f),
                    disabledContentColor = TextSecondary
                ),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("buy_upgrade_btn_${upgrade.id}")
            ) {
                if (isMax) {
                    Text("МАКС", style = MaterialTheme.typography.labelLarge)
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CoinIcon(size = 15.dp)
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = NumberFormatter.formatLong(cost),
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
