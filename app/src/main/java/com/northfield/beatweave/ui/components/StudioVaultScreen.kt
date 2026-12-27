package com.northfield.beatweave.ui.components

import android.app.Activity
import android.content.Intent
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import com.northfield.beatweave.BuildConfig
import com.northfield.beatweave.R
import com.northfield.beatweave.data.local.BeatWeaveSettings
import com.northfield.beatweave.data.local.ThemeModePreference
import com.northfield.beatweave.data.remote.CloudAccountState
import com.northfield.beatweave.domain.*
import com.northfield.beatweave.ui.theme.TabularMetricStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudioVaultPane(
    novels: List<NovelProject>,
    activeNovel: NovelProject?,
    snapshots: List<ProjectSnapshot>,
    settings: BeatWeaveSettings,
    effectiveTier: AppTier,
    cloudAccount: CloudAccountState,
    isAuditing: Boolean,
    auditReport: ContinuityAuditReport?,
    onRunContinuityAudit: () -> Unit,
    onImportCardPhoto: (android.graphics.Bitmap) -> Unit,
    onSelectNovel: (String) -> Unit,
    onOpenCreateNovel: () -> Unit,
    onDeleteNovel: (String) -> Unit,
    onCreateSnapshot: (String) -> Unit,
    onRestoreSnapshot: (ProjectSnapshot) -> Unit,
    onSignInGoogle: (Activity) -> Unit,
    onSignOutGoogle: () -> Unit,
    onSyncCloudNow: () -> Unit,
    onSetThemeMode: (ThemeModePreference) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetProPreview: (Boolean) -> Unit,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()
    var novelToDelete by remember { mutableStateOf<NovelProject?>(null) }
    var snapshotLabel by remember { mutableStateOf("") }
    val defaultCheckpoint = stringResource(R.string.vault_checkpoint_default)

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val bitmap = withContext(Dispatchers.IO) {
                    runCatching {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                            val source = ImageDecoder.createSource(context.contentResolver, uri)
                            ImageDecoder.decodeBitmap(source)
                        } else {
                            @Suppress("DEPRECATION")
                            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                        }
                    }.getOrNull()
                }
                if (bitmap != null) {
                    onImportCardPhoto(bitmap)
                }
            }
        }
    }

    if (novelToDelete != null) {
        val target = novelToDelete!!
        AlertDialog(
            onDismissRequest = { novelToDelete = null },
            title = { Text(stringResource(R.string.vault_delete_novel_title)) },
            text = { Text(stringResource(R.string.vault_delete_novel_body_fmt, target.title)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteNovel(target.id)
                        novelToDelete = null
                    },
                ) {
                    Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { novelToDelete = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        VaultCard(title = stringResource(R.string.vault_ai_title)) {
            Text(
                text = stringResource(R.string.vault_ai_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onRunContinuityAudit,
                    enabled = !isAuditing,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("vault_run_audit_button"),
                ) {
                    if (isAuditing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    } else {
                        Icon(Icons.Outlined.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (isAuditing) {
                            stringResource(R.string.vault_ai_running)
                        } else {
                            stringResource(R.string.vault_ai_run)
                        },
                    )
                }

                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    enabled = !isAuditing,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("vault_photo_ocr_button"),
                ) {
                    Icon(Icons.Outlined.DocumentScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.vault_ai_scan_card))
                }
            }

            if (auditReport != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.vault_ai_score_fmt, auditReport.overallScore),
                                style = MaterialTheme.typography.titleMedium.merge(TabularMetricStyle),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.testTag("vault_audit_score"),
                            )
                            Text(
                                text = auditReport.source,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(auditReport.summary, style = MaterialTheme.typography.bodySmall)
                        auditReport.findings.forEach { finding ->
                            val badgeColor = when (finding.severity) {
                                AuditSeverity.CRITICAL -> MaterialTheme.colorScheme.errorContainer
                                AuditSeverity.WARNING -> MaterialTheme.colorScheme.tertiaryContainer
                                AuditSeverity.STRENGTH -> MaterialTheme.colorScheme.secondaryContainer
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = badgeColor,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "${finding.severity.name}: ${finding.title}",
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                    Text(
                                        text = finding.detail,
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        VaultCard(title = stringResource(R.string.vault_projects_title)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.vault_active_projects_fmt, novels.size),
                    style = MaterialTheme.typography.labelMedium.merge(TabularMetricStyle),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                    onClick = onOpenCreateNovel,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("vault_new_novel_button"),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.vault_new_project))
                }
            }

            novels.forEach { novel ->
                val isSelected = novel.id == activeNovel?.id
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = novel.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${novel.genre} · ${novel.templateType.displayName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (!isSelected) {
                            TextButton(
                                onClick = { onSelectNovel(novel.id) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(stringResource(R.string.vault_open))
                            }
                        } else {
                            Text(
                                text = stringResource(R.string.vault_active_badge),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp),
                            )
                        }
                        if (novels.size > 1) {
                            IconButton(onClick = { novelToDelete = novel }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = stringResource(R.string.cd_delete_novel))
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(stringResource(R.string.vault_snapshots_title), style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = snapshotLabel,
                    onValueChange = { snapshotLabel = it },
                    label = { Text(stringResource(R.string.vault_checkpoint_label)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = {
                        onCreateSnapshot(snapshotLabel.ifBlank { defaultCheckpoint })
                        snapshotLabel = ""
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("vault_create_snapshot_button"),
                ) {
                    Text(stringResource(R.string.action_save))
                }
            }

            snapshots.take(4).forEach { snap ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${snap.label} (${snap.totalWords}w · ${snap.beatCount} beats)",
                        style = MaterialTheme.typography.bodySmall.merge(TabularMetricStyle),
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = { onRestoreSnapshot(snap) }) {
                        Text(stringResource(R.string.vault_restore))
                    }
                }
            }
        }

        VaultCard(title = stringResource(R.string.vault_cloud_title)) {
            Text(
                text = if (cloudAccount.isSignedIn) {
                    stringResource(
                        R.string.vault_cloud_signed_in_fmt,
                        cloudAccount.userEmail
                            ?: cloudAccount.userDisplayName
                            ?: stringResource(R.string.vault_cloud_author_fallback),
                    )
                } else {
                    stringResource(R.string.vault_cloud_offline_desc)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            cloudAccount.statusMessage?.let { msg ->
                Text(msg, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (!cloudAccount.isSignedIn) {
                    OutlinedButton(
                        onClick = { if (activity != null) onSignInGoogle(activity) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Outlined.CloudQueue, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.vault_cloud_sign_in))
                    }
                } else {
                    Button(
                        onClick = onSyncCloudNow,
                        enabled = !cloudAccount.isSyncing,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(
                            if (cloudAccount.isSyncing) {
                                stringResource(R.string.vault_cloud_syncing)
                            } else {
                                stringResource(R.string.vault_cloud_sync_now)
                            },
                        )
                    }
                    OutlinedButton(
                        onClick = onSignOutGoogle,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.vault_cloud_sign_out))
                    }
                }
            }
        }

        VaultCard(title = stringResource(R.string.vault_prefs_title)) {
            Text(stringResource(R.string.vault_theme_mode), style = MaterialTheme.typography.labelMedium)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ThemeModePreference.entries.forEach { mode ->
                    FilterChip(
                        selected = settings.themeMode == mode,
                        onClick = { onSetThemeMode(mode) },
                        label = { Text(mode.name.lowercase().replaceFirstChar(Char::uppercase)) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.vault_dynamic_color_title), style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = stringResource(R.string.vault_dynamic_color_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = settings.useDynamicColor,
                    onCheckedChange = onSetDynamicColor,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.vault_pro_preview_title), style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = stringResource(R.string.vault_current_tier_fmt, effectiveTier.name),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = settings.proPreviewEnabled,
                    onCheckedChange = onSetProPreview,
                    modifier = Modifier.testTag("vault_pro_preview_switch"),
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onOpenPaywall,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("vault_upgrade_pro_button"),
                ) {
                    Text(
                        if (effectiveTier == AppTier.PRO) {
                            stringResource(R.string.vault_manage_pro)
                        } else {
                            stringResource(R.string.vault_upgrade_pro)
                        },
                    )
                }
                OutlinedButton(
                    onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.PRIVACY_POLICY_URL)),
                            )
                        }
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.vault_privacy_policy))
                }
            }
        }
    }
}

@Composable
private fun VaultCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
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
            content = {
                Text(title, style = MaterialTheme.typography.headlineSmall)
                content()
            },
        )
    }
}

@Composable
fun CreateNovelDialog(
    effectiveTier: AppTier,
    onDismiss: () -> Unit,
    onCreate: (String, String, String, Int, BeatTemplateType) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var logline by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf("Thriller") }
    var targetWordsText by remember { mutableStateOf("80000") }
    var template by remember { mutableStateOf(BeatTemplateType.SAVE_THE_CAT_15) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.novel_dialog_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.novel_field_title)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = genre,
                    onValueChange = { genre = it },
                    label = { Text(stringResource(R.string.novel_field_genre)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = targetWordsText,
                    onValueChange = { targetWordsText = it.filter(Char::isDigit).take(6) },
                    label = { Text(stringResource(R.string.novel_field_target_words)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = logline,
                    onValueChange = { logline = it },
                    label = { Text(stringResource(R.string.novel_field_logline)) },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(stringResource(R.string.novel_field_template), style = MaterialTheme.typography.labelMedium)
                BeatTemplateType.entries.forEach { candidate ->
                    val locked = candidate.isProOnly && effectiveTier != AppTier.PRO
                    FilterChip(
                        selected = template == candidate,
                        onClick = { template = candidate },
                        label = {
                            Text(
                                if (locked) {
                                    stringResource(R.string.novel_template_pro_fmt, candidate.displayName)
                                } else {
                                    candidate.displayName
                                },
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onCreate(
                            title,
                            logline,
                            genre,
                            (targetWordsText.toIntOrNull() ?: 80000).coerceIn(5000, 300000),
                            template,
                        )
                    }
                },
                enabled = title.isNotBlank(),
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.novel_action_create))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
