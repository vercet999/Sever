package com.thevercet.sever.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.thevercet.sever.ui.theme.*
import kotlin.math.roundToInt

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WheelPicker(
    items: List<String>,
    selectedValue: String,
    modifier: Modifier = Modifier,
    onItemSelected: (String) -> Unit,
    minIndex: Int = 0,
    isInfinite: Boolean = false
) {
    val infiniteCount = 10000
    val initialIndex = if (isInfinite && items.isNotEmpty()) {
        val middle = (infiniteCount / 2)
        val targetIndex = items.indexOf(selectedValue).coerceAtLeast(minIndex)
        if (targetIndex != -1) {
            middle - (middle % items.size) + targetIndex
        } else middle
    } else {
        items.indexOf(selectedValue).coerceAtLeast(minIndex).coerceAtMost(items.size - 1).coerceAtLeast(0)
    }

    val pagerState = rememberPagerState(
        initialPage = initialIndex,
        pageCount = { if (isInfinite && items.isNotEmpty()) infiniteCount else items.size }
    )

    LaunchedEffect(selectedValue, items) {
        if (items.isEmpty()) return@LaunchedEffect
        val currentIndex = pagerState.currentPage % items.size
        val targetIndexInItems = items.indexOf(selectedValue).coerceAtLeast(minIndex)
        if (targetIndexInItems != -1 && currentIndex != targetIndexInItems) {
            val delta = targetIndexInItems - currentIndex
            pagerState.animateScrollToPage(pagerState.currentPage + delta)
        }
    }

    LaunchedEffect(pagerState.currentPage, minIndex, items) {
        if (items.isEmpty()) return@LaunchedEffect
        val currentIndex = pagerState.currentPage % items.size
        if (currentIndex < minIndex) {
            pagerState.scrollToPage(pagerState.currentPage + (minIndex - currentIndex))
        }
        onItemSelected(items[pagerState.currentPage % items.size])
    }

    VerticalPager(
        state = pagerState,
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        pageSize = PageSize.Fixed(40.dp),
        contentPadding = PaddingValues(vertical = 40.dp)
    ) { page ->
        if (items.isEmpty()) return@VerticalPager
        val itemIndex = page % items.size
        val isSelected = (pagerState.currentPage % items.size) == itemIndex
        val isDisabled = itemIndex < minIndex && !isInfinite

        Box(modifier = Modifier.fillMaxWidth().height(40.dp), contentAlignment = Alignment.Center) {
            Text(
                text = items[itemIndex],
                color = when {
                    isSelected -> SeverAccent
                    isDisabled -> Color.DarkGray.copy(alpha = 0.3f)
                    else -> Color.Gray.copy(alpha = 0.5f)
                },
                fontSize = if (isSelected) 18.sp else 14.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                fontFamily = JetbrainsMono,
                textAlign = TextAlign.Center
            )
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
    val initialIsAm = initialHour < 12
    val initialHour12 = when {
        initialHour == 0 -> 12
        initialHour > 12 -> initialHour - 12
        else -> initialHour
    }
    val initialMinuteRounded = ((initialMinute / 10.0).roundToInt() * 10).coerceAtMost(50)

    var selectedHour12 by remember { mutableIntStateOf(initialHour12) }
    var selectedMinute by remember { mutableIntStateOf(initialMinuteRounded) }
    var selectedPeriod by remember { mutableStateOf(if (initialIsAm) "AM" else "PM") }

    val hours = (1..12).map { it.toString().padStart(2, '0') }
    val minutes = (0..5).map { (it * 10).toString().padStart(2, '0') }
    val periods = listOf("AM", "PM")

    Dialog(onDismissRequest = onDismissRequest) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SeverBackground),
            border = BorderStroke(1.dp, Color.Gray.copy(alpha = 0.2f))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "CYCLE RESET POINT",
                    color = Color.White,
                    fontFamily = JetbrainsMono,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Set your desired time to reset your daily limit",
                    color = Color.Gray,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    fontFamily = JetbrainsMono
                )
                Spacer(Modifier.height(24.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .background(SeverSurface, RoundedCornerShape(8.dp))
                        .border(1.dp, Color.Gray.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                ) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        WheelPicker(
                            items = hours,
                            selectedValue = selectedHour12.toString().padStart(2, '0'),
                            onItemSelected = { selectedHour12 = it.toInt() },
                            modifier = Modifier.weight(1f),
                            isInfinite = true
                        )
                        WheelPicker(
                            items = minutes,
                            selectedValue = selectedMinute.toString().padStart(2, '0'),
                            onItemSelected = { selectedMinute = it.toInt() },
                            modifier = Modifier.weight(1f),
                            isInfinite = true
                        )
                        WheelPicker(
                            items = periods,
                            selectedValue = selectedPeriod,
                            onItemSelected = { selectedPeriod = it },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .align(Alignment.Center)
                            .background(SeverAccent.copy(alpha = 0.1f))
                            .border(1.dp, SeverAccent.copy(alpha = 0.3f))
                    )
                }

                Spacer(Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TextButton(
                        onClick = onDismissRequest,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("CANCEL", color = Color.Gray, fontFamily = JetbrainsMono)
                    }
                    Button(
                        onClick = {
                            val finalHour = when {
                                selectedPeriod == "AM" && selectedHour12 == 12 -> 0
                                selectedPeriod == "PM" && selectedHour12 < 12 -> selectedHour12 + 12
                                else -> selectedHour12
                            }
                            onConfirm(finalHour, selectedMinute)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SeverAccent),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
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
