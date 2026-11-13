package com.patronhubdevs.calendar.widget.month

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalContext
import androidx.glance.action.Action
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.RowScope
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.material3.ColorProviders
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.patronhubdevs.calendar.MainActivity
import com.patronhubdevs.calendar.R
import com.patronhubdevs.calendar.core.datetime.TimeProvider
import com.patronhubdevs.calendar.core.designsystem.DarkColors
import com.patronhubdevs.calendar.core.designsystem.LightColors
import com.patronhubdevs.calendar.domain.events.EventDayMapper
import com.patronhubdevs.calendar.domain.events.EventRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.util.Locale

private val OffsetKey = intPreferencesKey("month_offset")

/** The date the stored offset was chosen on; a different date means the offset is stale. */
private val AnchorKey = stringPreferencesKey("offset_anchor_date")
private val DeltaKey = ActionParameters.Key<Int>("delta")

/** Same brand palette as the app, with automatic light/dark following the system. */
private val WidgetColors = ColorProviders(light = LightColors, dark = DarkColors)

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun eventRepository(): EventRepository
    fun timeProvider(): TimeProvider
}

/**
 * Mini month calendar. Reads only the local Room database (no network). Every refresh re-runs
 * [provideGlance], which rebuilds the model from today's date and the stored browse offset.
 */
class MonthWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val entry = EntryPointAccessors.fromApplication(context.applicationContext, WidgetEntryPoint::class.java)
        val timeProvider = entry.timeProvider()
        val today = timeProvider.today()
        val zone = timeProvider.zone()
        val firstDay = DayOfWeek.SUNDAY // matches the app default

        val prefs = getAppWidgetState(context, PreferencesGlanceStateDefinition, id)
        val offset = MonthWidgetModelFactory.effectiveOffset(prefs[AnchorKey], prefs[OffsetKey] ?: 0, today)
        if (prefs[AnchorKey] != today.toString()) {
            updateAppWidgetState(context, id) { it[OffsetKey] = 0; it[AnchorKey] = today.toString() }
        }
        val month = MonthWidgetModelFactory.monthFor(today, offset)
        val range = MonthWidgetModelFactory.gridRange(month, today, firstDay)

        val datesWithEvents = try {
            val events = entry.eventRepository().observeEventsInRange(range, zone).first()
            EventDayMapper.groupByDate(events, range, zone).keys
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emptySet() // show the grid without markers rather than a broken widget
        }

        val model = MonthWidgetModelFactory.build(month, today, firstDay, datesWithEvents, Locale.getDefault())
        provideContent {
            GlanceTheme(colors = WidgetColors) { MonthContent(model, offset) }
        }
    }
}

class MonthWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MonthWidget()

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        // Guarantees a refresh right after the next midnight even if the date broadcasts are not delivered.
        MidnightRefresh.schedule(context, androidx.work.ExistingWorkPolicy.REPLACE)
        when (intent.action) {
            Intent.ACTION_DATE_CHANGED, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED -> {
                val pending = goAsync()
                CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
                    try {
                        glanceAppWidget.updateAll(context.applicationContext)
                    } finally {
                        pending.finish()
                    }
                }
            }
        }
    }
}

class ChangeMonthAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val delta = parameters[DeltaKey] ?: 0
        val today = EntryPointAccessors.fromApplication(context.applicationContext, WidgetEntryPoint::class.java).timeProvider().today()
        updateAppWidgetState(context, glanceId) { prefs ->
            val base = MonthWidgetModelFactory.effectiveOffset(prefs[AnchorKey], prefs[OffsetKey] ?: 0, today)
            prefs[OffsetKey] = MonthWidgetModelFactory.clampOffset(base + delta)
            prefs[AnchorKey] = today.toString()
        }
        MonthWidget().update(context, glanceId)
    }
}

class ResetMonthAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        updateAppWidgetState(context, glanceId) { prefs -> prefs[OffsetKey] = 0 }
        MonthWidget().update(context, glanceId)
    }
}

@Composable
private fun MonthContent(model: MonthWidgetModel, offset: Int) {
    val context = LocalContext.current
    // Intent overload: the reified actionStartActivity<T>() is not available in the resolved Glance artifact.
    val openApp = actionStartActivity(Intent(context, MainActivity::class.java))
    // Browsing another month: the title jumps back to the current one. Otherwise it opens the app.
    val titleAction = if (offset != 0) actionRunCallback<ResetMonthAction>() else openApp
    val colors = GlanceTheme.colors

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(colors.widgetBackground)
            .cornerRadius(20.dp)
            .padding(8.dp),
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth().padding(bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NavButton("‹", context.getString(R.string.previous), actionRunCallback<ChangeMonthAction>(actionParametersOf(DeltaKey to -1)))
            Text(
                text = model.title,
                modifier = GlanceModifier.defaultWeight().clickable(titleAction),
                style = TextStyle(
                    color = colors.onSurface,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                ),
                maxLines = 1,
            )
            NavButton("›", context.getString(R.string.next), actionRunCallback<ChangeMonthAction>(actionParametersOf(DeltaKey to 1)))
        }

        Row(modifier = GlanceModifier.fillMaxWidth()) {
            model.weekdayLabels.forEach { label ->
                Text(
                    text = label,
                    modifier = GlanceModifier.defaultWeight(),
                    style = TextStyle(color = colors.onSurfaceVariant, fontSize = 10.sp, textAlign = TextAlign.Center),
                )
            }
        }

        model.weeks.forEach { week ->
            Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                week.forEach { day -> DayCell(day, openApp) }
            }
        }
    }
}

@Composable
private fun NavButton(symbol: String, description: String, action: Action) {
    Text(
        text = symbol,
        modifier = GlanceModifier
            .clickable(action)
            .padding(horizontal = 12.dp, vertical = 2.dp)
            .semantics { contentDescription = description },
        style = TextStyle(color = GlanceTheme.colors.primary, fontSize = 20.sp, fontWeight = FontWeight.Bold),
    )
}

@Composable
private fun RowScope.DayCell(day: WidgetDay, action: Action) {
    val colors = GlanceTheme.colors
    Box(
        modifier = GlanceModifier.defaultWeight().fillMaxHeight().clickable(action),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val circle = GlanceModifier.size(22.dp)
            Box(
                modifier = if (day.isToday) circle.background(colors.primary).cornerRadius(11.dp) else circle,
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = day.label,
                    style = TextStyle(
                        color = when {
                            day.isToday -> colors.onPrimary
                            day.isInMonth -> colors.onSurface
                            else -> colors.onSurfaceVariant
                        },
                        fontSize = 12.sp,
                        fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                    ),
                )
            }
            if (day.hasEvents) {
                Box(modifier = GlanceModifier.size(4.dp).background(colors.primary).cornerRadius(2.dp)) {}
            } else {
                Spacer(modifier = GlanceModifier.height(4.dp))
            }
        }
    }
}
