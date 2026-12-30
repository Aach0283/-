package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.ActiveMoveAnimation
import com.example.game.ChapterId
import com.example.game.GameUiState
import com.example.game.HINT_COST_COINS
import com.example.game.SHELF_CAPACITY
import com.example.game.SouqGameLogic
import com.example.game.SouqItem
import com.example.game.SouqLevels
import com.example.game.SouqViewModel
import com.example.game.TimeOfDay
import com.example.game.VendorMood
import com.example.ui.art.CalmCelebrationPetals
import com.example.ui.art.CuteVendorCharacter
import com.example.ui.art.SouqItemBadge
import com.example.ui.art.SouqPaperBackground
import com.example.ui.components.MangaIconBadgeButton
import com.example.ui.components.MangaPillButton
import com.example.ui.components.MangaStarRow
import com.example.ui.components.MangaStatChip
import com.example.ui.components.VendorSpeechBubble
import com.example.ui.theme.ShelfBack
import com.example.ui.theme.ShelfBody
import com.example.ui.theme.ShelfCompleteTint
import com.example.ui.theme.ShelfEdge
import com.example.ui.theme.ShelfHighlight
import com.example.ui.theme.ShelfSelectedGlow
import com.example.ui.theme.SouqCreamLight
import com.example.ui.theme.SouqHoney
import com.example.ui.theme.SouqHoneySoft
import com.example.ui.theme.SouqInk
import com.example.ui.theme.SouqInkSoft
import com.example.ui.theme.SouqParchment
import com.example.ui.theme.SouqSage
import com.example.ui.theme.SouqSageSoft
import com.example.ui.theme.SouqTerracotta
import com.example.ui.theme.SouqTerracottaSoft
import kotlin.math.roundToInt

@Composable
fun SouqGameScreen(
    uiState: GameUiState,
    onShelfTapped: (Int) -> SouqViewModel.TapFeedback,
    onUndoClick: () -> Unit,
    onRestartClick: () -> Unit,
    onHintClick: () -> Unit,
    onNextLevelClick: () -> Unit,
    onLevelsClick: () -> Unit,
    onHomeClick: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleTimeOfDay: () -> Unit
) {
    BackHandler { onLevelsClick() }

    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val chapter = uiState.currentChapter
    val timeOfDay = uiState.progress.timeOfDay
    val palette = chapter.palette(timeOfDay)
    val isNight = timeOfDay == TimeOfDay.NIGHT

    val slotCentersInRoot = remember(uiState.currentLevelNumber) {
        mutableStateMapOf<Pair<Int, Int>, Offset>()
    }
    var boardOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var lastItemSizePx by remember { mutableStateOf(with(density) { 52.dp.toPx() }) }

    val flightProgress = remember { Animatable(0f) }
    LaunchedEffect(uiState.activeMove?.id) {
        if (uiState.activeMove != null) {
            flightProgress.snapTo(0f)
            flightProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = SouqViewModel.MOVE_ANIM_DURATION_MS.toInt(),
                    easing = FastOutSlowInEasing
                )
            )
        }
    }

    val performShelfTap: (Int) -> Unit = { idx ->
        val feedback = onShelfTapped(idx)
        if (uiState.progress.hapticsEnabled) {
            when (feedback) {
                SouqViewModel.TapFeedback.SELECT,
                SouqViewModel.TapFeedback.MOVE -> haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                SouqViewModel.TapFeedback.COMPLETE,
                SouqViewModel.TapFeedback.WIN -> haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                else -> Unit
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                boardOriginInRoot = coords.positionInRoot()
            }
    ) {
        SouqPaperBackground(
            chapter = chapter,
            timeOfDay = timeOfDay,
            showAwning = true,
            showHangingLanterns = true
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(38.dp))

            // Top HUD Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MangaIconBadgeButton(
                        icon = Icons.Rounded.Home,
                        contentDescriptionText = stringResource(R.string.cd_home_icon),
                        onClick = onHomeClick,
                        testTag = "game_home_button"
                    )
                    MangaIconBadgeButton(
                        icon = Icons.Rounded.GridView,
                        contentDescriptionText = stringResource(R.string.cd_levels_icon),
                        onClick = onLevelsClick,
                        testTag = "game_levels_button"
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    MangaStatChip(
                        text = stringResource(
                            R.string.chapter_header,
                            stringResource(chapter.cityNameResId),
                            stringResource(R.string.label_level, uiState.currentLevelNumber),
                            stringResource(chapter.season.labelResId)
                        ),
                        containerColor = palette.badgeBg,
                        textColor = SouqInk
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.label_moves, uiState.moveCount),
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.onBackdrop
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MonetizationOn,
                                contentDescription = stringResource(R.string.cd_coins),
                                modifier = Modifier.size(15.dp),
                                tint = SouqHoney
                            )
                            Text(
                                text = stringResource(R.string.label_coins, uiState.progress.coins),
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.onBackdrop
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MangaIconBadgeButton(
                        icon = if (isNight) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescriptionText = stringResource(R.string.cd_toggle_time),
                        onClick = onToggleTimeOfDay,
                        containerColor = if (isNight) SouqHoneySoft else SouqCreamLight,
                        iconTint = SouqInk,
                        testTag = "game_time_button"
                    )
                    MangaIconBadgeButton(
                        icon = if (uiState.progress.soundEnabled) {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        },
                        contentDescriptionText = if (uiState.progress.soundEnabled) {
                            stringResource(R.string.label_sound_on)
                        } else {
                            stringResource(R.string.label_sound_off)
                        },
                        onClick = onToggleSound,
                        containerColor = if (uiState.progress.soundEnabled) SouqHoneySoft else SouqParchment,
                        iconTint = if (uiState.progress.soundEnabled) SouqInk else SouqInkSoft.copy(alpha = 0.55f),
                        testTag = "game_sound_button"
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Vendor reaction stage
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                CuteVendorCharacter(
                    mood = uiState.vendorMood,
                    contentDescriptionText = stringResource(R.string.cd_vendor),
                    modifier = Modifier.size(78.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                VendorSpeechBubble(
                    message = stringResource(uiState.vendorMessageResId),
                    modifier = Modifier.weight(1f, fill = false)
                )
            }

            // Responsive shelf board area
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                val shelfCount = uiState.shelves.size
                val rows: List<List<Int>> = remember(shelfCount) {
                    buildShelfRows(shelfCount)
                }
                val maxCols = rows.maxOfOrNull { it.size } ?: 3
                val numRows = rows.size
                val colSpacing = if (maxCols >= 4) 10.dp else 14.dp
                val rowSpacing = 2.dp

                val availW = maxWidth - colSpacing * (maxCols - 1) - 8.dp
                val availH = maxHeight - rowSpacing * (numRows - 1) - 8.dp
                val rawShelfW = (availW / maxCols).coerceIn(72.dp, 128.dp)
                val maxShelfH = (availH / numRows).coerceIn(156.dp, 268.dp)
                val itemSize = minOf(rawShelfW - 18.dp, (maxShelfH - 28.dp) / SHELF_CAPACITY)
                    .coerceIn(34.dp, 58.dp)
                val shelfWidth = (itemSize + 20.dp).coerceAtMost(rawShelfW)
                val slotHeight = itemSize + 3.dp

                LaunchedEffect(itemSize) {
                    lastItemSizePx = with(density) { itemSize.toPx() }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(rowSpacing, Alignment.CenterVertically)
                ) {
                    rows.forEach { rowIndices ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(colSpacing, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            rowIndices.forEach { shelfIdx ->
                                val shelf = uiState.shelves.getOrElse(shelfIdx) { emptyList() }
                                val isSelected = uiState.selectedShelfIndex == shelfIdx
                                val isHintTarget = uiState.hintPair?.second == shelfIdx
                                val isComplete = SouqGameLogic.isShelfComplete(shelf)
                                val isInvalidPulse = uiState.invalidShelfIndex == shelfIdx
                                val hideTopSlotForAnim = uiState.activeMove?.let {
                                    it.toShelf == shelfIdx && it.toSlot == shelf.lastIndex
                                } ?: false

                                SouqShelfCard(
                                    shelfIndex = shelfIdx,
                                    chapter = chapter,
                                    items = shelf,
                                    isSelected = isSelected,
                                    isHintTarget = isHintTarget,
                                    isComplete = isComplete,
                                    isInvalid = isInvalidPulse,
                                    invalidPulseId = uiState.invalidPulseId,
                                    hideTopItem = hideTopSlotForAnim,
                                    shelfWidth = shelfWidth,
                                    itemSize = itemSize,
                                    slotHeight = slotHeight,
                                    onSlotPositioned = { slotIdx, center ->
                                        slotCentersInRoot[shelfIdx to slotIdx] = center
                                    },
                                    onClick = { performShelfTap(shelfIdx) }
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = stringResource(R.string.label_rules_hint),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                    lineHeight = androidx.compose.ui.unit.TextUnit(21f, androidx.compose.ui.unit.TextUnitType.Sp)
                ),
                color = palette.onBackdrop,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .padding(bottom = 10.dp, top = 4.dp, start = 8.dp, end = 8.dp)
            )

            // Bottom tactile action bar: Undo / Hint / Restart
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .navigationBarsPadding()
                    .padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MangaPillButton(
                    text = stringResource(R.string.btn_undo),
                    onClick = {
                        if (uiState.progress.hapticsEnabled && uiState.canUndo) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onUndoClick()
                    },
                    modifier = Modifier.weight(1f),
                    containerColor = SouqHoneySoft,
                    contentColor = SouqInk,
                    icon = Icons.AutoMirrored.Rounded.Undo,
                    enabled = uiState.canUndo,
                    testTag = "undo_button"
                )
                MangaPillButton(
                    text = if (uiState.progress.coins >= HINT_COST_COINS) {
                        stringResource(R.string.hint_cost_label, HINT_COST_COINS)
                    } else {
                        stringResource(R.string.hint_free_label)
                    },
                    onClick = onHintClick,
                    modifier = Modifier.weight(1f),
                    containerColor = SouqSageSoft,
                    contentColor = SouqInk,
                    icon = Icons.Rounded.Lightbulb,
                    enabled = !uiState.isWon,
                    testTag = "hint_button"
                )
                MangaPillButton(
                    text = stringResource(R.string.btn_restart),
                    onClick = {
                        if (uiState.progress.hapticsEnabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onRestartClick()
                    },
                    modifier = Modifier.weight(1f),
                    containerColor = SouqTerracottaSoft,
                    contentColor = SouqInk,
                    icon = Icons.Rounded.Refresh,
                    testTag = "restart_button"
                )
            }
        }

        val activeMove = uiState.activeMove
        if (activeMove != null) {
            val startCenter = slotCentersInRoot[activeMove.fromShelf to activeMove.fromSlot]
            val endCenter = slotCentersInRoot[activeMove.toShelf to activeMove.toSlot]
            if (startCenter != null && endCenter != null) {
                FlyingItemOverlay(
                    activeMove = activeMove,
                    chapter = chapter,
                    startCenter = startCenter - boardOriginInRoot,
                    endCenter = endCenter - boardOriginInRoot,
                    progress = flightProgress.value,
                    itemSizePx = lastItemSizePx
                )
            }
        }

        AnimatedVisibility(
            visible = uiState.isWon,
            enter = fadeIn(tween(280)),
            exit = fadeOut(tween(180))
        ) {
            VictoryOverlay(
                moves = uiState.moveCount,
                earnedStars = uiState.earnedStars,
                coinsEarned = uiState.coinsEarnedOnWin,
                chapterUnlocked = uiState.chapterJustUnlocked,
                isNewBest = uiState.isNewBest,
                isFinalLevel = uiState.currentLevelNumber >= SouqLevels.all.size,
                onNextClick = onNextLevelClick,
                onReplayClick = onRestartClick,
                onLevelsClick = onLevelsClick
            )
        }
    }
}

private fun buildShelfRows(count: Int): List<List<Int>> {
    return when {
        count <= 4 -> listOf((0 until count).toList())
        count == 5 -> listOf(listOf(0, 1, 2), listOf(3, 4))
        count == 6 -> listOf(listOf(0, 1, 2), listOf(3, 4, 5))
        count == 7 -> listOf(listOf(0, 1, 2, 3), listOf(4, 5, 6))
        else -> (0 until count).toList().chunked(4)
    }
}

@Composable
private fun SouqShelfCard(
    shelfIndex: Int,
    chapter: ChapterId,
    items: List<SouqItem>,
    isSelected: Boolean,
    isHintTarget: Boolean,
    isComplete: Boolean,
    isInvalid: Boolean,
    invalidPulseId: Long,
    hideTopItem: Boolean,
    shelfWidth: Dp,
    itemSize: Dp,
    slotHeight: Dp,
    onSlotPositioned: (Int, Offset) -> Unit,
    onClick: () -> Unit
) {
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(invalidPulseId, isInvalid) {
        if (isInvalid) {
            shakeOffset.snapTo(0f)
            listOf(7f, -7f, 4f, -4f, 0f).forEach { target ->
                shakeOffset.animateTo(target, tween(durationMillis = 55))
            }
        }
    }

    val topLift by animateDpAsState(
        targetValue = if (isSelected) (-10).dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "item_lift"
    )

    val shelfTint = when {
        isComplete -> ShelfCompleteTint
        isSelected || isHintTarget -> ShelfSelectedGlow
        else -> ShelfBack
    }
    val borderColor = when {
        isComplete -> SouqSage
        isHintTarget -> SouqHoney
        isSelected -> SouqTerracotta
        else -> SouqInk.copy(alpha = 0.85f)
    }

    val cdText = when {
        isComplete && items.isNotEmpty() ->
            stringResource(
                R.string.cd_shelf_complete,
                shelfIndex + 1,
                stringResource(items.first().localizedNameRes(chapter))
            )
        isSelected -> stringResource(R.string.cd_shelf_selected, shelfIndex + 1)
        items.isEmpty() -> stringResource(R.string.cd_shelf_empty, shelfIndex + 1)
        else -> stringResource(R.string.cd_shelf, shelfIndex + 1, items.size)
    }

    Box(
        modifier = Modifier
            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
            .width(shelfWidth)
            .testTag("shelf_$shelfIndex")
            .semantics { contentDescription = cdText }
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 16.dp, bottomEnd = 16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = SouqInk.copy(alpha = 0.1f)),
                onClick = onClick
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.BottomCenter
            ) {
                Canvas(
                    modifier = Modifier
                        .width(shelfWidth)
                        .height(slotHeight * SHELF_CAPACITY + 16.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    val outline = Stroke(
                        width = if (isHintTarget) 4.4f else 3.2f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                    val plankH = 18f

                    drawRoundRect(
                        color = shelfTint,
                        topLeft = Offset(4f, 4f),
                        size = Size(w - 8f, h - plankH),
                        cornerRadius = CornerRadius(24f, 24f)
                    )
                    for (level in 1 until SHELF_CAPACITY) {
                        val y = h - plankH - (h - plankH - 12f) * level / SHELF_CAPACITY
                        drawLine(
                            color = ShelfEdge.copy(alpha = 0.25f),
                            start = Offset(14f, y),
                            end = Offset(w - 14f, y),
                            strokeWidth = 2f,
                            cap = StrokeCap.Round
                        )
                    }
                    drawRoundRect(
                        color = borderColor,
                        topLeft = Offset(4f, 4f),
                        size = Size(w - 8f, h - plankH),
                        cornerRadius = CornerRadius(24f, 24f),
                        style = outline
                    )

                    drawRoundRect(
                        color = ShelfEdge,
                        topLeft = Offset(1f, h - plankH - 2f),
                        size = Size(w - 2f, plankH + 1f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    drawRoundRect(
                        color = ShelfBody,
                        topLeft = Offset(1f, h - plankH - 4f),
                        size = Size(w - 2f, plankH - 2f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    drawLine(
                        color = ShelfHighlight,
                        start = Offset(12f, h - plankH),
                        end = Offset(w - 12f, h - plankH),
                        strokeWidth = 3f,
                        cap = StrokeCap.Round
                    )
                    drawRoundRect(
                        color = SouqInk,
                        topLeft = Offset(1f, h - plankH - 4f),
                        size = Size(w - 2f, plankH + 3f),
                        cornerRadius = CornerRadius(12f, 12f),
                        style = Stroke(width = 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }

                Column(
                    modifier = Modifier.padding(bottom = 11.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    for (slotIdx in (SHELF_CAPACITY - 1) downTo 0) {
                        val item = items.getOrNull(slotIdx)
                        val isTopItem = item != null && slotIdx == items.lastIndex
                        val hiddenForFlight = hideTopItem && isTopItem

                        Box(
                            modifier = Modifier
                                .size(width = itemSize + 6.dp, height = slotHeight)
                                .onGloballyPositioned { coords ->
                                    val pos = coords.positionInRoot()
                                    val center = Offset(
                                        pos.x + coords.size.width / 2f,
                                        pos.y + coords.size.height / 2f
                                    )
                                    onSlotPositioned(slotIdx, center)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (item != null && !hiddenForFlight) {
                                SouqItemBadge(
                                    item = item,
                                    chapter = chapter,
                                    modifier = Modifier
                                        .size(itemSize)
                                        .offset(y = if (isTopItem) topLift else 0.dp)
                                )
                            }
                        }
                    }
                }

                if (isComplete) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = (-11).dp)
                            .size(26.dp),
                        shape = CircleShape,
                        color = SouqSage,
                        border = BorderStroke(1.8.dp, SouqInk)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = SouqCreamLight,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FlyingItemOverlay(
    activeMove: ActiveMoveAnimation,
    chapter: ChapterId,
    startCenter: Offset,
    endCenter: Offset,
    progress: Float,
    itemSizePx: Float
) {
    val t = progress.coerceIn(0f, 1f)
    val arcLiftPx = (itemSizePx * 1.45f).coerceAtLeast(64f)
    val currentX = startCenter.x + (endCenter.x - startCenter.x) * t
    val linearY = startCenter.y + (endCenter.y - startCenter.y) * t
    val currentY = linearY - arcLiftPx * 4f * t * (1f - t)
    val scale = 1f + 0.12f * (4f * t * (1f - t))
    val density = LocalDensity.current
    val itemDp = with(density) { itemSizePx.toDp() }

    SouqItemBadge(
        item = activeMove.item,
        chapter = chapter,
        modifier = Modifier
            .offset {
                IntOffset(
                    x = (currentX - itemSizePx / 2f).roundToInt(),
                    y = (currentY - itemSizePx / 2f).roundToInt()
                )
            }
            .size(itemDp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
    )
}

@Composable
private fun VictoryOverlay(
    moves: Int,
    earnedStars: Int,
    coinsEarned: Int,
    chapterUnlocked: ChapterId?,
    isNewBest: Boolean,
    isFinalLevel: Boolean,
    onNextClick: () -> Unit,
    onReplayClick: () -> Unit,
    onLevelsClick: () -> Unit
) {
    val cardScale = remember { Animatable(0.88f) }
    LaunchedEffect(Unit) {
        cardScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SouqInk.copy(alpha = 0.36f)),
        contentAlignment = Alignment.Center
    ) {
        CalmCelebrationPetals()

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 380.dp)
                .padding(horizontal = 24.dp)
                .graphicsLayer {
                    scaleX = cardScale.value
                    scaleY = cardScale.value
                },
            contentAlignment = Alignment.TopCenter
        ) {
            Surface(
                modifier = Modifier
                    .padding(top = 64.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(30.dp),
                color = SouqCreamLight,
                border = BorderStroke(2.2.dp, SouqInk),
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 68.dp, bottom = 22.dp, start = 20.dp, end = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isFinalLevel) {
                            stringResource(R.string.victory_title_final)
                        } else {
                            stringResource(R.string.victory_title)
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        color = SouqInk,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isFinalLevel) {
                            stringResource(R.string.victory_subtitle_final)
                        } else {
                            stringResource(R.string.victory_subtitle)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = SouqInkSoft,
                        textAlign = TextAlign.Center
                    )

                    if (chapterUnlocked != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        MangaStatChip(
                            text = stringResource(
                                R.string.chapter_unlocked_badge,
                                stringResource(chapterUnlocked.cityNameResId)
                            ),
                            containerColor = chapterUnlocked.palette(TimeOfDay.DAY).badgeBg,
                            textColor = SouqInk,
                            icon = Icons.Rounded.WorkspacePremium
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    MangaStarRow(
                        earnedStars = earnedStars,
                        starSize = 38.dp,
                        spacing = 10.dp,
                        filledCd = stringResource(R.string.cd_star_filled),
                        emptyCd = stringResource(R.string.cd_star_empty)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MangaStatChip(
                            text = stringResource(R.string.victory_moves, moves),
                            containerColor = SouqHoneySoft,
                            textColor = SouqInk
                        )
                        MangaStatChip(
                            text = stringResource(R.string.victory_coins_earned, coinsEarned),
                            containerColor = SouqSageSoft,
                            textColor = SouqInk,
                            icon = Icons.Rounded.MonetizationOn
                        )
                    }

                    if (isNewBest) {
                        Spacer(modifier = Modifier.height(8.dp))
                        MangaStatChip(
                            text = stringResource(R.string.victory_best_new),
                            containerColor = SouqTerracottaSoft,
                            textColor = SouqInk
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    MangaPillButton(
                        text = if (isFinalLevel) {
                            stringResource(R.string.btn_all_levels)
                        } else {
                            stringResource(R.string.btn_next_level)
                        },
                        onClick = if (isFinalLevel) onLevelsClick else onNextClick,
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = SouqSage,
                        contentColor = SouqCreamLight,
                        icon = if (isFinalLevel) Icons.Rounded.GridView else Icons.AutoMirrored.Rounded.ArrowBack,
                        testTag = "victory_next_button"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    MangaPillButton(
                        text = stringResource(R.string.btn_replay_level),
                        onClick = onReplayClick,
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = SouqTerracottaSoft,
                        contentColor = SouqInk,
                        icon = Icons.Rounded.Refresh,
                        testTag = "victory_replay_button"
                    )
                }
            }

            Surface(
                modifier = Modifier.size(126.dp),
                shape = CircleShape,
                color = SouqHoneySoft,
                border = BorderStroke(2.2.dp, SouqInk),
                shadowElevation = 4.dp
            ) {
                CuteVendorCharacter(
                    mood = VendorMood.VICTORY,
                    contentDescriptionText = stringResource(R.string.cd_vendor),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp)
                )
            }
        }
    }
}
