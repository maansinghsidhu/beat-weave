package com.northfield.beatweave.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.beatweave.R
import com.northfield.beatweave.domain.*
import com.northfield.beatweave.ui.SprintTimerState
import com.northfield.beatweave.ui.theme.TabularMetricStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordSprintStudioPane(
    novel: NovelProject?,
    beats: List<BeatCard>,
    sprints: List<WordSprintSession>,
    pacing: PacingSummary?,
    timerState: SprintTimerState,
    effectiveTier: AppTier,
    onSelectDuration: (Int) -> Unit,
    onSelectBeat: (String) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onDraftTextChange: (String) -> Unit,
    onQuickWordsChange: (String) -> Unit,
    onToggleMarkBeatDone: (Boolean) -> Unit,
    onLogSprint: () -> Unit,
    onExportMarkdown: () -> Unit,
    onExportFountain: () -> Unit,
    onExportCsv: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: (String) -> Unit,
    onExportPdf: () -> Unit,
    onExportScrivenerZip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val raw = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        val bytes = stream.readBytes()
                        if (bytes.size > ExportCodec.MAX_IMPORT_BYTES) {
                            return@withContext ""
                        }
                        bytes.toString(Charsets.UTF_8)
                    }.orEmpty()
                }
                if (raw.isNotBlank()) {
                    onImportJson(raw)
                }
            }
        }
    }

    val mins = timerState.remainingSeconds / 60
    val secs = timerState.remainingSeconds % 60
    val formattedClock = "%02d:%02d".format(mins, secs)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sprint_streak_badge"),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.sprint_streak_title_fmt, pacing?.currentStreakDays ?: 0),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    Text(
                        text = stringResource(
                            R.string.sprint_velocity_fmt,
                            pacing?.averageWpm ?: 0,
                            sprints.size,
                        ),
                        style = MaterialTheme.typography.labelMedium.merge(TabularMetricStyle),
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
                Icon(
                    imageVector = Icons.Outlined.LocalFireDepartment,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.sprint_card_title),
                    style = MaterialTheme.typography.headlineSmall,
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(15, 30, 45).forEach { duration ->
                        FilterChip(
                            selected = timerState.selectedDurationMinutes == duration,
                            onClick = { onSelectDuration(duration) },
                            label = { Text(stringResource(R.string.sprint_duration_chip_fmt, duration)) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("sprint_duration_$duration"),
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(14.dp))
                        .padding(vertical = 18.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = formattedClock,
                        style = MaterialTheme.typography.displaySmall.merge(TabularMetricStyle),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("sprint_timer_display"),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = onToggleTimer,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("sprint_start_pause_button"),
                    ) {
                        Icon(
                            imageVector = if (timerState.isRunning) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                            contentDescription = null,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (timerState.isRunning) {
                                stringResource(R.string.sprint_pause)
                            } else {
                                stringResource(R.string.sprint_start)
                            },
                        )
                    }
                    OutlinedButton(
                        onClick = onResetTimer,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("sprint_reset_button"),
                    ) {
                        Icon(Icons.Outlined.Replay, contentDescription = stringResource(R.string.cd_reset_sprint))
                    }
                }

                if (beats.isNotEmpty()) {
                    Text(stringResource(R.string.sprint_target_beat), style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        beats.forEach { beat ->
                            FilterChip(
                                selected = timerState.selectedBeatId == beat.id,
                                onClick = { onSelectBeat(beat.id) },
                                label = {
                                    Text(
                                        text = "#${beat.orderIndex + 1} ${beat.title}",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                modifier = Modifier.heightIn(min = 48.dp),
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = timerState.draftText,
                    onValueChange = onDraftTextChange,
                    label = { Text(stringResource(R.string.sprint_scratchpad_label)) },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sprint_draft_input"),
                )

                OutlinedTextField(
                    value = timerState.quickLoggedWords,
                    onValueChange = onQuickWordsChange,
                    label = { Text(stringResource(R.string.sprint_external_words_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sprint_words_input"),
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Checkbox(
                        checked = timerState.markBeatDoneOnLog,
                        onCheckedChange = onToggleMarkBeatDone,
                    )
                    Text(stringResource(R.string.sprint_mark_done), style = MaterialTheme.typography.bodyMedium)
                }

                Button(
                    onClick = onLogSprint,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("sprint_log_button"),
                ) {
                    Icon(Icons.Outlined.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.sprint_log_button))
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(R.string.export_card_title),
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    text = stringResource(
                        R.string.export_card_subtitle_fmt,
                        novel?.title ?: stringResource(R.string.export_default_novel),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onExportMarkdown,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("export_markdown_button"),
                    ) {
                        Text(stringResource(R.string.export_markdown))
                    }
                    OutlinedButton(
                        onClick = onExportFountain,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("export_fountain_button"),
                    ) {
                        Text(stringResource(R.string.export_fountain))
                    }
                    OutlinedButton(
                        onClick = onExportCsv,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("export_csv_button"),
                    ) {
                        Text(stringResource(R.string.export_csv))
                    }
                    OutlinedButton(
                        onClick = onExportJson,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("export_json_button"),
                    ) {
                        Text(stringResource(R.string.export_json))
                    }
                    OutlinedButton(
                        onClick = { importLauncher.launch(arrayOf("application/json", "text/*")) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.import_json))
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                    text = if (effectiveTier == AppTier.PRO) {
                        stringResource(R.string.export_pro_header_unlocked)
                    } else {
                        stringResource(R.string.export_pro_header_locked)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = onExportPdf,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("export_pdf_button"),
                    ) {
                        Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.export_pdf))
                    }
                    Button(
                        onClick = onExportScrivenerZip,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("export_zip_button"),
                    ) {
                        Icon(Icons.Outlined.FolderZip, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.export_zip))
                    }
                }
            }
        }
    }
}
