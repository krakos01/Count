package org.krakos01.count.Screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Checkbox
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.krakos01.count.IconUtils.Minus
import org.krakos01.count.IconUtils.Plus
import org.krakos01.count.Model.Item

fun todaysDate(): LocalDateTime {
    fun LocalDateTime.format() = toString().substringBefore('T')

    val now = Clock.System.now()
    val zone = TimeZone.currentSystemDefault()
    return now.toLocalDateTime(zone)
}

@Composable
fun HomeScreen(
    onItemClick: (Item) -> Unit,
    //onItemHold: (Item) -> Unit,
    onCheckboxClick: (Item) -> Unit,
    selectedItems: List<Item>,
) {
    val now = todaysDate()
    val items = listOf<Item>(
        Item(1, "T-Shirt Reserved Biały", null, 5, now, false),
        Item(2, "Spodnie Big-Star", null, 2, now, true),
        Item(3, "Sweter Szary", null, 0, now, false),
        Item(4, "T-Shirt Czerwony Batman", null, 5, now, true),
        Item(5, "Koszula w kratę czerwono-niebieska", null, 2, now, true),
    )


    Items(
        items,
        onItemClick,
       // onItemHold,
        onCheckboxClick,
        selectedItems
    )
}


@Composable
fun ItemBox(
    item: Item,
    itemsAvgCount: Float,
    onItemClick: (Item) -> Unit,
   // onItemHold: (Item) -> Unit,
    onCheckboxClick: (Item) -> Unit,
    isSelected: Boolean
) {
    Box(
        modifier = Modifier
            .padding(start = 8.dp)
            /*.pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        onItemClick(item)
                    },
                    onLongPress = {
                        onItemHold(item)
                    }
                )
            }*/
            .clickable { onItemClick(item) }
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Column {
                UsageIndicators(
                    item = item,
                    itemsAvgCount = itemsAvgCount.toInt())
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.body1)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(48.dp),
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .fillMaxWidth(0.8F)
                ) {
                    // Item group
                    ItemDetails(item.group.toString(), "Group")
                    // Item count
                    ItemDetails(item.count.toString(), "Count")
                }
            }
            Spacer(Modifier.weight(1F))
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onCheckboxClick(item) },
                modifier = Modifier.testTag("checkbox"))
        }
    }
}


@Composable
fun UsageIndicators(item: Item, itemsAvgCount: Int, modifier: Modifier = Modifier) {
    Row {
        if (item.count < itemsAvgCount) {
            Text(text = "•", fontWeight = FontWeight.Bold, color = Color.Green)
        }
        if (item.count == itemsAvgCount) {
            Text(text = "•", fontWeight = FontWeight.Bold, color = Color.Green)
            Text(text = "•", fontWeight = FontWeight.Bold, color = Color(0xFFFFA500)) // Orange
        }
        if (item.count > itemsAvgCount) {
            Text(text = "•", fontWeight = FontWeight.Bold, color = Color.Green)
            Text(text = "•", fontWeight = FontWeight.Bold, color = Color(0xFFFFA500)) // Orange
            Text(text = "•", fontWeight = FontWeight.Bold, color = Color.Red)
        }
    }
}


@Composable
fun ItemDetails(
    text: String?,
    label: String
    // modifier: Modifier = Modifier
) {
    Column(
      //  modifier = Modifier.fillMaxWidth()
    ) {
        // Label
        Text(
            text = label,
            style = MaterialTheme.typography.caption,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray
        )
        // Information
        Text(
            text = "Ubrania",  // text
            style = MaterialTheme.typography.body2,
        )

    }
}


@Composable
fun Items(
    items: List<Item>,
    onItemClick: (Item) -> Unit,
   // onItemHold: (Item) -> Unit,
    onCheckboxClick: (Item) -> Unit,
    selectedItems: List<Item>
) {
    // Find average count of item
    val avgCount = items.map { it.count }.average().toFloat()

    // Draw items
    LazyColumn(
        //verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(bottom = 4.dp)
    ) {
        this.items(items, key = { it.id }) {item ->
            ItemBox(
                item,
                avgCount,
                onItemClick,
             //   onItemHold,
                onCheckboxClick,
                selectedItems.contains(item))
            Divider(modifier = Modifier.padding(8.dp, 4.dp, 8.dp, 0.dp))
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
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colors.onSurface)
        ) {
            Icon(Minus, contentDescription = null)
        }

        // Add button
        TextButton(
            onClick = onClick,
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colors.onSurface)
        ) {
            Icon(Plus, contentDescription = null)
        }
    }
}


