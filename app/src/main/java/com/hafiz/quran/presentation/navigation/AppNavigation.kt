package com.hafiz.quran.presentation.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.ui.unit.IntOffset
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.hafiz.quran.R
import com.hafiz.quran.data.player.AudioPlayerManager
import com.hafiz.quran.domain.repository.QuranRepository
import com.hafiz.quran.presentation.components.MiniPlayer
import com.hafiz.quran.presentation.home.HomeScreen
import com.hafiz.quran.presentation.player.PlayerScreen
import com.hafiz.quran.presentation.section.SectionListScreen
import com.hafiz.quran.presentation.settings.SettingsScreen
import com.hafiz.quran.presentation.surah.JuzListScreen
import com.hafiz.quran.presentation.surah.SurahListScreen
import kotlinx.serialization.Serializable
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import androidx.compose.runtime.LaunchedEffect
import com.hafiz.quran.presentation.player.PlayerViewModel

// --- Type-safe Routes ---
@Serializable data object HomeRoute
@Serializable data object JuzListRoute
@Serializable data class SurahsRoute(val juzNumber: Int)
@Serializable data object SettingsRoute
@Serializable data class SectionListRoute(val surahId: Int)
@Serializable data class PlayerRoute(val surahId: Int = 0, val sectionId: Int = 0)

data class BottomNavItem(
    val label: Int,
    val icon: ImageVector,
    val route: Any
)

// --- Animation Specs ---
private const val ANIM_DURATION = 350
private val animSpec = tween<Float>(ANIM_DURATION, easing = FastOutSlowInEasing)
private val animSpecInt = tween<IntOffset>(ANIM_DURATION, easing = FastOutSlowInEasing)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val playerManager: AudioPlayerManager = koinInject()
    val repository: QuranRepository = koinInject()

    val playerState by playerManager.playerState.collectAsState()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute by remember(navBackStackEntry) {
        derivedStateOf { navBackStackEntry?.destination?.route }
    }

    val bottomNavItems = remember {
        listOf(
            BottomNavItem(R.string.home, Icons.Filled.Home, HomeRoute),
            BottomNavItem(R.string.surahs, Icons.Filled.MenuBook, JuzListRoute),
            BottomNavItem(R.string.settings, Icons.Filled.Settings, SettingsRoute)
        )
    }

    val showBottomBar by remember(currentRoute) {
        derivedStateOf {
            currentRoute?.let { route ->
                !route.contains("PlayerRoute") &&
                    !route.contains("SectionListRoute") &&
                    !route.contains("SurahsRoute")
            } ?: true
        }
    }

    val showMiniPlayer by remember(playerState, currentRoute) {
        derivedStateOf {
            playerState.currentSurahId > 0 && currentRoute?.contains("PlayerRoute") != true
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                Column {
                    // Mini Player
                    if (showMiniPlayer) {
                        val surahName = remember(playerState.currentSurahId) {
                            repository.getSurahById(playerState.currentSurahId)?.nameArabic ?: ""
                        }
                        val sectionInfo = remember(playerState.currentSurahId, playerState.currentSectionId) {
                            val sections = repository.getSectionsForSurah(playerState.currentSurahId)
                            val section = sections.find { it.id == playerState.currentSectionId }
                            section?.let { "الآيات ${it.startAyah} - ${it.endAyah}" } ?: ""
                        }
                        MiniPlayer(
                            isVisible = true,
                            isPlaying = playerState.isPlaying,
                            surahName = surahName,
                            sectionInfo = sectionInfo,
                            progress = if (playerState.duration > 0)
                                playerManager.getCurrentPosition().toFloat() / playerState.duration.toFloat()
                            else 0f,
                            onPlayPauseClick = { playerManager.togglePlayPause() },
                            onMiniPlayerClick = {
                                navController.navigate(
                                    PlayerRoute(playerState.currentSurahId, playerState.currentSectionId)
                                )
                            },
                            onCloseClick = { playerManager.stop() }
                        )
                    }

                    // Bottom Navigation
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        val routeStrings = remember {
                            mapOf(
                                HomeRoute to "HomeRoute",
                                JuzListRoute to "JuzListRoute",
                                SettingsRoute to "SettingsRoute"
                            )
                        }

                        bottomNavItems.forEach { item ->
                            val isSelected = currentRoute?.contains(routeStrings[item.route] ?: "") == true

                            NavigationBarItem(
                                selected = isSelected,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = null
                                    )
                                },
                                label = {
                                    Text(text = stringResource(item.label), style = MaterialTheme.typography.labelSmall)
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = HomeRoute,
            modifier = Modifier.padding(paddingValues),
            // Default transitions: smooth slide + fade for forward/back navigation
            enterTransition = {
                slideInHorizontally(animSpecInt) { it / 4 } + fadeIn(animSpec)
            },
            exitTransition = {
                slideOutHorizontally(animSpecInt) { -it / 4 } + fadeOut(animSpec)
            },
            popEnterTransition = {
                slideInHorizontally(animSpecInt) { -it / 4 } + fadeIn(animSpec)
            },
            popExitTransition = {
                slideOutHorizontally(animSpecInt) { it / 4 } + fadeOut(animSpec)
            }
        ) {
            composable<HomeRoute>(
                enterTransition = { fadeIn(animSpec) },
                exitTransition = { fadeOut(animSpec) },
                popEnterTransition = { fadeIn(animSpec) },
                popExitTransition = { fadeOut(animSpec) }
            ) {
                HomeScreen(
                    onNavigateToSurahs = {
                        navController.navigate(JuzListRoute) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavigateToPlayer = { surahId, sectionId ->
                        navController.navigate(PlayerRoute(surahId, sectionId))
                    },
                    onNavigateToJuz = { juzNumber ->
                        navController.navigate(SurahsRoute(juzNumber))
                    },
                    onNavigateToSurah = { surahId ->
                        navController.navigate(SectionListRoute(surahId))
                    }
                )
            }

            composable<JuzListRoute>(
                enterTransition = { fadeIn(animSpec) },
                exitTransition = { fadeOut(animSpec) },
                popEnterTransition = { fadeIn(animSpec) },
                popExitTransition = { fadeOut(animSpec) }
            ) {
                JuzListScreen(
                    onJuzClick = { juzNumber ->
                        navController.navigate(SurahsRoute(juzNumber))
                    }
                )
            }

            composable<SurahsRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<SurahsRoute>()
                SurahListScreen(
                    juzNumber = route.juzNumber,
                    onSurahClick = { surahId ->
                        navController.navigate(SectionListRoute(surahId))
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable<SettingsRoute>(
                enterTransition = { fadeIn(animSpec) },
                exitTransition = { fadeOut(animSpec) },
                popEnterTransition = { fadeIn(animSpec) },
                popExitTransition = { fadeOut(animSpec) }
            ) {
                SettingsScreen()
            }

            composable<SectionListRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<SectionListRoute>()
                SectionListScreen(
                    surahId = route.surahId,
                    onBackClick = { navController.popBackStack() },
                    onSectionClick = { surahId, sectionId ->
                        navController.navigate(PlayerRoute(surahId, sectionId))
                    }
                )
            }

            // Player: slide up from bottom (like Spotify full-screen player)
            composable<PlayerRoute>(
                enterTransition = {
                    slideInVertically(animSpecInt) { it } + fadeIn(animSpec)
                },
                exitTransition = {
                    fadeOut(animSpec)
                },
                popEnterTransition = {
                    fadeIn(animSpec)
                },
                popExitTransition = {
                    slideOutVertically(animSpecInt) { it } + fadeOut(animSpec)
                }
            ) { backStackEntry ->
                val route = backStackEntry.toRoute<PlayerRoute>()
                val viewModel: PlayerViewModel = koinViewModel()
                LaunchedEffect(route.surahId, route.sectionId) {
                    viewModel.loadAndPlay(route.surahId, route.sectionId)
                }
                PlayerScreen(
                    onBackClick = { navController.popBackStack() },
                    viewModel = viewModel
                )
            }
        }
    }
}
