package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NumberFormatter
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldBright
import com.example.ui.theme.CoinGoldDeep
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfacePanel
import com.example.ui.theme.SurfaceStroke
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletAccent
import com.example.viewmodel.BannerNotice
import com.example.viewmodel.GameTab

@Composable
fun CoinIcon(
    size: Dp = 24.dp,
    modifier: Modifier = Modifier
) {
    Spacer(
        modifier = modifier
            .size(size)
            .drawWithCache {
                val radius = this.size.minDimension / 2f
                val center = Offset(this.size.width / 2f, this.size.height / 2f)
                val fillBrush = Brush.radialGradient(
                    colors = listOf(CoinGoldBright, CoinGold, CoinGoldDeep),
                    center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f),
                    radius = radius * 1.4f
                )
                val innerStroke = Stroke(width = radius * 0.14f)
                val outerStroke = Stroke(width = radius * 0.08f)
                val innerColor = CoinGoldBright.copy(alpha = 0.65f)
                val outerColor = Color(0xFF92400E).copy(alpha = 0.4f)
                val shineColor = Color.White.copy(alpha = 0.75f)
                val shineCenter = Offset(center.x - radius * 0.34f, center.y - radius * 0.34f)
                onDrawBehind {
                    drawCircle(brush = fillBrush, radius = radius, center = center)
                    drawCircle(color = innerColor, radius = radius * 0.72f, center = center, style = innerStroke)
                    drawCircle(color = outerColor, radius = radius * 0.94f, center = center, style = outerStroke)
                    drawCircle(color = shineColor, radius = radius * 0.16f, center = shineCenter)
                }
            }
    )
}

@Composable
fun TopHudBar(
    coins: Double,
    coinsPerTap: Double,
    coinsPerSec: Double,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val hudBrush = remember {
            Brush.horizontalGradient(
                listOf(SurfaceCard, Color(0xFF1F2438), SurfaceCard)
            )
        }
        // Primary coin balance pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(hudBrush)
                .border(1.dp, CoinGold.copy(alpha = 0.32f), RoundedCornerShape(22.dp))
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CoinIcon(size = 30.dp)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = "МОНЕТЫ",
                        style = MaterialTheme.typography.labelSmall,
                        color = CoinGoldBright.copy(alpha = 0.85f),
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = NumberFormatter.format(coins),
                        style = MaterialTheme.typography.displayMedium.copy(fontSize = 26.sp),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("coins_balance_text")
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatChip(
                    icon = Icons.Rounded.Bolt,
                    iconTint = CoinGoldBright,
                    label = "+${NumberFormatter.format(coinsPerTap)}",
                    sublabel = "клик",
                    tag = "tap_income_chip"
                )
                StatChip(
                    icon = Icons.Rounded.AutoAwesome,
                    iconTint = EmeraldAccent,
                    label = "+${NumberFormatter.format(coinsPerSec)}",
                    sublabel = "сек",
                    tag = "sec_income_chip"
                )
            }
        }
    }
}

@Composable
private fun StatChip(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    sublabel: String,
    tag: String
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianBg.copy(alpha = 0.65f))
            .border(1.dp, SurfaceStroke, RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(13.dp)
            )
            Spacer(Modifier.width(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                color = TextPrimary,
                maxLines = 1
            )
        }
        Text(
            text = sublabel,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = TextSecondary
        )
    }
}

@Composable
fun FloatingBannerNotice(
    banner: BannerNotice,
    modifier: Modifier = Modifier
) {
    val accent = if (banner.isAchievement) CoinGold else EmeraldAccent
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(SurfaceCard.copy(alpha = 0.96f))
            .border(1.5.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (banner.isAchievement) Icons.Rounded.EmojiEvents else Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = banner.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = banner.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun GameBottomBar(
    currentTab: GameTab,
    claimableAchievements: Int,
    canUnlockNextAnimal: Boolean,
    onSelectTab: (GameTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SurfacePanel,
        tonalElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(width = 1.dp, color = SurfaceStroke.copy(alpha = 0.65f))
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GameTab.entries.forEach { tab ->
                val selected = tab == currentTab
                val icon = when (tab) {
                    GameTab.PLAY -> Icons.Rounded.Pets
                    GameTab.SHOP -> Icons.Rounded.Storefront
                    GameTab.UPGRADES -> Icons.Rounded.Bolt
                    GameTab.ACHIEVEMENTS -> Icons.Rounded.EmojiEvents
                    GameTab.SETTINGS -> Icons.Rounded.Settings
                }
                val badgeCount = when (tab) {
                    GameTab.ACHIEVEMENTS -> claimableAchievements
                    GameTab.SHOP -> if (canUnlockNextAnimal) 1 else 0
                    else -> 0
                }
                val activeColor = when (tab) {
                    GameTab.PLAY -> CoinGold
                    GameTab.SHOP -> EmeraldAccent
                    GameTab.UPGRADES -> VioletAccent
                    GameTab.ACHIEVEMENTS -> CoinGoldBright
                    GameTab.SETTINGS -> TextPrimary
                }

                Surface(
                    onClick = { onSelectTab(tab) },
                    color = if (selected) activeColor.copy(alpha = 0.16f) else Color.Transparent,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp)
                        .padding(horizontal = 2.dp)
                        .testTag("nav_${tab.name.lowercase()}")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box {
                            Icon(
                                imageVector = icon,
                                contentDescription = tab.labelRu,
                                tint = if (selected) activeColor else TextMuted,
                                modifier = Modifier.size(23.dp)
                            )
                            if (badgeCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(15.dp)
                                        .clip(CircleShape)
                                        .background(if (tab == GameTab.ACHIEVEMENTS) CoinGold else EmeraldAccent)
                                        .border(1.5.dp, SurfacePanel, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (badgeCount > 9) "9+" else badgeCount.toString(),
                                        color = ObsidianBg,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        lineHeight = 10.sp
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = tab.labelRu,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 10.5.sp
                            ),
                            color = if (selected) activeColor else TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SecretCodeCard(
    onRedeemCode: (String) -> Boolean,
    modifier: Modifier = Modifier
) {
    var inputText by remember { mutableStateOf("") }

    Surface(
        color = SurfaceCard,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, VioletAccent.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
            .testTag("secret_code_card")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "Секретный код",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = VioletAccent
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Введите код, чтобы открыть секретного персонажа",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                androidx.compose.material3.OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Введите код...", color = TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VioletAccent,
                        unfocusedBorderColor = SurfaceStroke,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = CoinGold,
                        focusedContainerColor = ObsidianBg.copy(alpha = 0.65f),
                        unfocusedContainerColor = ObsidianBg.copy(alpha = 0.65f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("secret_code_input")
                )
                androidx.compose.material3.Button(
                    onClick = {
                        val success = onRedeemCode(inputText)
                        if (success) inputText = ""
                    },
                    enabled = inputText.isNotBlank(),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = VioletAccent,
                        contentColor = TextPrimary,
                        disabledContainerColor = SurfaceStroke.copy(alpha = 0.55f),
                        disabledContentColor = TextSecondary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("redeem_code_button")
                ) {
                    Text(
                        text = "ОК",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

