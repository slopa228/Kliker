package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AnimalDefinition
import com.example.data.GameCatalog
import com.example.data.GameMath
import com.example.data.GameState
import com.example.data.NumberFormatter
import com.example.ui.components.CoinIcon
import com.example.ui.rememberAnimalImage
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldBright
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceStroke
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletAccent
import com.example.viewmodel.FloatingCoinText
import com.example.viewmodel.GoldenBonusOrb
import com.example.viewmodel.GoldenBonusType
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun MainPlayScreen(
    state: GameState,
    floatingCoins: List<FloatingCoinText>,
    comboMeter: Float,
    boostRemainingSeconds: Int,
    activeGoldenBonus: GoldenBonusOrb?,
    onTapAnimal: (Float, Float) -> Unit,
    onCollectGoldenBonus: () -> Unit,
    onUnlockNextAnimal: () -> Unit,
    onLevelUpCurrent: (AnimalDefinition) -> Unit,
    onOpenShop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animal = GameCatalog.animalById(state.selectedAnimalId)
    val level = state.levelOf(animal.id)
    val isMaxLevel = level >= animal.maxLevel
    val levelUpCost = GameMath.animalLevelUpCost(animal, level)
    val canLevelUp = !isMaxLevel && state.coins >= levelUpCost
    val nextAnimal = GameMath.nextLockedAnimal(state)
    val animationsOn = state.settings.animationsEnabled
    val comboMult = GameMath.comboMultiplier(comboMeter)

    val tapScale = remember { Animatable(1f) }
    val ringProgress = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    val infinite = rememberInfiniteTransition(label = "animal_idle")
    val idleFloat by infinite.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y"
    )
    val auraPulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura_scale"
    )

    var frameNowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(floatingCoins.isNotEmpty(), activeGoldenBonus != null, animationsOn) {
        if (floatingCoins.isNotEmpty() || activeGoldenBonus != null) {
            while (floatingCoins.isNotEmpty() || activeGoldenBonus != null) {
                frameNowMs = System.currentTimeMillis()
                delay(16L)
            }
        }
    }

    val animalBitmap = rememberAnimalImage(animal.assetPath)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Animal Identity Card: Name, Rank, Level, Prestige Stars
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(SurfaceCard.copy(alpha = 0.82f))
                .border(1.dp, animal.auraColor.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(animal.auraColor)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = animal.nameRu,
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("current_animal_name")
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (animal.isSecret) "СЕКРЕТ" else "${animal.id}/10",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (animal.isSecret) FontWeight.ExtraBold else FontWeight.SemiBold
                        ),
                        color = animal.auraColor
                    )
                }
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isMaxLevel) "Уровень $level (МАКС.)" else "Уровень $level из ${animal.maxLevel}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.testTag("current_animal_level")
                    )
                    if (state.prestigeStars > 0L) {
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = CoinGoldBright,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = "${state.prestigeStars}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CoinGoldBright
                        )
                    }
                }
            }

            Button(
                onClick = { onLevelUpCurrent(animal) },
                enabled = canLevelUp,
                colors = ButtonDefaults.buttonColors(
                    containerColor = animal.auraColor,
                    contentColor = ObsidianBg,
                    disabledContainerColor = SurfaceStroke.copy(alpha = 0.55f),
                    disabledContentColor = TextSecondary
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("quick_level_up_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.ArrowUpward,
                    contentDescription = "Повысить уровень",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (isMaxLevel) "МАКС" else NumberFormatter.formatLong(levelUpCost),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                    maxLines = 1
                )
            }
        }

        // Combo Energy Bar + Active 2x Boost Badge
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Combo meter pill
            val comboColor = when (comboMult) {
                5 -> Color(0xFFFF4D2E)
                4 -> Color(0xFFFF9800)
                3 -> CoinGold
                2 -> EmeraldAccent
                else -> SurfaceStroke
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceCard.copy(alpha = 0.78f))
                    .border(
                        1.dp,
                        if (comboMult > 1) comboColor.copy(alpha = 0.7f) else SurfaceStroke,
                        RoundedCornerShape(14.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("combo_meter_bar"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = null,
                    tint = if (comboMult > 1) comboColor else TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                LinearProgressIndicator(
                    progress = { comboMeter.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .weight(1f)
                        .height(7.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = if (comboMult > 1) comboColor else CoinGold.copy(alpha = 0.6f),
                    trackColor = ObsidianBg
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "×$comboMult",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (comboMult > 1) comboColor else TextSecondary
                )
            }

            // Active x2 Boost countdown badge
            AnimatedVisibility(visible = boostRemainingSeconds > 0) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(CoinGold.copy(alpha = 0.22f))
                        .border(1.dp, CoinGoldBright, RoundedCornerShape(14.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("active_boost_badge"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = CoinGoldBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = "×2 • ${boostRemainingSeconds}с",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                        color = CoinGoldBright
                    )
                }
            }
        }

        // Giant Central Interactive Animal Arena
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .testTag("animal_tap_area")
                .pointerInput(animal.id, animationsOn) {
                    detectTapGestures { offset ->
                        val fx = (offset.x / size.width.toFloat()).coerceIn(0.15f, 0.85f)
                        val fy = (offset.y / size.height.toFloat()).coerceIn(0.18f, 0.72f)
                        onTapAnimal(fx, fy)
                        if (animationsOn) {
                            scope.launch {
                                tapScale.snapTo(0.86f)
                                tapScale.animateTo(
                                    targetValue = 1f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    )
                                )
                            }
                            scope.launch {
                                ringProgress.snapTo(0f)
                                ringProgress.animateTo(
                                    targetValue = 1f,
                                    animationSpec = tween(durationMillis = 360)
                                )
                            }
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            val stageSide = minOf(maxWidth, maxHeight)
            val arenaW = maxWidth
            val arenaH = maxHeight
            val effectiveFloatY = if (animationsOn) idleFloat else 0f
            val effectiveAuraScale = if (animationsOn) auraPulse else 1f
            val ringT = ringProgress.value

            // Glowing arena pedestal + tap ripple ring
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val baseRadius = (size.minDimension * 0.44f) * effectiveAuraScale
                val ringColor = if (comboMult >= 4) Color(0xFFFF9800) else animal.auraColor

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ringColor.copy(alpha = if (comboMult >= 3) 0.34f else 0.25f),
                            ringColor.copy(alpha = 0.09f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = baseRadius * 1.15f
                    ),
                    radius = baseRadius * 1.15f,
                    center = center
                )

                drawCircle(
                    color = ringColor.copy(alpha = if (comboMult >= 3) 0.42f else 0.22f),
                    radius = size.minDimension * 0.40f,
                    center = center,
                    style = Stroke(width = if (comboMult >= 3) 3.dp.toPx() else 2.dp.toPx())
                )

                if (animationsOn && ringT < 1f) {
                    val expandRadius = size.minDimension * (0.28f + ringT * 0.22f)
                    drawCircle(
                        color = CoinGoldBright.copy(alpha = (1f - ringT) * 0.65f),
                        radius = expandRadius,
                        center = center,
                        style = Stroke(width = (4.dp * (1f - ringT) + 1.dp).toPx())
                    )
                }
            }

            // Original animal PNG (or framed secret image)
            if (animalBitmap != null) {
                if (animal.isSecret) {
                    Box(
                        modifier = Modifier
                            .size(stageSide * 0.78f)
                            .offset { IntOffset(0, effectiveFloatY.roundToInt()) }
                            .scale(if (animationsOn) tapScale.value else 1f)
                            .clip(RoundedCornerShape(32.dp))
                            .border(3.dp, animal.auraColor.copy(alpha = 0.85f), RoundedCornerShape(32.dp))
                            .testTag("current_animal_image")
                    ) {
                        Image(
                            bitmap = animalBitmap,
                            contentDescription = animal.nameRu,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                } else {
                    Image(
                        bitmap = animalBitmap,
                        contentDescription = animal.nameRu,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(stageSide * 0.84f)
                            .offset { IntOffset(0, effectiveFloatY.roundToInt()) }
                            .scale(if (animationsOn) tapScale.value else 1f)
                            .testTag("current_animal_image")
                    )
                }
            }

            // Drifting Golden Bonus Orb
            if (activeGoldenBonus != null) {
                val p = ((frameNowMs - activeGoldenBonus.spawnTimeMs).toFloat() / activeGoldenBonus.durationMs.toFloat())
                    .coerceIn(0f, 1f)
                val xFrac = if (activeGoldenBonus.fromLeft) -0.42f + p * 0.84f else 0.42f - p * 0.84f
                val bob = sin(p * 12.0).toFloat() * 18f
                val xPx = (xFrac * arenaW.value * 2.2f).roundToInt()
                val yPx = (((activeGoldenBonus.startYFraction - 0.5f) * arenaH.value * 1.4f) + bob).roundToInt()
                val orbColor = if (activeGoldenBonus.type == GoldenBonusType.DOUBLE_BOOST) VioletAccent else CoinGold

                Box(
                    modifier = Modifier
                        .offset { IntOffset(xPx, yPx) }
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(CoinGoldBright, orbColor)
                            )
                        )
                        .border(2.dp, Color.White.copy(alpha = 0.9f), CircleShape)
                        .clickable { onCollectGoldenBonus() }
                        .testTag("golden_bonus_orb"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (activeGoldenBonus.type == GoldenBonusType.DOUBLE_BOOST) {
                            Text(
                                text = "×2",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                ),
                                color = ObsidianBg
                            )
                        } else {
                            CoinIcon(size = 24.dp)
                        }
                        Text(
                            text = if (activeGoldenBonus.type == GoldenBonusType.DOUBLE_BOOST) "30с" else "БОНУС",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ObsidianBg,
                            lineHeight = 10.sp
                        )
                    }
                }
            }

            // Floating earned coin popups (including golden CRIT!)
            if (animationsOn) {
                floatingCoins.forEach { popup ->
                    val elapsed = (frameNowMs - popup.createdAtMs).coerceIn(0L, 860L)
                    val p = elapsed / 860f
                    val alpha = (1f - p * p).coerceIn(0f, 1f)
                    val risePx = (if (popup.isCrit) -145f else -110f) * p
                    val xPx = ((popup.offsetXFraction - 0.5f) * stageSide.value * 1.4f).roundToInt()
                    val yPx = ((popup.offsetYFraction - 0.5f) * stageSide.value * 1.1f).roundToInt() + risePx.roundToInt()

                    Row(
                        modifier = Modifier
                            .offset { IntOffset(xPx, yPx) }
                            .alpha(alpha)
                            .scale(if (popup.isCrit) 1.25f + (1f - p) * 0.35f else 1f + (1f - p) * 0.22f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CoinIcon(size = if (popup.isCrit) 22.dp else 18.dp)
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = popup.text,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = if (popup.isCrit) 24.sp else 21.sp
                            ),
                            color = if (popup.isCrit) Color(0xFFFFD600) else CoinGoldBright
                        )
                    }
                }
            }

            if (state.totalTaps < 15L) {
                Surface(
                    color = ObsidianBg.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp)
                        .border(1.dp, CoinGold.copy(alpha = 0.4f), RoundedCornerShape(999.dp))
                ) {
                    Text(
                        text = "Жмите быстрее для комбо ×5 и критов!",
                        style = MaterialTheme.typography.labelMedium,
                        color = CoinGoldBright,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Next Animal Unlock CTA Panel
        if (nextAnimal != null) {
            NextAnimalUnlockCard(
                nextAnimal = nextAnimal,
                currentCoins = state.coins,
                onUnlock = onUnlockNextAnimal,
                onOpenShop = onOpenShop
            )
        } else {
            Surface(
                onClick = onOpenShop,
                color = SurfaceCard,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .border(1.dp, CoinGold.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                    .testTag("all_unlocked_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = null,
                        tint = CoinGold,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Все 10 животных открыты! Доступно перерождение!",
                        style = MaterialTheme.typography.labelLarge,
                        color = CoinGoldBright,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun NextAnimalUnlockCard(
    nextAnimal: AnimalDefinition,
    currentCoins: Double,
    onUnlock: () -> Unit,
    onOpenShop: () -> Unit
) {
    val canAfford = currentCoins >= nextAnimal.unlockCost
    val progress = (currentCoins / nextAnimal.unlockCost.toDouble()).toFloat().coerceIn(0f, 1f)
    val thumb = rememberAnimalImage(nextAnimal.assetPath)
    val dimFilter = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.25f) })
    }

    Surface(
        onClick = { if (canAfford) onUnlock() else onOpenShop() },
        color = SurfaceCard,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .border(
                width = if (canAfford) 1.5.dp else 1.dp,
                color = if (canAfford) EmeraldAccent else SurfaceStroke,
                shape = RoundedCornerShape(20.dp)
            )
            .testTag("next_animal_unlock_button")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianBg.copy(alpha = 0.75f))
                    .border(1.dp, nextAnimal.auraColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (thumb != null) {
                    Image(
                        bitmap = thumb,
                        contentDescription = nextAnimal.nameRu,
                        contentScale = ContentScale.Fit,
                        colorFilter = if (canAfford) null else dimFilter,
                        alpha = if (canAfford) 1f else 0.75f,
                        modifier = Modifier
                            .size(46.dp)
                            .padding(2.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (canAfford) "Можно открыть: ${nextAnimal.nameRu}!" else "Следующий: ${nextAnimal.nameRu}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (canAfford) EmeraldAccent else TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = if (canAfford) EmeraldAccent else CoinGold,
                    trackColor = ObsidianBg
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "${NumberFormatter.format(currentCoins)} / ${NumberFormatter.formatLong(nextAnimal.unlockCost)} монет",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1
                )
            }

            Spacer(Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (canAfford) EmeraldAccent else SurfaceStroke.copy(alpha = 0.55f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.LockOpen,
                    contentDescription = "Открыть следующее животное",
                    tint = if (canAfford) ObsidianBg else TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
