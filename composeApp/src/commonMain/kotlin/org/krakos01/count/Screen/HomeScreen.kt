package org.krakos01.count.Screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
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
fun HomeScreen() {
    val now = todaysDate()
    val items = listOf<Item>(
        Item(1, "T-Shirt Reserved Biały", null, 5, now, false),
        Item(2, "Spodnie Big-Star", null, 2, now, true),
        Item(3, "Sweter Szary", null, 0, now, false),
        Item(4, "T-Shirt Czerwony Batman", null, 5, now, true),
        Item(5, "Koszula w kratę czerwono-niebieska", null, 2, now, true),
    )

    Items(items)
}


@Composable
fun SingleItem(
    name: String,
    count: Int,
    marked: Boolean,
    color: Color
) {
    val itemTextStyle = MaterialTheme.typography.h6
    Row(
        modifier = Modifier.background(color).fillMaxWidth().wrapContentHeight(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.padding(4.dp)) {
            Row {
                Text(name, style = itemTextStyle, fontFamily = FontFamily.Serif)
                Spacer(Modifier.width(8.dp))
            }
            Row{
                if (marked) {
                    Image(
                        Icons.Filled.Warning,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp).align(Alignment.CenterVertically)
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    "Count: $count",
                    style = MaterialTheme.typography.body1,
                    fontFamily = FontFamily.Serif,
                )
            }
        }
        Spacer(Modifier.weight(1F))
        ChangeCountButtons({},count)
    }
    Divider(Modifier.height(1.dp))
}


@Composable
fun ItemBox(
    item: Item,
    itemsAvgCount: Float,
    // onWordClick: (Word) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
            .wrapContentHeight()
            //.clickable { onWordClick(item) }

    ) {
        Column(
            modifier = Modifier
                .padding(8.dp, 0.dp)
                .fillMaxWidth(),
        ) {
            UsageIndicators(item = item, itemsAvgCount = itemsAvgCount.toInt())
            Text(
                text = item.name,
                style = MaterialTheme.typography.body1,
            )
            Spacer(modifier = Modifier.height(4.dp))

            Row {
                ItemDetails(item.group.toString(), "Group")
                // Item count
                Spacer(Modifier.weight(1F))
                // Item group
                ItemDetails(item.count.toString(), "Count")
                Spacer(Modifier.weight(2F))
            }
        }
    }
}


@Composable
fun UsageIndicators(item: Item, itemsAvgCount: Int) {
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
    items: List<Item>
) {
    // Find average count of item
    val avgCount = items.map { it.count }.average().toFloat()

    // Draw items
    LazyColumn(
        //verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(bottom = 4.dp)
    ) {
        this.items(items) {
            ItemBox(it, avgCount)
            Divider(modifier = Modifier.padding(8.dp, 4.dp, 8.dp, 0.dp))
        }
        /* items.forEach {
             item {
                 ItemBox(it, avgCount)
                 *//*SingleItem(
                    it.name,
                    it.count,
                    it.marked,
                    // todo: Make color optional and allow color change
                    if (it.count > avgCount) Color.LightGray else Color.Transparent)*//*
            }
        }*/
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


