package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.GameCatalog
import com.example.data.GameMath
import com.example.ui.components.BiomeBackground
import com.example.ui.components.FloatingBannerNotice
import com.example.ui.components.GameBottomBar
import com.example.ui.components.OfflineRewardDialog
import com.example.ui.components.TopHudBar
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.MainPlayScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.UpgradesScreen
import com.example.ui.theme.AnimalClickerTheme
import com.example.viewmodel.GameTab
import com.example.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    private val gameViewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        setContent {
            AnimalClickerTheme {
                val state by gameViewModel.state.collectAsStateWithLifecycle()
                val currentTab by gameViewModel.currentTab.collectAsStateWithLifecycle()
                val floatingCoins by gameViewModel.floatingCoins.collectAsStateWithLifecycle()
                val banner by gameViewModel.banner.collectAsStateWithLifecycle()
                val comboMeter by gameViewModel.comboMeter.collectAsStateWithLifecycle()
                val boostRemaining by gameViewModel.boostRemainingSeconds.collectAsStateWithLifecycle()
                val goldenBonus by gameViewModel.activeGoldenBonus.collectAsStateWithLifecycle()
                val offlineReward by gameViewModel.offlineReward.collectAsStateWithLifecycle()

                BackHandler(enabled = currentTab != GameTab.PLAY) {
                    gameViewModel.selectTab(GameTab.PLAY)
                }

                val boostMult = if (boostRemaining > 0) 2.0 else 1.0
                val comboMult = remember(comboMeter) { GameMath.comboMultiplier(comboMeter).toDouble() }
                val coinsPerTap = remember(state.selectedAnimalId, state.animalLevels, state.upgradeLevels, state.prestigeStars, boostMult, comboMult) {
                    GameMath.coinsPerTap(state, boostMult) * comboMult
                }
                val coinsPerSec = remember(state.unlockedAnimalIds, state.animalLevels, state.upgradeLevels, state.prestigeStars, boostMult) {
                    GameMath.coinsPerSecond(state, boostMult)
                }
                val claimableAchievements = remember(state.totalTaps, state.totalCoinsEarned, state.unlockedAnimalIds, state.animalLevels, state.upgradeLevels, state.claimedAchievementIds) {
                    GameMath.claimableAchievementsCount(state)
                }
                val dailyReadyCount = remember(state.lastDailyClaimDay) {
                    if (GameMath.isDailyRewardAvailable(state)) 1 else 0
                }
                val nextLocked = remember(state.unlockedAnimalIds) { GameMath.nextLockedAnimal(state) }
                val canUnlockNext = nextLocked != null && state.coins >= nextLocked.unlockCost
                val selectedBg = remember(state.selectedBackgroundId) { GameCatalog.backgroundById(state.selectedBackgroundId) }

                BiomeBackground(
                    theme = selectedBg,
                    animationsEnabled = state.settings.animationsEnabled,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.statusBars)
                    ) {
                        TopHudBar(
                            coins = state.coins,
                            coinsPerTap = coinsPerTap,
                            coinsPerSec = coinsPerSec
                        )

                        Box(modifier = Modifier.weight(1f)) {
                            when (currentTab) {
                                GameTab.PLAY -> MainPlayScreen(
                                    state = state,
                                    floatingCoins = floatingCoins,
                                    comboMeter = comboMeter,
                                    boostRemainingSeconds = boostRemaining,
                                    activeGoldenBonus = goldenBonus,
                                    onTapAnimal = gameViewModel::onAnimalTap,
                                    onCollectGoldenBonus = gameViewModel::collectGoldenBonus,
                                    onUnlockNextAnimal = { gameViewModel.unlockNextAnimal() },
                                    onLevelUpCurrent = gameViewModel::levelUpAnimal,
                                    onOpenShop = { gameViewModel.selectTab(GameTab.SHOP) }
                                )

                                GameTab.SHOP -> ShopScreen(
                                    state = state,
                                    onUnlockOrSelect = gameViewModel::unlockOrSelectAnimal,
                                    onLevelUp = gameViewModel::levelUpAnimal,
                                    onRedeemCode = gameViewModel::redeemCode
                                )

                                GameTab.UPGRADES -> UpgradesScreen(
                                    state = state,
                                    onBuyUpgrade = gameViewModel::buyUpgrade,
                                    onLevelUpAnimal = gameViewModel::levelUpAnimal,
                                    onPerformPrestige = { gameViewModel.performPrestige() }
                                )

                                GameTab.ACHIEVEMENTS -> AchievementsScreen(
                                    state = state,
                                    onClaim = gameViewModel::claimAchievement,
                                    onClaimDailyReward = gameViewModel::claimDailyReward
                                )

                                GameTab.SETTINGS -> SettingsScreen(
                                    state = state,
                                    onToggleSound = gameViewModel::toggleSound,
                                    onToggleMusic = gameViewModel::toggleMusic,
                                    onToggleVibration = gameViewModel::toggleVibration,
                                    onToggleAnimations = gameViewModel::toggleAnimations,
                                    onResetProgress = gameViewModel::resetProgress,
                                    onRedeemCode = gameViewModel::redeemCode,
                                    onSelectBackground = gameViewModel::unlockOrSelectBackground
                                )
                            }

                            val activeBanner = banner
                            androidx.compose.animation.AnimatedVisibility(
                                visible = activeBanner != null,
                                enter = slideInVertically { -it } + fadeIn(),
                                exit = slideOutVertically { -it } + fadeOut(),
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 6.dp)
                            ) {
                                if (activeBanner != null) {
                                    FloatingBannerNotice(banner = activeBanner)
                                }
                            }
                        }

                        GameBottomBar(
                            currentTab = currentTab,
                            claimableAchievements = claimableAchievements + dailyReadyCount,
                            canUnlockNextAnimal = canUnlockNext,
                            onSelectTab = gameViewModel::selectTab
                        )
                    }

                    val pendingOffline = offlineReward
                    if (pendingOffline != null) {
                        OfflineRewardDialog(
                            reward = pendingOffline,
                            onCollect = gameViewModel::collectOfflineReward
                        )
                    }
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        gameViewModel.onAppPaused()
    }

    override fun onResume() {
        super.onResume()
        gameViewModel.onAppResumed()
    }
}
