package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.ChapterId
import com.example.game.PlayerProgress
import com.example.game.SouqItem
import com.example.game.SouqLevels
import com.example.game.TimeOfDay
import com.example.game.VendorMood
import com.example.ui.art.CuteVendorCharacter
import com.example.ui.art.SouqItemBadge
import com.example.ui.art.SouqPaperBackground
import com.example.ui.components.MangaIconBadgeButton
import com.example.ui.components.MangaPillButton
import com.example.ui.components.MangaStatChip
import com.example.ui.theme.ShelfBody
import com.example.ui.theme.ShelfEdge
import com.example.ui.theme.ShelfHighlight
import com.example.ui.theme.SouqCreamLight
import com.example.ui.theme.SouqHoneySoft
import com.example.ui.theme.SouqInk
import com.example.ui.theme.SouqInkSoft
import com.example.ui.theme.SouqSage
import com.example.ui.theme.SouqSageSoft
import com.example.ui.theme.SouqTerracotta

@Composable
fun HomeScreen(
    progress: PlayerProgress,
    onPlayClick: () -> Unit,
    onLevelsClick: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleTimeOfDay: () -> Unit
) {
    val activeChapter = ChapterId.forLevel(progress.lastLevel)
    val palette = activeChapter.palette(progress.timeOfDay)
    val hasProgress = progress.completedLevels.isNotEmpty() || progress.highestUnlockedLevel > 1
    val playLabel = if (hasProgress) stringResource(R.string.btn_continue) else stringResource(R.string.btn_play)
    val isNight = progress.timeOfDay == TimeOfDay.NIGHT

    Box(modifier = Modifier.fillMaxSize()) {
        SouqPaperBackground(
            chapter = activeChapter,
            timeOfDay = progress.timeOfDay,
            showAwning = true,
            showHangingLanterns = true
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(94.dp))

            // Offline + active city chip
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MangaStatChip(
                    text = stringResource(R.string.label_offline_badge),
                    containerColor = SouqSageSoft,
                    textColor = SouqInk,
                    icon = Icons.Rounded.WifiOff
                )
                MangaStatChip(
                    text = stringResource(
                        R.string.chapter_header,
                        stringResource(activeChapter.cityNameResId),
                        stringResource(activeChapter.countryNameResId),
                        stringResource(activeChapter.season.labelResId)
                    ),
                    containerColor = palette.badgeBg,
                    textColor = SouqInk
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.title_souq),
                style = MaterialTheme.typography.displaySmall,
                color = palette.onBackdrop,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.subtitle_souq),
                style = MaterialTheme.typography.bodyLarge,
                color = palette.onBackdrop.copy(alpha = if (isNight) 0.85f else 0.72f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Hero arched showcase card featuring cute vendor & current city's 5 unique icons
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp),
                shape = RoundedCornerShape(
                    topStart = 96.dp,
                    topEnd = 96.dp,
                    bottomStart = 28.dp,
                    bottomEnd = 28.dp
                ),
                color = SouqCreamLight,
                border = BorderStroke(2.2.dp, SouqInk),
                shadowElevation = 3.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SouqHoneySoft,
                        border = BorderStroke(1.4.dp, SouqInk.copy(alpha = 0.65f))
                    ) {
                        Text(
                            text = stringResource(R.string.vendor_home_greeting),
                            style = MaterialTheme.typography.labelMedium,
                            color = SouqInk,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    CuteVendorCharacter(
                        mood = VendorMood.HAPPY,
                        contentDescriptionText = stringResource(R.string.cd_vendor),
                        modifier = Modifier.size(160.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        SouqItem.entries.forEach { item ->
                            SouqItemBadge(
                                item = item,
                                chapter = activeChapter,
                                modifier = Modifier.size(50.dp)
                            )
                        }
                    }

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(16.dp)
                    ) {
                        val stroke = Stroke(width = 2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        drawRoundRect(
                            color = ShelfEdge,
                            topLeft = Offset(0f, 3f),
                            size = Size(size.width, size.height - 3f),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                        drawRoundRect(
                            color = ShelfBody,
                            topLeft = Offset(0f, 0f),
                            size = Size(size.width, size.height - 5f),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                        drawLine(
                            color = ShelfHighlight,
                            start = Offset(10f, 4f),
                            end = Offset(size.width - 10f, 4f),
                            strokeWidth = 3f,
                            cap = StrokeCap.Round
                        )
                        drawRoundRect(
                            color = SouqInk,
                            topLeft = Offset(0f, 0f),
                            size = Size(size.width, size.height - 3f),
                            cornerRadius = CornerRadius(10f, 10f),
                            style = stroke
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 320.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MangaPillButton(
                    text = playLabel,
                    onClick = onPlayClick,
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = SouqTerracotta,
                    contentColor = SouqCreamLight,
                    icon = Icons.Rounded.PlayArrow,
                    testTag = "play_button"
                )

                MangaPillButton(
                    text = stringResource(R.string.btn_levels),
                    onClick = onLevelsClick,
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = SouqSage,
                    contentColor = SouqCreamLight,
                    icon = Icons.Rounded.GridView,
                    testTag = "levels_button"
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MangaStatChip(
                    text = stringResource(
                        R.string.label_progress,
                        progress.completedLevels.size,
                        SouqLevels.all.size
                    ),
                    containerColor = SouqCreamLight,
                    textColor = SouqInkSoft
                )
                MangaStatChip(
                    text = stringResource(R.string.stamps_progress, progress.completedChaptersCount),
                    containerColor = SouqHoneySoft,
                    textColor = SouqInk,
                    icon = Icons.Rounded.WorkspacePremium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Topmost safe floating controls (Coins, Day/Night, Sound)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(start = 16.dp, end = 16.dp, top = 38.dp, bottom = 8.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MangaStatChip(
                text = stringResource(R.string.label_coins, progress.coins),
                containerColor = SouqHoneySoft,
                textColor = SouqInk,
                icon = Icons.Rounded.MonetizationOn
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MangaIconBadgeButton(
                    icon = if (isNight) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescriptionText = stringResource(R.string.cd_toggle_time),
                    onClick = onToggleTimeOfDay,
                    containerColor = if (isNight) SouqHoneySoft else SouqCreamLight,
                    iconTint = SouqInk,
                    testTag = "home_time_button"
                )
                MangaIconBadgeButton(
                    icon = if (progress.soundEnabled) {
                        Icons.AutoMirrored.Rounded.VolumeUp
                    } else {
                        Icons.AutoMirrored.Rounded.VolumeOff
                    },
                    contentDescriptionText = if (progress.soundEnabled) {
                        stringResource(R.string.label_sound_on)
                    } else {
                        stringResource(R.string.label_sound_off)
                    },
                    onClick = onToggleSound,
                    containerColor = if (progress.soundEnabled) SouqHoneySoft else SouqCreamLight,
                    iconTint = if (progress.soundEnabled) SouqInk else SouqInkSoft.copy(alpha = 0.55f),
                    testTag = "home_sound_button"
                )
            }
        }
    }
}
