package org.krakos01.count.UI

import androidx.compose.foundation.background
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.datetime.LocalDate
import org.krakos01.count.Model.Item
import org.krakos01.count.Utils.nowDateTime

internal fun calendarWeeks(year: Int): List<List<LocalDate?>> {
    val first = LocalDate(year, 1, 1)
    val last = LocalDate(year, 12, 31)
    val padding = first.dayOfWeek.ordinal
    return (List<LocalDate?>(padding) { null } +
        (first.toEpochDays()..last.toEpochDays()).map { LocalDate.fromEpochDays(it) })
        .chunked(7).map { it + List(7 - it.size) { null } }
}

@Suppress("UnusedBoxWithConstraintsScope")
@Composable
fun UsageHistoryDialog(item: Item, onClose: () -> Unit) {
    val today = nowDateTime().date
    var year by rememberSaveable(item.id) { mutableStateOf(today.year) }
    val usedDates = remember(item.usageDates) {
        item.usageDates.split(",").mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }.toSet()
    }
    val green = Color(0xFF2DA44E)
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Surface(shape = MaterialTheme.shapes.extraLarge, tonalElevation = 6.dp) {
            Column(Modifier.heightIn(max = 560.dp).verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Usage history", style = MaterialTheme.typography.headlineSmall)
                Text(item.name, style = MaterialTheme.typography.titleMedium)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = { year-- }, enabled = year > 1) { Text("‹") }
                    Text(year.toString(), style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = { year++ }, enabled = year < today.year) { Text("›") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Spacer(Modifier.height(20.dp))
                        listOf("Mon", "", "Wed", "", "Fri", "", "Sun").forEach {
                            Box(Modifier.height(16.dp), contentAlignment = Alignment.CenterStart) {
                                Text(it, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    BoxWithConstraints(Modifier.weight(1f)) {
                        val density = LocalDensity.current
                        val cellWidthPx = with(density) { 16.dp.roundToPx() }
                        val weekWidthPx = cellWidthPx + with(density) { 4.dp.roundToPx() }
                        val viewportWidthPx = with(density) { maxWidth.roundToPx() }
                        val precedingWeeks = (viewportWidthPx + weekWidthPx - 1) / weekWidthPx
                        val weeks = remember(year, today, precedingWeeks) {
                            val yearWeeks = calendarWeeks(year)
                            if (year != today.year) yearWeeks else {
                                // Include adjacent years so January and December keep the same framing.
                                val firstMonday = LocalDate(year, 1, 1).toEpochDays() -
                                    LocalDate(year, 1, 1).dayOfWeek.ordinal
                                val start = firstMonday - precedingWeeks * 7
                                val end = firstMonday + (yearWeeks.size + 2) * 7 - 1
                                (start..end).map { LocalDate.fromEpochDays(it) }.chunked(7)
                            }
                        }
                        val currentWeek = weeks.indexOfFirst { today in it }
                        val initialOffset = if (currentWeek >= 0) {
                            // The right edge ends at the second future week.
                            ((currentWeek + 2) * weekWidthPx + cellWidthPx - viewportWidthPx)
                                .coerceAtLeast(0)
                        } else 0
                        key(year, viewportWidthPx) {
                            val calendarScroll = rememberScrollState(initial = initialOffset)
                            Row(Modifier.horizontalScroll(calendarScroll),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                weeks.forEach { week ->
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(Modifier.size(16.dp)) {
                                            week.firstOrNull { it?.dayOfMonth == 1 }?.let {
                                                Text(it.monthNumber.toString(), style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                        week.forEach { date ->
                                            val used = date in usedDates
                                            Box(Modifier.size(16.dp).background(
                                                when {
                                                    date == null -> Color.Transparent
                                                    used -> green
                                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                                }, CircleShape
                                            ).semantics {
                                                if (date != null) contentDescription = "$date: ${if (used) "Used" else "No recorded use"}"
                                            })
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Text("${usedDates.count { it.year == year }} days used · Green = used",
                    style = MaterialTheme.typography.bodySmall)
                Text("Swipe horizontally to see the whole year. History is recorded from now on.",
                    style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = onClose, modifier = Modifier.align(Alignment.End)) { Text("Close") }
            }
        }
    }
}
