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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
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
import com.example.ui.components.CoinIcon
import com.example.ui.components.SecretCodeCard
import com.example.ui.rememberAnimalImage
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
fun ShopScreen(
    state: GameState,
    onUnlockOrSelect: (AnimalDefinition) -> Unit,
    onLevelUp: (AnimalDefinition) -> Unit,
    onRedeemCode: (String) -> Boolean,
    modifier: Modifier = Modifier
) {
    val standardUnlockedCount = state.unlockedAnimalIds.count { it in 1..10 }
    val unlockedSecrets = GameCatalog.secretAnimals.filter { it.id in state.unlockedAnimalIds }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("shop_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(bottom = 4.dp)) {
                Text(
                    text = "Магазин животных",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
                Text(
                    text = "Открыто: $standardUnlockedCount из ${GameCatalog.animals.size}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        item {
            SecretCodeCard(onRedeemCode = onRedeemCode)
        }

        if (unlockedSecrets.isNotEmpty()) {
            item {
                Text(
                    text = "Секретные персонажи",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = EmeraldAccent,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            items(unlockedSecrets, key = { it.id }) { secret ->
                val selected = state.selectedAnimalId == secret.id
                val level = state.levelOf(secret.id)
                val isMaxLevel = level >= secret.maxLevel
                val levelCost = GameMath.animalLevelUpCost(secret, level)
                val canAffordLevel = !isMaxLevel && state.coins >= levelCost
                AnimalShopCard(
                    animal = secret,
                    unlocked = true,
                    selected = selected,
                    level = level,
                    isMaxLevel = isMaxLevel,
                    levelCost = levelCost,
                    effTap = GameMath.animalEffectiveTap(secret, state),
                    effSec = GameMath.animalEffectiveSec(secret, state),
                    canAffordUnlock = false,
                    canAffordLevel = canAffordLevel,
                    onPrimaryAction = { onUnlockOrSelect(secret) },
                    onLevelUp = { onLevelUp(secret) }
                )
            }
            item {
                Text(
                    text = "Обычные животные",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        items(GameCatalog.animals, key = { it.id }) { animal ->
            val unlocked = animal.id in state.unlockedAnimalIds
            val selected = state.selectedAnimalId == animal.id
            val canAffordUnlock = !unlocked && state.coins >= animal.unlockCost
            val level = state.levelOf(animal.id)
            val isMaxLevel = level >= animal.maxLevel
            val levelCost = GameMath.animalLevelUpCost(animal, level)
            val canAffordLevel = unlocked && !isMaxLevel && state.coins >= levelCost
            val effTap = GameMath.animalEffectiveTap(animal, state)
            val effSec = GameMath.animalEffectiveSec(animal, state)

            AnimalShopCard(
                animal = animal,
                unlocked = unlocked,
                selected = selected,
                level = level,
                isMaxLevel = isMaxLevel,
                levelCost = levelCost,
                effTap = effTap,
                effSec = effSec,
                canAffordUnlock = canAffordUnlock,
                canAffordLevel = canAffordLevel,
                onPrimaryAction = { onUnlockOrSelect(animal) },
                onLevelUp = { onLevelUp(animal) }
            )
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun AnimalShopCard(
    animal: AnimalDefinition,
    unlocked: Boolean,
    selected: Boolean,
    level: Int,
    isMaxLevel: Boolean,
    levelCost: Long,
    effTap: Double,
    effSec: Double,
    canAffordUnlock: Boolean,
    canAffordLevel: Boolean,
    onPrimaryAction: () -> Unit,
    onLevelUp: () -> Unit
) {
    val bitmap = rememberAnimalImage(animal.assetPath)
    val dimFilter = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.2f) })
    }
    val borderColor = when {
        selected -> animal.auraColor
        canAffordUnlock -> EmeraldAccent
        unlocked -> SurfaceStroke
        else -> SurfaceStroke.copy(alpha = 0.55f)
    }

    Surface(
        onClick = { if (unlocked || canAffordUnlock) onPrimaryAction() },
        color = if (selected) SurfaceCard.copy(alpha = 1f) else SurfaceCard.copy(alpha = 0.88f),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(if (selected || canAffordUnlock) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(20.dp))
            .testTag("shop_animal_${animal.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Animal preview thumbnail from assets/animals/
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(ObsidianBg.copy(alpha = 0.82f))
                    .border(1.dp, animal.auraColor.copy(alpha = if (unlocked) 0.5f else 0.2f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = animal.nameRu,
                        contentScale = ContentScale.Fit,
                        colorFilter = if (unlocked || canAffordUnlock) null else dimFilter,
                        alpha = if (unlocked) 1f else if (canAffordUnlock) 0.9f else 0.45f,
                        modifier = Modifier
                            .size(62.dp)
                            .padding(3.dp)
                    )
                }
                if (!unlocked && !canAffordUnlock) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Закрыто",
                        tint = TextPrimary.copy(alpha = 0.85f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (animal.isSecret) animal.nameRu else "${animal.id}. ${animal.nameRu}",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 16.sp),
                        color = if (unlocked || canAffordUnlock) TextPrimary else TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (selected) {
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Выбрано",
                            tint = animal.auraColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(Modifier.height(3.dp))

                Text(
                    text = if (unlocked) {
                        "Ур. $level/${animal.maxLevel} • +${NumberFormatter.format(effTap)}/клик"
                    } else {
                        "База: +${NumberFormatter.format(animal.baseCoinsPerTap)}/клик"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    maxLines = 1
                )

                Text(
                    text = if (animal.isSecret) {
                        val soundSuffix = if (animal.customSoundKey != null) " • звук" else ""
                        "Пассив: +${NumberFormatter.format(effSec)}/сек$soundSuffix"
                    } else if (animal.baseCoinsPerSec > 0.0) {
                        if (unlocked) "Пассив: +${NumberFormatter.format(effSec)}/сек"
                        else "Пассив: +${NumberFormatter.format(animal.baseCoinsPerSec)}/сек"
                    } else {
                        "Стартовый питомец"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (animal.baseCoinsPerSec > 0.0) EmeraldAccent.copy(alpha = 0.9f) else TextMuted,
                    maxLines = 1
                )
            }

            Spacer(Modifier.width(8.dp))

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!unlocked) {
                    Button(
                        onClick = onPrimaryAction,
                        enabled = canAffordUnlock,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldAccent,
                            contentColor = ObsidianBg,
                            disabledContainerColor = SurfaceStroke.copy(alpha = 0.55f),
                            disabledContentColor = TextSecondary
                        ),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("unlock_animal_btn_${animal.id}")
                    ) {
                        Icon(
                            imageVector = if (canAffordUnlock) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = NumberFormatter.formatLong(animal.unlockCost),
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            maxLines = 1
                        )
                    }
                } else {
                    Button(
                        onClick = onPrimaryAction,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selected) animal.auraColor else SurfaceStroke,
                            contentColor = if (selected) ObsidianBg else TextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(
                            text = if (selected) "Активен" else "Выбрать",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                            maxLines = 1
                        )
                    }

                    Surface(
                        onClick = { if (canAffordLevel) onLevelUp() },
                        color = if (canAffordLevel) CoinGold.copy(alpha = 0.18f) else Color.Transparent,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .border(
                                1.dp,
                                if (canAffordLevel) CoinGold else SurfaceStroke.copy(alpha = 0.6f),
                                RoundedCornerShape(10.dp)
                            )
                            .testTag("shop_levelup_btn_${animal.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isMaxLevel) {
                                Text(
                                    text = "МАКС",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = CoinGoldBright
                                )
                            } else {
                                CoinIcon(size = 13.dp)
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Ур.+1 • ${NumberFormatter.formatLong(levelCost)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (canAffordLevel) CoinGoldBright else TextSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
