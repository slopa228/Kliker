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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BackgroundTheme
import com.example.data.GameCatalog
import com.example.data.GameState
import com.example.data.NumberFormatter
import com.example.ui.components.CoinIcon
import com.example.ui.components.SecretCodeCard
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceStroke
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletAccent

@Composable
fun SettingsScreen(
    state: GameState,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleVibration: () -> Unit,
    onToggleAnimations: () -> Unit,
    onResetProgress: () -> Unit,
    onRedeemCode: (String) -> Boolean,
    onSelectBackground: (BackgroundTheme) -> Unit,
    modifier: Modifier = Modifier
) {
    var showResetConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Настройки",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
                Text(
                    text = "Управление звуком, эффектами и сохранением",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        // Offline Save Status Card
        item {
            Surface(
                color = SurfaceCard,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, EmeraldAccent.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(EmeraldAccent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Save,
                            contentDescription = null,
                            tint = EmeraldAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Автосохранение включено",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = EmeraldAccent
                        )
                        Text(
                            text = "Весь прогресс хранится локально на телефоне. Интернет и аккаунт не нужны.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Toggle Switches
        item {
            SettingToggleRow(
                icon = Icons.Rounded.VolumeUp,
                iconTint = CoinGold,
                title = "Звуки",
                subtitle = "Эффекты нажатия, покупок и наград",
                checked = state.settings.soundEnabled,
                onToggle = onToggleSound,
                testTag = "toggle_sound"
            )
        }
        item {
            SettingToggleRow(
                icon = Icons.Rounded.MusicNote,
                iconTint = VioletAccent,
                title = "Музыка",
                subtitle = "Спокойная фоновая мелодия (оффлайн)",
                checked = state.settings.musicEnabled,
                onToggle = onToggleMusic,
                testTag = "toggle_music"
            )
        }
        item {
            SettingToggleRow(
                icon = Icons.Rounded.Vibration,
                iconTint = CyanAccent,
                title = "Вибрация",
                subtitle = "Тактильный отклик при кликах",
                checked = state.settings.vibrationEnabled,
                onToggle = onToggleVibration,
                testTag = "toggle_vibration"
            )
        }
        item {
            SettingToggleRow(
                icon = Icons.Rounded.Animation,
                iconTint = EmeraldAccent,
                title = "Анимации",
                subtitle = "Отключите для экономии заряда на слабых телефонах",
                checked = state.settings.animationsEnabled,
                onToggle = onToggleAnimations,
                testTag = "toggle_animations"
            )
        }

        // Secret promo code input
        item {
            SecretCodeCard(onRedeemCode = onRedeemCode)
        }

        // Biome background selector
        item {
            BackgroundsPickerCard(
                state = state,
                onSelectBackground = onSelectBackground
            )
        }

        // Quick Stats Summary Card
        item {
            Surface(
                color = SurfaceCard,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SurfaceStroke, RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Статистика игрока",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(10.dp))
                    StatLine("Всего нажатий", NumberFormatter.formatLong(state.totalTaps))
                    StatLine("Заработано монет", NumberFormatter.format(state.totalCoinsEarned))
                    StatLine(
                        "Открыто животных",
                        "${state.unlockedAnimalIds.count { it in 1..10 }} / ${GameCatalog.animals.size}"
                    )
                    StatLine("Куплено улучшений и уровней", state.totalUpgradesBought().toString())
                    StatLine(
                        "Звёзды престижа",
                        "${state.prestigeStars} (+${state.prestigeStars * 25L}%)"
                    )
                    StatLine(
                        "Выполнено достижений",
                        "${state.claimedAchievementIds.size} / ${GameCatalog.achievements.size}"
                    )
                }
            }
        }

        // Reset Progress Button
        item {
            Button(
                onClick = { showResetConfirm = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = DangerRed.copy(alpha = 0.16f),
                    contentColor = DangerRed
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .border(1.dp, DangerRed.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                    .testTag("reset_progress_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteForever,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Сбросить прогресс",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = SurfaceCard,
            title = {
                Text(
                    text = "Сбросить весь прогресс?",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = "Монеты, открытые животные, уровни, улучшения и достижения будут полностью удалены с устройства. Это действие нельзя отменить.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DangerRed,
                        contentColor = TextPrimary
                    ),
                    modifier = Modifier.testTag("confirm_reset_button")
                ) {
                    Text("Да, сбросить")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetConfirm = false },
                    modifier = Modifier.testTag("cancel_reset_button")
                ) {
                    Text("Отмена", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun SettingToggleRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onToggle,
        color = SurfaceCard,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SurfaceStroke, RoundedCornerShape(18.dp))
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconTint.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            Spacer(Modifier.width(8.dp))
            Switch(
                checked = checked,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = ObsidianBg,
                    checkedTrackColor = iconTint,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = ObsidianBg
                )
            )
        }
    }
}

@Composable
private fun StatLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary
        )
    }
}

@Composable
private fun BackgroundsPickerCard(
    state: GameState,
    onSelectBackground: (BackgroundTheme) -> Unit
) {
    Surface(
        color = SurfaceCard,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SurfaceStroke, RoundedCornerShape(20.dp))
            .testTag("backgrounds_picker_card")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = null,
                    tint = CoinGold,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Фоны арены",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
            }
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(GameCatalog.backgrounds, key = { it.id }) { theme ->
                    val unlocked = theme.id in state.unlockedBackgroundIds
                    val selected = state.selectedBackgroundId == theme.id
                    val canAfford = !unlocked && state.coins >= theme.cost

                    Surface(
                        onClick = { if (unlocked || canAfford) onSelectBackground(theme) },
                        shape = RoundedCornerShape(16.dp),
                        color = ObsidianBg,
                        modifier = Modifier
                            .width(122.dp)
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = when {
                                    selected -> theme.accentColor
                                    canAfford -> EmeraldAccent
                                    else -> SurfaceStroke
                                },
                                shape = RoundedCornerShape(16.dp)
                            )
                            .testTag("bg_option_${theme.id}")
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(theme.topColor, theme.midColor, theme.bottomColor)
                                        )
                                    )
                                    .border(1.dp, theme.accentColor.copy(alpha = 0.4f), RoundedCornerShape(11.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Выбрано",
                                        tint = theme.accentColor,
                                        modifier = Modifier.size(22.dp)
                                    )
                                } else if (!unlocked) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = "Закрыто",
                                        tint = TextPrimary.copy(alpha = 0.85f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = theme.nameRu,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (unlocked) {
                                Text(
                                    text = if (selected) "Активен" else "Выбрать",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) theme.accentColor else TextSecondary
                                )
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CoinIcon(size = 11.dp)
                                    Spacer(Modifier.width(3.dp))
                                    Text(
                                        text = NumberFormatter.formatLong(theme.cost),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (canAfford) EmeraldAccent else TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
