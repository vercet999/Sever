package com.thevercet.sever.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.thevercet.sever.ui.theme.JetbrainsMono
import com.thevercet.sever.ui.theme.SeverAccent
import com.thevercet.sever.ui.theme.SeverDark
import com.thevercet.sever.ui.theme.SeverSurface
import com.thevercet.sever.ui.theme.SeverTheme
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun <T> PickerColumn(
    items: List<T>,
    initialValue: T,
    onValueChange: (T) -> Unit,
    modifier: Modifier = Modifier,
    itemToString: (T) -> String = { it.toString() }
) {
    val initialIndex = items.indexOf(initialValue).coerceAtLeast(0)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)

    val centralVisibleIndex by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            if (visibleItems.isEmpty()) return@derivedStateOf -1
            val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
            visibleItems.minByOrNull { abs((it.offset + it.size / 2) - viewportCenter) }?.index ?: -1
        }
    }

    LaunchedEffect(centralVisibleIndex) {
        if (centralVisibleIndex != -1 && centralVisibleIndex < items.size) {
            onValueChange(items[centralVisibleIndex])
        }
    }

    Box(
        modifier = modifier.height(150.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
                .background(SeverAccent)
        )
        CompositionLocalProvider(LocalOverscrollConfiguration provides null) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(vertical = 40.dp),
                flingBehavior = rememberSnapFlingBehavior(lazyListState = listState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(items.size) { index ->
                    val isSelected = index == centralVisibleIndex
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(30.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = itemToString(items[index]),
                            color = if (isSelected) SeverDark else Color.White,
                            fontSize = 15.sp,
                            fontFamily = JetbrainsMono
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CustomTimePickerDialog(
    onDismissRequest: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit,
    initialHour: Int,
    initialMinute: Int
) {
    // Convert initial 24h to 12h format
    val initialIsAm = initialHour < 12
    val initialHour12 = when {
        initialHour == 0 -> 12
        initialHour > 12 -> initialHour - 12
        else -> initialHour
    }
    val initialMinuteRounded = ((initialMinute / 10.0).roundToInt() * 10).coerceAtMost(50)


    var selectedHour12 by remember { mutableStateOf(initialHour12) }
    var selectedMinute by remember { mutableStateOf(initialMinuteRounded) }
    var selectedPeriod by remember { mutableStateOf(if (initialIsAm) "AM" else "PM") }

    val hours = (1..12).toList()
    val minutes = (0..5).map { it * 10 }
    val periods = listOf("AM", "PM")

    Dialog(onDismissRequest = onDismissRequest) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SeverDark)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(24.dp))
                Text(
                    "CYCLE RESET POINT",
                    color = Color.White,
                    fontFamily = JetbrainsMono,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Set your desired time to reset your daily limit",
                    color = Color.Gray,
                    fontSize = 12.sp
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .padding(vertical = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier.border(1.dp, SeverSurface)
                    ) {
                        PickerColumn(
                            items = hours,
                            initialValue = selectedHour12,
                            onValueChange = { selectedHour12 = it },
                            itemToString = { "%02d".format(it) },
                            modifier = Modifier.width(80.dp)
                        )
                        PickerColumn(
                            items = minutes,
                            initialValue = selectedMinute,
                            onValueChange = { selectedMinute = it },
                            itemToString = { "%02d".format(it) },
                            modifier = Modifier.width(80.dp)
                        )
                        PickerColumn(
                            items = periods,
                            initialValue = selectedPeriod,
                            onValueChange = { selectedPeriod = it },
                            modifier = Modifier.width(80.dp)
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismissRequest) {
                        Text("CANCEL", color = Color.Gray, fontFamily = JetbrainsMono)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            // Convert back to 24h format
                            val finalHour = when {
                                selectedPeriod == "AM" && selectedHour12 == 12 -> 0 // 12 AM is 00h
                                selectedPeriod == "PM" && selectedHour12 < 12 -> selectedHour12 + 12
                                else -> selectedHour12
                            }
                            onConfirm(finalHour, selectedMinute)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SeverAccent)
                    ) {
                        Text("CONFIRM", color = Color.Black, fontFamily = JetbrainsMono, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121212)
@Composable
fun CustomTimePickerDialogPreview() {
    SeverTheme {
        CustomTimePickerDialog(
            onDismissRequest = {},
            onConfirm = { _, _ -> },
            initialHour = 22,
            initialMinute = 30
        )
    }
}
