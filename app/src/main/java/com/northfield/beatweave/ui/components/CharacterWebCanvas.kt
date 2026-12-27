package com.northfield.beatweave.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.northfield.beatweave.R
import com.northfield.beatweave.domain.CharacterEdge
import com.northfield.beatweave.domain.CharacterNode
import com.northfield.beatweave.domain.CharacterRelationType
import com.northfield.beatweave.domain.CharacterRole
import com.northfield.beatweave.ui.theme.*
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun CharacterWebStudioPane(
    characters: List<CharacterNode>,
    edges: List<CharacterEdge>,
    onAddCharacter: (String, CharacterRole, String) -> Unit,
    onUpdateCharacter: (CharacterNode) -> Unit,
    onMoveCharacter: (CharacterNode, Float, Float) -> Unit,
    onDeleteCharacter: (String) -> Unit,
    onAddEdge: (String, String, CharacterRelationType, String) -> Unit,
    onDeleteEdge: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddCharacterDialog by remember { mutableStateOf(false) }
    var showAddEdgeDialog by remember { mutableStateOf(false) }
    var editingCharacter by remember { mutableStateOf<CharacterNode?>(null) }
    var canvasSize by remember { mutableStateOf(IntSize(800, 560)) }
    val dark = isSystemInDarkTheme()

    val relationColors = mapOf(
        CharacterRelationType.ALLY to if (dark) EdgeAllyDark else EdgeAllyLight,
        CharacterRelationType.RIVAL to if (dark) EdgeRivalDark else EdgeRivalLight,
        CharacterRelationType.SECRET to if (dark) EdgeSecretDark else EdgeSecretLight,
        CharacterRelationType.MENTOR to if (dark) EdgeMentorDark else EdgeMentorLight,
    )

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = { showAddCharacterDialog = true },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("character_add_button"),
            ) {
                Icon(Icons.Outlined.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.char_add_button))
            }
            OutlinedButton(
                onClick = { showAddEdgeDialog = true },
                enabled = characters.size >= 2,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("character_link_arc_button"),
            ) {
                Icon(Icons.Outlined.AddLink, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.char_link_arc_fmt, edges.size))
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .background(MaterialTheme.colorScheme.background)
                .onSizeChanged { if (it.width > 0 && it.height > 0) canvasSize = it }
                .testTag("character_web_canvas"),
        ) {
            val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 44f
                var gx = step / 2f
                while (gx < size.width) {
                    var gy = step / 2f
                    while (gy < size.height) {
                        drawCircle(gridColor, 1.5f, Offset(gx, gy))
                        gy += step
                    }
                    gx += step
                }

                val byId = characters.associateBy { it.id }
                edges.forEachIndexed { idx, edge ->
                    val from = byId[edge.fromCharacterId] ?: return@forEachIndexed
                    val to = byId[edge.toCharacterId] ?: return@forEachIndexed
                    val start = Offset(from.xFraction * size.width, from.yFraction * size.height)
                    val end = Offset(to.xFraction * size.width, to.yFraction * size.height)
                    val mid = Offset((start.x + end.x) / 2f, (start.y + end.y) / 2f)
                    val dx = end.x - start.x
                    val dy = end.y - start.y
                    val curveSign = if (idx % 2 == 0) 1f else -1f
                    val ctrl = Offset(mid.x - dy * 0.14f * curveSign, mid.y + dx * 0.14f * curveSign)
                    val color = relationColors[edge.relationType] ?: Color.Gray

                    val path = Path().apply {
                        moveTo(start.x, start.y)
                        quadraticTo(ctrl.x, ctrl.y, end.x, end.y)
                    }
                    drawPath(
                        path = path,
                        color = color,
                        style = Stroke(width = 4f, cap = StrokeCap.Round),
                    )

                    val angle = atan2((end.y - ctrl.y).toDouble(), (end.x - ctrl.x).toDouble())
                    val arrowPoint = Offset(
                        x = end.x - (28f * cos(angle)).toFloat(),
                        y = end.y - (28f * sin(angle)).toFloat(),
                    )
                    val wingLen = 14f
                    val leftWing = Offset(
                        x = arrowPoint.x - (wingLen * cos(angle - 0.5)).toFloat(),
                        y = arrowPoint.y - (wingLen * sin(angle - 0.5)).toFloat(),
                    )
                    val rightWing = Offset(
                        x = arrowPoint.x - (wingLen * cos(angle + 0.5)).toFloat(),
                        y = arrowPoint.y - (wingLen * sin(angle + 0.5)).toFloat(),
                    )
                    drawLine(color, arrowPoint, leftWing, strokeWidth = 4f, cap = StrokeCap.Round)
                    drawLine(color, arrowPoint, rightWing, strokeWidth = 4f, cap = StrokeCap.Round)
                }
            }

            characters.forEach { node ->
                var dragOffset by remember(node.id, node.xFraction, node.yFraction) {
                    mutableStateOf(
                        Offset(
                            x = node.xFraction * canvasSize.width,
                            y = node.yFraction * canvasSize.height,
                        ),
                    )
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (dragOffset.x - 56f).roundToInt().coerceIn(8, (canvasSize.width - 140).coerceAtLeast(8)),
                                y = (dragOffset.y - 28f).roundToInt().coerceIn(8, (canvasSize.height - 72).coerceAtLeast(8)),
                            )
                        }
                        .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
                        .pointerInput(node.id, canvasSize) {
                            detectDragGestures(
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    dragOffset = Offset(
                                        x = (dragOffset.x + dragAmount.x).coerceIn(48f, (canvasSize.width - 48).toFloat()),
                                        y = (dragOffset.y + dragAmount.y).coerceIn(32f, (canvasSize.height - 32).toFloat()),
                                    )
                                },
                                onDragEnd = {
                                    val nx = (dragOffset.x / canvasSize.width.coerceAtLeast(1)).coerceIn(0.08f, 0.92f)
                                    val ny = (dragOffset.y / canvasSize.height.coerceAtLeast(1)).coerceIn(0.08f, 0.92f)
                                    onMoveCharacter(node, nx, ny)
                                },
                            )
                        }
                        .clickable { editingCharacter = node }
                        .testTag("character_node_${node.id}"),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = node.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                        Text(
                            text = node.role.displayLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CharacterRelationType.entries.forEach { rel ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(relationColors[rel] ?: MaterialTheme.colorScheme.primary),
                    )
                    Text(rel.displayLabel, style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        val charById = characters.associateBy { it.id }
        val unknownChar = stringResource(R.string.char_unknown)
        val defaultThread = stringResource(R.string.char_default_thread)
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (edges.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.char_no_edges),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                items(edges, key = { it.id }) { edge ->
                    val fromName = charById[edge.fromCharacterId]?.name ?: unknownChar
                    val toName = charById[edge.toCharacterId]?.name ?: unknownChar
                    val edgeColor = relationColors[edge.relationType] ?: MaterialTheme.colorScheme.primary
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("character_edge_item_${edge.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(edgeColor),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "$fromName -> $toName (${edge.relationType.displayLabel})",
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = edge.tensionNote.ifBlank { defaultThread },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(onClick = { onDeleteEdge(edge.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = stringResource(R.string.cd_remove_arc))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddCharacterDialog || editingCharacter != null) {
        CharacterDialog(
            initial = editingCharacter,
            onDismiss = {
                showAddCharacterDialog = false
                editingCharacter = null
            },
            onSave = { name, role, arc ->
                val target = editingCharacter
                if (target == null) {
                    onAddCharacter(name, role, arc)
                } else {
                    onUpdateCharacter(target.copy(name = name, role = role, arcSummary = arc))
                }
                showAddCharacterDialog = false
                editingCharacter = null
            },
            onDelete = editingCharacter?.let { target ->
                {
                    onDeleteCharacter(target.id)
                    editingCharacter = null
                }
            },
        )
    }

    if (showAddEdgeDialog && characters.size >= 2) {
        LinkEdgeDialog(
            characters = characters,
            onDismiss = { showAddEdgeDialog = false },
            onSave = { fromId, toId, relationType, note ->
                onAddEdge(fromId, toId, relationType, note)
                showAddEdgeDialog = false
            },
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun CharacterDialog(
    initial: CharacterNode?,
    onDismiss: () -> Unit,
    onSave: (String, CharacterRole, String) -> Unit,
    onDelete: (() -> Unit)?,
) {
    var name by remember(initial) { mutableStateOf(initial?.name ?: "") }
    var role by remember(initial) { mutableStateOf(initial?.role ?: CharacterRole.ALLY) }
    var arc by remember(initial) { mutableStateOf(initial?.arcSummary ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = {
            Text(
                if (initial == null) {
                    stringResource(R.string.char_dialog_add_title)
                } else {
                    stringResource(R.string.char_dialog_edit_title)
                },
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.char_field_name)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("character_name_input"),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    CharacterRole.entries.forEach { candidate ->
                        FilterChip(
                            selected = role == candidate,
                            onClick = { role = candidate },
                            label = { Text(candidate.displayLabel) },
                        )
                    }
                }
                OutlinedTextField(
                    value = arc,
                    onValueChange = { arc = it },
                    label = { Text(stringResource(R.string.char_field_arc)) },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("character_arc_input"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onSave(name, role, arc) },
                enabled = name.isNotBlank(),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("character_save_button"),
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (onDelete != null) {
                    TextButton(onClick = onDelete, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        },
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun LinkEdgeDialog(
    characters: List<CharacterNode>,
    onDismiss: () -> Unit,
    onSave: (String, String, CharacterRelationType, String) -> Unit,
) {
    var fromId by remember { mutableStateOf(characters.first().id) }
    var toId by remember { mutableStateOf(characters.getOrNull(1)?.id ?: characters.first().id) }
    var relation by remember { mutableStateOf(CharacterRelationType.RIVAL) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.edge_dialog_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.edge_field_from), style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    characters.forEach { ch ->
                        FilterChip(
                            selected = fromId == ch.id,
                            onClick = { fromId = ch.id },
                            label = { Text(ch.name) },
                        )
                    }
                }
                Text(stringResource(R.string.edge_field_to), style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    characters.forEach { ch ->
                        FilterChip(
                            selected = toId == ch.id,
                            onClick = { toId = ch.id },
                            label = { Text(ch.name) },
                        )
                    }
                }
                Text(stringResource(R.string.edge_field_type), style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    CharacterRelationType.entries.forEach { type ->
                        FilterChip(
                            selected = relation == type,
                            onClick = { relation = type },
                            label = { Text(type.displayLabel) },
                        )
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(stringResource(R.string.edge_field_tension)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edge_note_input"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(fromId, toId, relation, note) },
                enabled = fromId != toId,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("edge_save_button"),
            ) {
                Text(stringResource(R.string.edge_action_link))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
