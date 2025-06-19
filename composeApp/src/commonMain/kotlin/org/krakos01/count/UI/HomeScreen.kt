package org.krakos01.count.UI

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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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



@Composable
fun HomeScreen(
    onItemClick: (Item) -> Unit,
    //onItemHold: (Item) -> Unit,
    onCheckboxClick: (Item) -> Unit,
    items: List<Item>,
    //selectedItems: List<Item>,
) {
    Items(
        items,
        onItemClick,
       // onItemHold,
        onCheckboxClick,
        items.filter { it.isMarked }
    )
}


@Composable
fun ItemBox(
    item: Item,
    itemsAvgCount: Float,
    onItemClick: (Item) -> Unit,
   // onItemHold: (Item) -> Unit,
    onCheckboxClick: (Item) -> Unit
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
                    itemCount = item.count,
                    itemsAvgCount = itemsAvgCount.toInt())
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.bodyLarge)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(48.dp),
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .fillMaxWidth(0.8F)
                ) {
                    // Item group
                    ItemDetails(item.group?.name.toString(), "Group")
                    // Item count
                    ItemDetails(item.count.toString(), "Count")
                }
            }
            Spacer(Modifier.weight(1F))
            Checkbox(
                checked = item.isMarked,
                onCheckedChange = { onCheckboxClick(item) },
                modifier = Modifier.testTag("checkbox"))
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
    label: String
    // modifier: Modifier = Modifier
) {
    Column(
      //  modifier = Modifier.fillMaxWidth()
    ) {
        // Label
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray
        )
        // Information
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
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

    HorizontalDivider(Modifier.padding(8.dp, 4.dp, 8.dp, 0.dp))
    // Draw items
    LazyColumn(
        //verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(bottom = 4.dp, top = 4.dp)
    ) {
        this.items(items, key = { it.name + Math.random() }) {item ->
            ItemBox(
                item,
                avgCount,
                onItemClick,
                // onItemHold,
                onCheckboxClick)
            HorizontalDivider(Modifier.padding(8.dp, 4.dp, 8.dp, 0.dp))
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


