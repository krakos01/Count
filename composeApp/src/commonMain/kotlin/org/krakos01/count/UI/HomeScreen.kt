package org.krakos01.count.UI

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.datetime.LocalDateTime
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.krakos01.count.Model.Item
import org.krakos01.count.Utils.Hourglass
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@Preview
@Composable
fun ItemBoxPreview() {
    Surface {
        ItemBox(
            Item.SAMPLE_ITEM,
            false,
            10F,
            onItemClick = {},
            onItemHold = {},
            onDateCard = {},
        )
    }
}

@Preview
@Composable
fun ItemBoxPreviewNoDescription() {
    Surface {
        ItemBox(
            Item.SAMPLE_ITEM_NO_DESCRIPTION,
            false,
            10F,
            onItemClick = {},
            onItemHold = {},
            onDateCard = {},
        )
    }
}

@Preview
@Composable
fun HomeScreenPreview() {
    Surface(
        Modifier.background(Color.White)
    ) {
        HomeScreen(
            items = listOf(Item.SAMPLE_ITEM, Item.SAMPLE_ITEM),
            selectedItemsId = emptySet(),
            allGroups = setOf("A", "B"),
            activeFilters = emptyList<String>(),
            onItemClick = {},
            onItemHold = {},
            onChip = {},
            onDateCard = {}
        )
    }
}

@Composable
fun HomeScreen(
    items: List<Item>,
    selectedItemsId: Set<Int>,
    allGroups: Set<String>,
    activeFilters: List<String>?,
    onItemClick: (Int) -> Unit,
    onItemHold: (Int) -> Unit,
    onChip: (String) -> Unit,
    onDateCard: (String) -> Unit
) {
    var historyItem by rememberSaveable(stateSaver = listSaver<Item?, String>(
        save = { item ->
            item?.let { listOf(it.id.toString(), it.name, it.description.orEmpty(),
                it.count.toString(), it.dateOfLastChange.toString(), it.group.orEmpty(), it.usageDates) }
                ?: emptyList()
        },
        restore = { values ->
            if (values.isEmpty()) null else Item(
                id = values[0].toInt(), name = values[1], description = values[2],
                count = values[3].toFloat(), dateOfLastChange = LocalDateTime.parse(values[4]),
                group = values[5], usageDates = values[6]
            )
        }
    )) { mutableStateOf<Item?>(null) }
    historyItem?.let { selected ->
        UsageHistoryDialog(
            item = items.find { it.id == selected.id } ?: selected,
            onClose = { historyItem = null }
        )
    }
    Column {
        FilterChips(
            groups = allGroups,
            activeFilters = activeFilters,
            onClick = onChip
        )
        Items(
            items = items,
            selectedItemsIds = selectedItemsId,
            onItemClick = onItemClick,
            onItemHold = onItemHold,
            onDateCard = onDateCard,
            onHistoryCard = { historyItem = it }
        )
    }
}


@OptIn(ExperimentalTime::class)
@Composable
fun ItemBox(
    item: Item,
    isItemSelected: Boolean,
    thirdOfCount: Float,
    onItemClick: (Int) -> Unit,
    onItemHold: (Int) -> Unit,
    onDateCard: (String) -> Unit,
    onHistoryCard: (Item) -> Unit = {}
) {
    val gradientBrush = Brush.horizontalGradient(
        colors = listOf(MaterialTheme.colorScheme.onSurface, Color(0xFF0000AA)))
    Box(
        modifier = Modifier
            .border(
                width = if (isItemSelected) 1.dp else (-1).dp,
                brush = gradientBrush,
                shape = RoundedCornerShape(8.dp))
            .padding(start = 6.dp, end = 4.dp, bottom = 4.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onItemClick(item.id) },
                    onLongPress = { onItemHold(item.id) }
                )
            }
    ) {
        Column {
            UsageIndicators(
                itemCount = item.count,
                thirdOfCount = thirdOfCount)
            Row {
                FlowRow(modifier = Modifier.weight(3F),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val daysFromLastChange = (Clock.System.now() -
                            item.dateOfLastChange.toInstant(TimeZone.currentSystemDefault())).inWholeDays
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!item.group.isNullOrBlank()) {
                            OutlinedCard(
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    modifier = Modifier.padding(8.dp, 4.dp),
                                    text = item.group,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                        OutlinedCard(
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.clickable(
                                onClick = {
                                    // Take date and time in format yyyy-MM-dd HH:MM
                                    val datetime =
                                        "${item.dateOfLastChange.date} " +
                                                item.dateOfLastChange.time.toString()
                                                    .takeWhile { it != '.' }.dropLast(3)
                                    onDateCard(datetime)
                                }
                            )
                        ) {
                            Row(Modifier.padding(start = 4.dp, end = 8.dp)) {
                                Icon(Hourglass, "Item's last change", Modifier.scale(0.8F))
                                Text(
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    text = (if (daysFromLastChange > 365) "365+" else "$daysFromLastChange"),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        OutlinedCard(
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .clickable { onHistoryCard(item) }
                                .semantics { contentDescription = "Usage history" }
                        ) {
                            Box(
                                modifier = Modifier.size(width = 32.dp, height = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(Modifier.size(12.dp).background(Color(0xFF2DA44E)))
                            }
                        }
                    }
                }
                if (item.description.isNullOrEmpty()) {
                    Spacer(Modifier.weight(1F))
                    ItemDetails(item.count.toString(), "Count", modifier = Modifier.weight(1F))
                }
            }
            if (!item.description.isNullOrEmpty()) {
                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Item description
                    ItemDetails(item.description, "Description", Modifier.weight(3F))
                    Spacer(Modifier.weight(1F))
                    // Item count
                    ItemDetails(item.count.toString(), "Count", Modifier.weight(1F))
                }
            }
        }

    }
}



@Composable
fun UsageIndicators(itemCount: Float, thirdOfCount: Float) {
    Row {
        if (itemCount <= thirdOfCount) {
            Text(text = "•", fontWeight = FontWeight.Bold, color = Color.Green)
        }
        else if (itemCount <= 2 * thirdOfCount) {
            Text(text = "•", fontWeight = FontWeight.Bold, color = Color.Green)
            Text(text = "•", fontWeight = FontWeight.Bold, color = Color(0xFFFFA500)) // Orange
        }
        else {
            Text(text = "•", fontWeight = FontWeight.Bold, color = Color.Green)
            Text(text = "•", fontWeight = FontWeight.Bold, color = Color(0xFFFFA500)) // Orange
            Text(text = "•", fontWeight = FontWeight.Bold, color = Color.Red)
        }
    }
}


@Composable
fun ItemDetails(
    text: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
       modifier = modifier
    ) {
        // Label
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray,
        )
        // Information
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall
        )

    }
}


@Composable
fun Items(
    items: List<Item>,
    selectedItemsIds: Set<Int>,
    onItemClick: (Int) -> Unit,
    onItemHold: (Int) -> Unit,
    onDateCard: (String) -> Unit,
    onHistoryCard: (Item) -> Unit = {}
) {
    // Find average count of item
    val thirdOfCount = items.maxOfOrNull { it.count }?.div(3F) ?: 0F

    // Draw items
    LazyColumn(
        //verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(bottom = 4.dp, top = 4.dp),
    ) {
        items(
            items = items,
            key = { it.id })
        { item ->
            ItemBox(
                item = item,
                isItemSelected = item.id in selectedItemsIds,
                thirdOfCount = thirdOfCount,
                onItemClick = onItemClick,
                onItemHold = onItemHold,
                onDateCard = onDateCard,
                onHistoryCard = onHistoryCard
            )
            HorizontalDivider(
                Modifier.padding(horizontal = 6.dp),
                color =
                    if (item.id in selectedItemsIds) MaterialTheme.colorScheme.surface
                    else DividerDefaults.color
            )
        }
    }
}


@Composable
fun FilterChips(
    groups: Set<String?>,
    activeFilters: List<String>?,
    onClick: (String) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 8.dp),
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(groups.toList()) { group ->
            if (group == null) return@items
            FilterChip(
                selected = activeFilters?.contains(group) ?: false,
                onClick = { onClick(group) },
                label = { Text(group) }
            )
        }
    }
}
