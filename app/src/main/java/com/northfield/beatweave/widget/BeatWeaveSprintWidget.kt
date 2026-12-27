package com.northfield.beatweave.widget

import android.content.Context
import android.content.Intent
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.beatweave.MainActivity
import com.northfield.beatweave.R
import com.northfield.beatweave.data.local.BeatWeaveDatabase
import com.northfield.beatweave.data.local.BeatWeavePreferences
import com.northfield.beatweave.domain.BeatPacingEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate

data class SprintWidgetSnapshot(
    val novelTitle: String,
    val nextBeatTitle: String,
    val nextBeatMeta: String,
    val streakDays: Int,
    val totalWords: Int,
)

class BeatWeaveSprintWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = loadSnapshot(context)
        val sprintIntent = Intent(context, MainActivity::class.java).apply {
            action = MainActivity.ACTION_START_SPRINT_15
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val nextLine = context.getString(R.string.widget_next_fmt, snapshot.nextBeatTitle)
        val ctaLine = context.getString(R.string.widget_start_sprint_fmt, snapshot.streakDays)

        provideContent {
            GlanceTheme {
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(ColorProvider(androidx.compose.ui.graphics.Color(0xFFFAF6EE)))
                        .padding(14.dp)
                        .cornerRadius(16.dp)
                        .clickable(actionStartActivity(sprintIntent)),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.Horizontal.Start,
                        verticalAlignment = Alignment.Vertical.CenterVertically,
                    ) {
                        Text(
                            text = snapshot.novelTitle,
                            style = TextStyle(
                                color = ColorProvider(androidx.compose.ui.graphics.Color(0xFF9E3B24)),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                        )
                    }
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    Text(
                        text = nextLine,
                        style = TextStyle(
                            color = ColorProvider(androidx.compose.ui.graphics.Color(0xFF1E1A16)),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        maxLines = 1,
                    )
                    Text(
                        text = snapshot.nextBeatMeta,
                        style = TextStyle(
                            color = ColorProvider(androidx.compose.ui.graphics.Color(0xFF574E45)),
                            fontSize = 11.sp,
                        ),
                        maxLines = 1,
                    )
                    Spacer(modifier = GlanceModifier.height(8.dp))
                    Row(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .background(ColorProvider(androidx.compose.ui.graphics.Color(0xFF2F6B5E)))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .cornerRadius(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = ctaLine,
                            style = TextStyle(
                                color = ColorProvider(androidx.compose.ui.graphics.Color(0xFFFFFFFF)),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }

    private suspend fun loadSnapshot(context: Context): SprintWidgetSnapshot = withContext(Dispatchers.IO) {
        runCatching {
            val db = BeatWeaveDatabase.getInstance(context).beatWeaveDao()
            val prefs = BeatWeavePreferences(context).getSnapshot()
            val novels = db.getAllNovels().map { it.toDomain() }
            val active = novels.firstOrNull { it.id == prefs.activeNovelId } ?: novels.firstOrNull()
            if (active == null) {
                SprintWidgetSnapshot(
                    novelTitle = context.getString(R.string.studio_default_title),
                    nextBeatTitle = context.getString(R.string.widget_open_corkboard),
                    nextBeatMeta = context.getString(R.string.widget_tap_first_beat),
                    streakDays = 0,
                    totalWords = 0,
                )
            } else {
                val beats = db.getBeatsForNovel(active.id).map { it.toDomain() }
                val sprints = db.getAllSprints().filter { it.novelId == active.id }.map { it.toDomain() }
                val summary = BeatPacingEngine.computePacingSummary(
                    novel = active,
                    beats = beats,
                    sprints = sprints,
                    todayEpochDay = LocalDate.now().toEpochDay(),
                )
                val next = summary.nextUncompletedBeat
                SprintWidgetSnapshot(
                    novelTitle = active.title,
                    nextBeatTitle = next?.title ?: context.getString(R.string.widget_all_drafted),
                    nextBeatMeta = if (next != null) {
                        context.getString(
                            R.string.widget_meta_beat_fmt,
                            next.beatName,
                            next.targetPercent,
                            summary.totalWords,
                        )
                    } else {
                        context.getString(R.string.widget_meta_words_fmt, summary.totalWords)
                    },
                    streakDays = summary.currentStreakDays,
                    totalWords = summary.totalWords,
                )
            }
        }.getOrElse {
            SprintWidgetSnapshot(
                novelTitle = context.getString(R.string.studio_default_title),
                nextBeatTitle = context.getString(R.string.widget_default_title),
                nextBeatMeta = context.getString(R.string.widget_tap_launch),
                streakDays = 0,
                totalWords = 0,
            )
        }
    }

    companion object {
        suspend fun refreshAll(context: Context) {
            runCatching {
                val manager = GlanceAppWidgetManager(context)
                val ids = manager.getGlanceIds(BeatWeaveSprintWidget::class.java)
                ids.forEach { id ->
                    BeatWeaveSprintWidget().update(context, id)
                }
            }
        }
    }
}
