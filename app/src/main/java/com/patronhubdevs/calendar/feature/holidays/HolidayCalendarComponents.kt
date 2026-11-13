package com.patronhubdevs.calendar.feature.holidays

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.patronhubdevs.calendar.R
import com.patronhubdevs.calendar.domain.holidays.Holiday
import com.patronhubdevs.calendar.domain.holidays.HolidayClassifier
import com.patronhubdevs.calendar.domain.holidays.HolidayDisplayCategory
import com.patronhubdevs.calendar.domain.holidays.VerificationStatus
import com.patronhubdevs.calendar.domain.holidays.nameFor
import java.util.Locale

@Composable
fun HolidayDisplayCategory.label(): String = stringResource(
    when (this) {
        HolidayDisplayCategory.REGULAR_HOLIDAY -> R.string.hcat_regular
        HolidayDisplayCategory.SPECIAL_NON_WORKING -> R.string.hcat_special_non_working
        HolidayDisplayCategory.SPECIAL_WORKING -> R.string.hcat_special_working
        HolidayDisplayCategory.EID_AL_FITR -> R.string.hcat_eid_fitr
        HolidayDisplayCategory.EID_AL_ADHA -> R.string.hcat_eid_adha
        HolidayDisplayCategory.LOCAL_HOLIDAY -> R.string.hcat_local
        HolidayDisplayCategory.PROVISIONAL_HOLIDAY -> R.string.hcat_provisional
    },
)

/**
 * Marker colour per display category. Shape/fill differ as well so colour is never the only cue:
 * filled bar = a day off, hollow bar = NOT a day off (special working day) or not yet confirmed.
 */
@Composable
fun HolidayDisplayCategory.markerColor(): Color = when (this) {
    HolidayDisplayCategory.REGULAR_HOLIDAY -> MaterialTheme.colorScheme.error
    HolidayDisplayCategory.SPECIAL_NON_WORKING -> MaterialTheme.colorScheme.tertiary
    HolidayDisplayCategory.EID_AL_FITR, HolidayDisplayCategory.EID_AL_ADHA -> Color(0xFF2E7D32)
    HolidayDisplayCategory.LOCAL_HOLIDAY -> MaterialTheme.colorScheme.secondary
    HolidayDisplayCategory.SPECIAL_WORKING -> MaterialTheme.colorScheme.outline
    HolidayDisplayCategory.PROVISIONAL_HOLIDAY -> MaterialTheme.colorScheme.error
}

private fun HolidayDisplayCategory.isHollow() =
    this == HolidayDisplayCategory.SPECIAL_WORKING || this == HolidayDisplayCategory.PROVISIONAL_HOLIDAY

/** Short bar under the date number; one per category present (max 3), so several holidays stay visible. */
@Composable
fun HolidayBars(holidays: List<Holiday>, modifier: Modifier = Modifier) {
    val categories = holidays.map(HolidayClassifier::displayCategory).distinct().take(3)
    Row(modifier.padding(top = 2.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        categories.forEach { c ->
            val color = c.markerColor()
            Box(
                Modifier
                    .width(10.dp).height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .then(if (c.isHollow()) Modifier.border(BorderStroke(1.dp, color), RoundedCornerShape(2.dp)) else Modifier.background(color)),
            )
        }
    }
}

/** Holiday title chip for tall cells and the week/day all-day strip. */
@Composable
fun HolidayChip(h: Holiday, language: String, modifier: Modifier = Modifier) {
    val c = HolidayClassifier.displayCategory(h)
    val color = c.markerColor()
    val shape = RoundedCornerShape(4.dp)
    Text(
        text = h.nameFor(language),
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .then(if (c.isHollow()) Modifier.border(BorderStroke(1.dp, color), shape) else Modifier.background(color.copy(alpha = 0.18f)))
            .padding(horizontal = 4.dp, vertical = 1.dp),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

/** Row in the selected-day list. Official records only; tapping opens the source-backed detail screen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HolidayListItem(h: Holiday, language: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = HolidayClassifier.displayCategory(h)
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(Modifier.width(6.dp).fillMaxHeight().background(c.markerColor().copy(alpha = if (c.isHollow()) 0.45f else 1f)))
            Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Text(h.nameFor(language), style = MaterialTheme.typography.titleSmall)
                Text(c.label(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (!HolidayClassifier.isNonWorking(h)) {
                    Text(stringResource(R.string.working_day_note), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (h.status == VerificationStatus.PENDING_VERIFICATION) {
                    Text(stringResource(R.string.not_yet_confirmed), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun HolidayFilterRow(visible: Set<HolidayDisplayCategory>, onToggle: (HolidayDisplayCategory) -> Unit, modifier: Modifier = Modifier) {
    LazyRow(modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(HolidayDisplayCategory.entries.toList()) { c ->
            FilterChip(selected = c in visible, onClick = { onToggle(c) }, label = { Text(c.label()) })
        }
    }
}

fun currentLanguage(): String = Locale.getDefault().language
