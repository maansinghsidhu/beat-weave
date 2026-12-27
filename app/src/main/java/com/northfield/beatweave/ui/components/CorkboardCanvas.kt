package com.northfield.beatweave.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.northfield.beatweave.R
import com.northfield.beatweave.domain.BeatAct
import com.northfield.beatweave.domain.BeatCard
import com.northfield.beatweave.ui.theme.TabularMetricStyle
import kotlin.math.roundToInt

@Composable
fun CorkboardStudioPane(
    beats: List<BeatCard>,
    isListMode: Boolean,
    onToggleListMode: () -> Unit,
    onOpenNewBeat: () -> Unit,
    onEditBeat: (BeatCard) -> Unit,
    onMoveBeat: (String, Int) -> Unit,
    onToggleCompleted: (BeatCard) -> Unit,
    modifier: Modifier = Modifier,
) {
    var zoomScale by remember { mutableFloatStateOf(1.0f) }
    var panOffset by remember { mutableStateOf(Offset(24f, 24f)) }
    val haptics = LocalHapticFeedback.current

    Column(modifier = modifier.fillMaxSize()) {
        CorkboardToolbar(
            beatCount = beats.size,
            zoomScale = zoomScale,
            isListMode = isListMode,
            onZoomIn = { zoomScale = (zoomScale + 0.25f).coerceAtMost(1.8f) },
            onZoomOut = { zoomScale = (zoomScale - 0.25f).coerceAtLeast(0.55f) },
            onResetView = {
                zoomScale = 1.0f
                panOffset = Offset(24f, 24f)
            },
            onToggleListMode = onToggleListMode,
            onOpenNewBeat = onOpenNewBeat,
        )

        if (beats.isEmpty()) {
            EmptyCorkboardState(onOpenNewBeat = onOpenNewBeat)
        } else if (isListMode) {
            AccessibleBeatList(
                beats = beats,
                onEditBeat = onEditBeat,
                onMoveBeat = { id, delta ->
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onMoveBeat(id, delta)
                },
                onToggleCompleted = onToggleCompleted,
            )
        } else {
            SpatialCorkboardCanvas(
                beats = beats,
                zoomScale = zoomScale,
                panOffset = panOffset,
                onTransform = { panDelta, zoomDelta ->
                    zoomScale = (zoomScale * zoomDelta).coerceIn(0.55f, 1.85f)
                    panOffset = Offset(
                        x = (panOffset.x + panDelta.x).coerceIn(-2200f, 320f),
                        y = (panOffset.y + panDelta.y).coerceIn(-1600f, 320f),
                    )
                },
                onDoubleTapZoom = {
                    zoomScale = if (zoomScale < 1.15f) 1.4f else 0.72f
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                },
                onEditBeat = onEditBeat,
                onMoveBeat = { id, delta ->
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onMoveBeat(id, delta)
                },
                onToggleCompleted = onToggleCompleted,
            )
        }
    }
}

@Composable
private fun CorkboardToolbar(
    beatCount: Int,
    zoomScale: Float,
    isListMode: Boolean,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onResetView: () -> Unit,
    onToggleListMode: () -> Unit,
    onOpenNewBeat: () -> Unit,
) {
    val lodLabel = when {
        zoomScale < 0.78f -> stringResource(R.string.corkboard_lod_macro)
        zoomScale > 1.25f -> stringResource(R.string.corkboard_lod_detail)
        else -> stringResource(R.string.corkboard_lod_standard)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(
            onClick = onOpenNewBeat,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("corkboard_add_beat_button"),
        ) {
            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.corkboard_pin_beat_fmt, beatCount))
        }

        FilterChip(
            selected = isListMode,
            onClick = onToggleListMode,
            label = {
                Text(
                    if (isListMode) {
                        stringResource(R.string.corkboard_canvas_view)
                    } else {
                        stringResource(R.string.corkboard_list_order)
                    },
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = if (isListMode) Icons.Outlined.GridView else Icons.Outlined.FormatListNumbered,
                    contentDescription = stringResource(R.string.cd_toggle_list_mode),
                    modifier = Modifier.size(18.dp),
                )
            },
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("corkboard_toggle_list_mode"),
        )

        if (!isListMode) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onZoomOut,
                        modifier = Modifier.testTag("corkboard_zoom_out"),
                    ) {
                        Icon(Icons.Outlined.ZoomOut, contentDescription = stringResource(R.string.cd_zoom_out))
                    }
                    Text(
                        text = "$lodLabel ${(zoomScale * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelMedium.merge(TabularMetricStyle),
                        modifier = Modifier
                            .clickable(onClick = onResetView)
                            .padding(horizontal = 6.dp)
                            .testTag("corkboard_zoom_reset"),
                    )
                    IconButton(
                        onClick = onZoomIn,
                        modifier = Modifier.testTag("corkboard_zoom_in"),
                    ) {
                        Icon(Icons.Outlined.ZoomIn, contentDescription = stringResource(R.string.cd_zoom_in))
                    }
                }
            }
        }
    }
}

@Composable
private fun SpatialCorkboardCanvas(
    beats: List<BeatCard>,
    zoomScale: Float,
    panOffset: Offset,
    onTransform: (Offset, Float) -> Unit,
    onDoubleTapZoom: () -> Unit,
    onEditBeat: (BeatCard) -> Unit,
    onMoveBeat: (String, Int) -> Unit,
    onToggleCompleted: (BeatCard) -> Unit,
) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
    val laneLineColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)
    val density = LocalDensity.current
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    val laneWidthPx = with(density) { (252.dp * zoomScale).toPx() }
    val cardWidthDp = (232f * zoomScale).dp
    val cardHeightPx = with(density) { (176.dp * zoomScale).toPx() }
    val laneHeaderPx = with(density) { (44.dp * zoomScale).toPx() }
    val gapPx = with(density) { (14.dp * zoomScale).toPx() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .onSizeChanged { canvasSize = it }
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    onTransform(pan, zoom)
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(onDoubleTap = { onDoubleTapZoom() })
            }
            .testTag("corkboard_canvas_surface"),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = (36f * zoomScale).coerceIn(18f, 72f)
            val startX = ((panOffset.x % step) + step) % step
            val startY = ((panOffset.y % step) + step) % step
            var x = startX
            while (x < size.width) {
                var y = startY
                while (y < size.height) {
                    drawCircle(
                        color = gridColor,
                        radius = 1.6f * zoomScale.coerceIn(0.8f, 1.4f),
                        center = Offset(x, y),
                    )
                    y += step
                }
                x += step
            }

            BeatAct.entries.forEachIndexed { laneIdx, _ ->
                val laneX = panOffset.x + laneIdx * (laneWidthPx + gapPx)
                drawLine(
                    color = laneLineColor,
                    start = Offset(laneX, 0f),
                    end = Offset(laneX, size.height),
                    strokeWidth = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
                )
            }
        }

        val grouped = BeatAct.entries.map { act ->
            act to beats.filter { it.act == act }.sortedBy { it.orderIndex }
        }

        grouped.forEachIndexed { laneIdx, (act, actBeats) ->
            val laneX = (panOffset.x + laneIdx * (laneWidthPx + gapPx)).roundToInt()
            val headerY = panOffset.y.roundToInt()

            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .offset { IntOffset(laneX, headerY) }
                    .width(cardWidthDp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = act.displayLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${actBeats.size} · ${act.rangeLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }

            actBeats.forEachIndexed { cardIdx, beat ->
                val cardX = laneX
                val cardY = (panOffset.y + laneHeaderPx + gapPx + cardIdx * (cardHeightPx + gapPx)).roundToInt()
                val visible = cardX + laneWidthPx > -80 &&
                    cardX < canvasSize.width + 80 &&
                    cardY + cardHeightPx > -80 &&
                    cardY < canvasSize.height + 80

                if (visible || canvasSize == IntSize.Zero) {
                    CorkboardIndexCard(
                        beat = beat,
                        zoomScale = zoomScale,
                        onEdit = { onEditBeat(beat) },
                        onMoveUp = { onMoveBeat(beat.id, -1) },
                        onMoveDown = { onMoveBeat(beat.id, +1) },
                        onToggleCompleted = { onToggleCompleted(beat) },
                        modifier = Modifier
                            .offset { IntOffset(cardX, cardY) }
                            .width(cardWidthDp),
                    )
                }
            }
        }
    }
}

@Composable
private fun CorkboardIndexCard(
    beat: BeatCard,
    zoomScale: Float,
    onEdit: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onToggleCompleted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isMacro = zoomScale < 0.78f
    val isDetail = zoomScale > 1.25f
    val borderColor = if (beat.isCompleted) {
        MaterialTheme.colorScheme.secondary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 2.dp,
        shadowElevation = 3.dp,
        modifier = modifier
            .border(1.5.dp, borderColor, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onEdit)
            .testTag("beat_card_${beat.id}"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.tertiary),
                    )
                    Text(
                        text = "#${beat.orderIndex + 1} · ${beat.beatName} · ${beat.targetPercent}%",
                        style = MaterialTheme.typography.labelSmall.merge(TabularMetricStyle),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = onToggleCompleted,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("beat_toggle_done_${beat.id}"),
                ) {
                    Icon(
                        imageVector = if (beat.isCompleted) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = if (beat.isCompleted) {
                            stringResource(R.string.cd_mark_incomplete)
                        } else {
                            stringResource(R.string.cd_mark_completed)
                        },
                        tint = if (beat.isCompleted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Text(
                text = beat.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = if (isMacro) 1 else 2,
                overflow = TextOverflow.Ellipsis,
            )

            if (!isMacro) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                    text = beat.synopsis.ifBlank { stringResource(R.string.corkboard_tap_to_add_synopsis) },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = if (isDetail) 4 else 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${beat.wordCount}/${beat.targetWordCount}w" +
                        if (beat.povCharacter.isNotBlank()) " · ${beat.povCharacter}" else "",
                    style = MaterialTheme.typography.labelSmall.merge(TabularMetricStyle),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Row {
                    IconButton(
                        onClick = onMoveUp,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("beat_move_up_${beat.id}"),
                    ) {
                        Icon(
                            Icons.Outlined.ArrowUpward,
                            contentDescription = stringResource(R.string.cd_move_beat_earlier),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    IconButton(
                        onClick = onMoveDown,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("beat_move_down_${beat.id}"),
                    ) {
                        Icon(
                            Icons.Outlined.ArrowDownward,
                            contentDescription = stringResource(R.string.cd_move_beat_later),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AccessibleBeatList(
    beats: List<BeatCard>,
    onEditBeat: (BeatCard) -> Unit,
    onMoveBeat: (String, Int) -> Unit,
    onToggleCompleted: (BeatCard) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("corkboard_list_view"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        itemsIndexed(beats, key = { _, b -> b.id }) { _, beat ->
            CorkboardIndexCard(
                beat = beat,
                zoomScale = 1.35f,
                onEdit = { onEditBeat(beat) },
                onMoveUp = { onMoveBeat(beat.id, -1) },
                onMoveDown = { onMoveBeat(beat.id, +1) },
                onToggleCompleted = { onToggleCompleted(beat) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun EmptyCorkboardState(onOpenNewBeat: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Style,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp),
            )
            Text(
                text = stringResource(R.string.corkboard_empty_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = stringResource(R.string.corkboard_empty_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = onOpenNewBeat,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.corkboard_pin_first_beat))
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun BeatEditorDialog(
    initialBeat: BeatCard?,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        beatName: String,
        act: BeatAct,
        targetPercent: Int,
        synopsis: String,
        povCharacter: String,
        targetWordCount: Int,
        emotionalCharge: Int,
    ) -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    var title by remember(initialBeat) { mutableStateOf(initialBeat?.title ?: "") }
    var beatName by remember(initialBeat) { mutableStateOf(initialBeat?.beatName ?: "Scene Beat") }
    var act by remember(initialBeat) { mutableStateOf(initialBeat?.act ?: BeatAct.ACT_I) }
    var targetPercentText by remember(initialBeat) { mutableStateOf((initialBeat?.targetPercent ?: 25).toString()) }
    var pov by remember(initialBeat) { mutableStateOf(initialBeat?.povCharacter ?: "") }
    var synopsis by remember(initialBeat) { mutableStateOf(initialBeat?.synopsis ?: "") }
    var targetWordsText by remember(initialBeat) { mutableStateOf((initialBeat?.targetWordCount ?: 4000).toString()) }
    var charge by remember(initialBeat) { mutableIntStateOf(initialBeat?.emotionalCharge ?: 1) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(stringResource(R.string.beat_dialog_delete_title)) },
            text = { Text(stringResource(R.string.beat_dialog_delete_body_fmt, initialBeat?.title ?: title)) },
            confirmButton = {
                TextButton(onClick = onDelete) {
                    Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = {
            Text(
                text = if (initialBeat == null) {
                    stringResource(R.string.beat_dialog_new_title)
                } else {
                    stringResource(R.string.beat_dialog_edit_title)
                },
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.beat_field_title)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("beat_title_input"),
                )
                OutlinedTextField(
                    value = beatName,
                    onValueChange = { beatName = it },
                    label = { Text(stringResource(R.string.beat_field_label)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("beat_name_input"),
                )
                Text(stringResource(R.string.beat_field_act_quadrant), style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    BeatAct.entries.forEach { candidate ->
                        FilterChip(
                            selected = act == candidate,
                            onClick = { act = candidate },
                            label = { Text(candidate.displayLabel) },
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = targetPercentText,
                        onValueChange = { targetPercentText = it.filter(Char::isDigit).take(3) },
                        label = { Text(stringResource(R.string.beat_field_target_percent)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = targetWordsText,
                        onValueChange = { targetWordsText = it.filter(Char::isDigit).take(6) },
                        label = { Text(stringResource(R.string.beat_field_word_target)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedTextField(
                    value = pov,
                    onValueChange = { pov = it },
                    label = { Text(stringResource(R.string.beat_field_pov)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("beat_pov_input"),
                )
                OutlinedTextField(
                    value = synopsis,
                    onValueChange = { synopsis = it },
                    label = { Text(stringResource(R.string.beat_field_synopsis)) },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("beat_synopsis_input"),
                )
                val polaritySign = if (charge > 0) "+$charge" else "$charge"
                Text(
                    text = stringResource(R.string.beat_field_polarity_fmt, polaritySign),
                    style = MaterialTheme.typography.labelMedium.merge(TabularMetricStyle),
                )
                Slider(
                    value = charge.toFloat(),
                    onValueChange = { charge = it.roundToInt() },
                    valueRange = -5f..5f,
                    steps = 9,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            title,
                            beatName,
                            act,
                            (targetPercentText.toIntOrNull() ?: 25).coerceIn(1, 100),
                            synopsis,
                            pov,
                            (targetWordsText.toIntOrNull() ?: 4000).coerceIn(100, 50000),
                            charge,
                        )
                    }
                },
                enabled = title.isNotBlank(),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("beat_save_button"),
            ) {
                Text(stringResource(R.string.beat_action_save_card))
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (onDelete != null) {
                    TextButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("beat_delete_button"),
                    ) {
                        Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        },
    )
}
