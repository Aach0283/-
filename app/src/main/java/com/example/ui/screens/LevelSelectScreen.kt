package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.ChapterId
import com.example.game.PlayerProgress
import com.example.game.SouqItem
import com.example.game.SouqLevels
import com.example.ui.art.SouqItemBadge
import com.example.ui.art.SouqPaperBackground
import com.example.ui.components.MangaIconBadgeButton
import com.example.ui.components.MangaStarRow
import com.example.ui.components.MangaStatChip
import com.example.ui.theme.SouqCreamLight
import com.example.ui.theme.SouqHoneySoft
import com.example.ui.theme.SouqInk
import com.example.ui.theme.SouqInkSoft
import com.example.ui.theme.SouqParchment
import com.example.ui.theme.SouqSage
import com.example.ui.theme.SouqSageSoft

@Composable
fun LevelSelectScreen(
    progress: PlayerProgress,
    onBackClick: () -> Unit,
    onSelectLevel: (Int) -> Unit
) {
    BackHandler { onBackClick() }

    val activeChapter = ChapterId.forLevel(progress.lastLevel)
    val palette = activeChapter.palette(progress.timeOfDay)

    Box(modifier = Modifier.fillMaxSize()) {
        SouqPaperBackground(
            chapter = activeChapter,
            timeOfDay = progress.timeOfDay,
            showAwning = false,
            showHangingLanterns = true
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Top Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MangaIconBadgeButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescriptionText = stringResource(R.string.btn_back),
                    onClick = onBackClick,
                    testTag = "levels_back_button"
                )

                Text(
                    text = stringResource(R.string.btn_levels),
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.onBackdrop
                )

                MangaStatChip(
                    text = stringResource(R.string.stamps_progress, progress.completedChaptersCount),
                    containerColor = SouqHoneySoft,
                    textColor = SouqInk,
                    icon = Icons.Rounded.WorkspacePremium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Scrollable Passport Map grouped by the 4 Countries & Seasons
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .weight(1f),
                contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(ChapterId.entries, key = { it.name }) { chapter ->
                    ChapterPassportCard(
                        chapter = chapter,
                        progress = progress,
                        onSelectLevel = onSelectLevel
                    )
                }
            }
        }
    }
}

@Composable
private fun ChapterPassportCard(
    chapter: ChapterId,
    progress: PlayerProgress,
    onSelectLevel: (Int) -> Unit
) {
    val isUnlocked = progress.isChapterUnlocked(chapter)
    val isCompleted = progress.isChapterCompleted(chapter)
    val palette = chapter.palette(progress.timeOfDay)
    val cardColor = if (isUnlocked) SouqCreamLight else SouqParchment.copy(alpha = 0.88f)
    val borderColor = if (isCompleted) SouqSage else if (isUnlocked) SouqInk.copy(alpha = 0.85f) else SouqInk.copy(alpha = 0.35f)
    val chapterLevels = (chapter.startLevel..chapter.endLevel).map { SouqLevels.byNumber(it) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = cardColor,
        border = BorderStroke(2.dp, borderColor),
        shadowElevation = if (isUnlocked) 2.dp else 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Chapter Header: City · Country (Season) + Stamp indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(chapter.cityNameResId),
                            style = MaterialTheme.typography.titleLarge,
                            color = if (isUnlocked) SouqInk else SouqInkSoft.copy(alpha = 0.65f)
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isUnlocked) palette.badgeBg else SouqParchment,
                            border = BorderStroke(1.dp, SouqInk.copy(alpha = if (isUnlocked) 0.4f else 0.2f))
                        ) {
                            Text(
                                text = stringResource(chapter.season.labelResId),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isUnlocked) SouqInk else SouqInkSoft.copy(alpha = 0.6f),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = stringResource(chapter.countryNameResId),
                        style = MaterialTheme.typography.labelMedium,
                        color = SouqInkSoft.copy(alpha = if (isUnlocked) 0.9f else 0.55f)
                    )
                }

                if (isCompleted) {
                    MangaStatChip(
                        text = stringResource(chapter.stampTitleResId),
                        containerColor = SouqSageSoft,
                        textColor = SouqInk,
                        icon = Icons.Rounded.WorkspacePremium
                    )
                } else if (!isUnlocked) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = stringResource(R.string.cd_lock_icon),
                        tint = SouqInkSoft.copy(alpha = 0.55f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Mini preview strip showcasing the 5 unique icons of this country!
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = if (isUnlocked) palette.badgeBg.copy(alpha = 0.55f) else SouqParchment.copy(alpha = 0.65f),
                border = BorderStroke(1.2.dp, SouqInk.copy(alpha = if (isUnlocked) 0.25f else 0.14f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SouqItem.entries.forEach { item ->
                        SouqItemBadge(
                            item = item,
                            chapter = chapter,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
            }

            // 5 compact arched level tiles for this chapter
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                chapterLevels.forEach { level ->
                    val lvlUnlocked = level.number <= progress.highestUnlockedLevel
                    val lvlCompleted = level.number in progress.completedLevels
                    val stars = progress.stars[level.number] ?: 0
                    val shape = RoundedCornerShape(16.dp)
                    val tileBg = when {
                        lvlCompleted -> SouqSageSoft
                        lvlUnlocked -> SouqHoneySoft
                        else -> SouqParchment
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(68.dp)
                            .testTag("level_card_${level.number}")
                            .clip(shape)
                            .clickable(
                                enabled = lvlUnlocked,
                                indication = ripple(color = SouqInk.copy(alpha = 0.14f)),
                                interactionSource = null,
                                onClick = { onSelectLevel(level.number) }
                            ),
                        shape = shape,
                        color = tileBg,
                        border = BorderStroke(
                            1.5.dp,
                            if (lvlUnlocked) SouqInk.copy(alpha = 0.78f) else SouqInk.copy(alpha = 0.28f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 2.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            if (lvlCompleted) {
                                Surface(
                                    modifier = Modifier.size(16.dp),
                                    shape = CircleShape,
                                    color = SouqSage
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = stringResource(R.string.cd_done_icon),
                                            tint = SouqCreamLight,
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }
                                }
                            } else if (!lvlUnlocked) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = stringResource(R.string.cd_lock_icon),
                                    tint = SouqInkSoft.copy(alpha = 0.55f),
                                    modifier = Modifier.size(14.dp)
                                )
                            } else {
                                Spacer(modifier = Modifier.height(14.dp))
                            }

                            Text(
                                text = level.number.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                color = if (lvlUnlocked) SouqInk else SouqInkSoft.copy(alpha = 0.55f),
                                textAlign = TextAlign.Center
                            )

                            MangaStarRow(
                                earnedStars = if (lvlCompleted) stars else 0,
                                starSize = 11.dp,
                                spacing = 1.dp,
                                filledCd = stringResource(R.string.cd_star_filled),
                                emptyCd = stringResource(R.string.cd_star_empty)
                            )
                        }
                    }
                }
            }
        }
    }
}
