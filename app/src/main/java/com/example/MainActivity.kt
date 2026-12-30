package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.GameScreen
import com.example.game.SouqViewModel
import com.example.game.TimeOfDay
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LevelSelectScreen
import com.example.ui.screens.SouqGameScreen
import com.example.ui.theme.SouqAlTarteebTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb())
        )
        setContent {
            SouqAlTarteebTheme {
                val viewModel: SouqViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val isNight = uiState.progress.timeOfDay == TimeOfDay.NIGHT

                LaunchedEffect(isNight) {
                    val transparent = Color.Transparent.toArgb()
                    if (isNight) {
                        enableEdgeToEdge(
                            statusBarStyle = SystemBarStyle.dark(transparent),
                            navigationBarStyle = SystemBarStyle.dark(transparent)
                        )
                    } else {
                        enableEdgeToEdge(
                            statusBarStyle = SystemBarStyle.light(transparent, transparent),
                            navigationBarStyle = SystemBarStyle.light(transparent, transparent)
                        )
                    }
                }

                AnimatedContent(
                    targetState = uiState.screen,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(240)) togetherWith
                            fadeOut(animationSpec = tween(180))
                    },
                    label = "screen_transition"
                ) { screen ->
                    when (screen) {
                        GameScreen.HOME -> HomeScreen(
                            progress = uiState.progress,
                            onPlayClick = viewModel::startContinueGame,
                            onLevelsClick = viewModel::openLevels,
                            onToggleSound = viewModel::toggleSound,
                            onToggleTimeOfDay = viewModel::toggleTimeOfDay
                        )
                        GameScreen.LEVELS -> LevelSelectScreen(
                            progress = uiState.progress,
                            onBackClick = viewModel::openHome,
                            onSelectLevel = viewModel::startLevel
                        )
                        GameScreen.GAME -> SouqGameScreen(
                            uiState = uiState,
                            onShelfTapped = viewModel::onShelfTapped,
                            onUndoClick = viewModel::undoMove,
                            onRestartClick = viewModel::restartLevel,
                            onHintClick = viewModel::useHint,
                            onNextLevelClick = viewModel::nextLevel,
                            onLevelsClick = viewModel::openLevels,
                            onHomeClick = viewModel::openHome,
                            onToggleSound = viewModel::toggleSound,
                            onToggleTimeOfDay = viewModel::toggleTimeOfDay
                        )
                    }
                }
            }
        }
    }
}
