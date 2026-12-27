package com.northfield.beatweave.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.beatweave.R
import com.northfield.beatweave.domain.AppTier
import com.northfield.beatweave.domain.NovelProject
import com.northfield.beatweave.domain.PacingSummary
import com.northfield.beatweave.ui.StudioLens
import com.northfield.beatweave.ui.theme.TabularMetricStyle

@Composable
fun StudioHeaderBar(
    novel: NovelProject?,
    pacing: PacingSummary?,
    tier: AppTier,
    onOpenVault: () -> Unit,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(role = Role.Button, onClick = onOpenVault)
                        .padding(vertical = 2.dp),
                ) {
                    Text(
                        text = novel?.title ?: stringResource(R.string.studio_default_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("top_novel_title"),
                    )
                    Text(
                        text = if (pacing != null) {
                            stringResource(
                                R.string.studio_pacing_summary_fmt,
                                pacing.totalWords,
                                pacing.targetTotalWords,
                                pacing.completionPercent,
                                pacing.currentStreakDays,
                            )
                        } else {
                            stringResource(R.string.studio_offline_subtitle)
                        },
                        style = MaterialTheme.typography.labelMedium.merge(TabularMetricStyle),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("top_pacing_summary"),
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                AssistChip(
                    onClick = onOpenPaywall,
                    label = {
                        Text(
                            text = if (tier == AppTier.PRO) {
                                stringResource(R.string.tier_pro_badge)
                            } else {
                                stringResource(R.string.tier_free_badge)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = if (tier == AppTier.PRO) Icons.Outlined.Verified else Icons.Outlined.AutoAwesome,
                            contentDescription = stringResource(R.string.cd_subscription_tier),
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = if (tier == AppTier.PRO) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        },
                        labelColor = if (tier == AppTier.PRO) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        },
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("top_pro_badge"),
                )
            }

            if (pacing != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    pacing.actMetrics.forEach { metric ->
                        val ratio = if (metric.targetWords > 0) {
                            (metric.actualWords.toFloat() / metric.targetWords.toFloat()).coerceIn(0f, 1f)
                        } else {
                            0f
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(ratio)
                                        .fillMaxHeight()
                                        .background(MaterialTheme.colorScheme.primary),
                                )
                            }
                            Text(
                                text = "${metric.act.name.replace("ACT_", "A")} ${metric.actualPercent}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StudioCommandDock(
    currentLens: StudioLens,
    onSelectLens: (StudioLens) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 6.dp,
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(26.dp),
                ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DockButton(
                    lens = StudioLens.CORKBOARD,
                    icon = Icons.Outlined.DashboardCustomize,
                    selected = currentLens == StudioLens.CORKBOARD,
                    tag = "lens_corkboard",
                    onClick = { onSelectLens(StudioLens.CORKBOARD) },
                    modifier = Modifier.weight(1f),
                )
                DockButton(
                    lens = StudioLens.CHARACTER_WEB,
                    icon = Icons.Outlined.Hub,
                    selected = currentLens == StudioLens.CHARACTER_WEB,
                    tag = "lens_character_web",
                    onClick = { onSelectLens(StudioLens.CHARACTER_WEB) },
                    modifier = Modifier.weight(1f),
                )
                DockButton(
                    lens = StudioLens.WORD_SPRINT,
                    icon = Icons.Outlined.Timer,
                    selected = currentLens == StudioLens.WORD_SPRINT,
                    tag = "lens_word_sprint",
                    onClick = { onSelectLens(StudioLens.WORD_SPRINT) },
                    modifier = Modifier.weight(1f),
                )
                DockButton(
                    lens = StudioLens.STUDIO_VAULT,
                    icon = Icons.Outlined.AutoFixHigh,
                    selected = currentLens == StudioLens.STUDIO_VAULT,
                    tag = "lens_studio_vault",
                    onClick = { onSelectLens(StudioLens.STUDIO_VAULT) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun DockButton(
    lens: StudioLens,
    icon: ImageVector,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val fgColor = if (selected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val label = stringResource(lens.labelRes)

    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 8.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = fgColor,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fgColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
