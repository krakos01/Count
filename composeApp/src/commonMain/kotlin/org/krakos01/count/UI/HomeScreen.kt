package org.krakos01.count.UI

import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import org.krakos01.count.Utils.Minus
import org.krakos01.count.Utils.Plus
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@Preview()
@Composable
fun ItemBoxPreview() {
    Surface {
        ItemBox(
            Item.SAMPLE_ITEM,
            10F,
            onItemClick = {},
            onCheckboxClick = {},
            onItemHold = {}
        )
    }
}

@Composable
fun HomeScreen(
    onItemClick: (Item) -> Unit,
    onItemHold: (Item) -> Unit,
    onCheckboxClick: (Int) -> Unit,
    items: List<Item>,
    //selectedItems: List<Item>,
) {
    Items(
        items = items,
        onItemClick = onItemClick,
        onItemHold = onItemHold,
        onCheckboxClick = onCheckboxClick,
        selectedItems = items.filter { it.isMarked.value }
    )
}


@OptIn(ExperimentalTime::class)
@Composable
fun ItemBox(
    item: Item,
    itemsAvgCount: Float,
    onItemClick: (Item) -> Unit,
    onItemHold: (Item) -> Unit,
    onCheckboxClick: (Int) -> Unit
) {
    val gradientBrush = Brush.horizontalGradient(
        colors = listOf(MaterialTheme.colorScheme.onSurface, Color(0xFF0000AA)))
    Box(
        modifier = Modifier
            .border(
                width = if (item.isMarked.value) 1.dp else (-1).dp,
                brush = gradientBrush,
                shape = RoundedCornerShape(8.dp))
            .padding(start = 6.dp, end = 4.dp, bottom = 4.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        onItemClick(item)
                    },
                    onLongPress = {
                        onItemHold(item)
                    }
                )
            }
    ) {
        Column() {
            UsageIndicators(
                itemCount = item.count,
                itemsAvgCount = itemsAvgCount.toInt())
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val daysFromLastChange =
                    (Clock.System.now() - item.dateOfLastChange.toInstant(TimeZone.currentSystemDefault()))
                        .inWholeDays
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,

                )
                if (item.groupId == null) {
                    OutlinedCard(
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            modifier = Modifier.padding(8.dp, 4.dp),
                            text = item.groupId.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                OutlinedCard(
                    shape = RoundedCornerShape(8.dp)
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
                /*
                Spacer(Modifier.weight(1F))
                Checkbox(
                    checked = item.isMarked.value,
                    onCheckedChange = { onCheckboxClick(item.id) },
                    modifier = Modifier.testTag("checkbox"))*/
            }
            Row(
                modifier = Modifier.padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {


                // Item group
                ItemDetails(item.description ?: "", "Description", Modifier.weight(3F))
                Spacer(Modifier.weight(1F))
                // Days from last change
                /*ItemDetails(
                    text = if (daysFromLastChange > 365) "1 year +" else "$daysFromLastChange days ago",
                    label = "Last change",
                    modifier = Modifier.weight(2F))*/
                Spacer(Modifier.weight(1F))
                // Item count
                ItemDetails(item.count.toString(), "Count", Modifier.weight(1F))
            }
        }

    }
}



@Composable
fun UsageIndicators(itemCount: Int, itemsAvgCount: Int, modifier: Modifier = Modifier) {
    Row {
        if (itemCount < itemsAvgCount) {
            Text(text = "•", fontWeight = FontWeight.Bold, color = Color.Green)
        }
        if (itemCount == itemsAvgCount) {
            Text(text = "•", fontWeight = FontWeight.Bold, color = Color.Green)
            Text(text = "•", fontWeight = FontWeight.Bold, color = Color(0xFFFFA500)) // Orange
        }
        if (itemCount > itemsAvgCount) {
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
    onItemClick: (Item) -> Unit,
    onItemHold: (Item) -> Unit,
    onCheckboxClick: (Int) -> Unit,
    selectedItems: List<Item>
) {
    // Find average count of item
    val avgCount = items.map { it.count }.average().toFloat()

    // Draw items
    LazyColumn(
        //verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(bottom = 4.dp, top = 4.dp)
    ) {
        this.items(items, key = { it.name + Math.random() }) { item ->
            ItemBox(
                item = item,
                itemsAvgCount = avgCount,
                onItemClick = onItemClick,
                onItemHold = onItemHold,
                onCheckboxClick = onCheckboxClick
            )
            HorizontalDivider(
                Modifier.padding(horizontal = 6.dp),
                color =
                    if (item.isMarked.value) MaterialTheme.colorScheme.surface
                    else DividerDefaults.color
            )
        }
    }
}



@Composable
fun ChangeCountButtons(
    onClick: () -> Unit,
    itemCount: Int,
    modifier: Modifier = Modifier
) {
    Row(modifier, horizontalArrangement = Arrangement.Center) {
        // Subtract button
        TextButton(
            onClick = onClick,
            enabled = itemCount > 0,
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
        ) {
            Icon(Minus, contentDescription = null)
        }

        // Add button
        TextButton(
            onClick = onClick,
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
        ) {
            Icon(Plus, contentDescription = null)
        }
    }
}


