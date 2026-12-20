package com.thevercet.sever.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.thevercet.sever.ui.theme.SeverAccent
import com.thevercet.sever.ui.theme.SeverAccentMuted
import com.thevercet.sever.ui.theme.SeverBackground
import com.thevercet.sever.ui.theme.SeverBorder
import com.thevercet.sever.ui.theme.SeverDark
import com.thevercet.sever.ui.theme.SeverSurface
import com.thevercet.sever.ui.theme.SeverTextPrimary
import com.thevercet.sever.ui.theme.SeverTextSecondary
import com.thevercet.sever.ui.theme.SeverTextTertiary
import com.thevercet.sever.ui.theme.SeverTheme
import kotlin.math.roundToInt

@Composable
fun WheelPicker(
    items: List<String>,
    selectedValue: String,
    modifier: Modifier = Modifier,
    onItemSelected: (String) -> Unit,
    minIndex: Int = 0,
    isInfinite: Boolean = false
) {
    SeverWheelPicker(
        items = items,
        selectedValue = selectedValue,
        modifier = modifier,
        onItemSelected = onItemSelected,
        minIndex = minIndex,
        isInfinite = isInfinite
    )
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
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = SeverSurface,
            border = BorderStroke(1.dp, SeverBorder)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Cycle reset time",
                    style = MaterialTheme.typography.titleLarge,
                    color = SeverTextPrimary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Daily limits and directive cycles roll over at this time",
                    style = MaterialTheme.typography.bodySmall,
                    color = SeverTextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(22.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(SeverBackground)
                        .border(1.dp, SeverBorder, RoundedCornerShape(16.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp)
                            .height(40.dp)
                            .align(Alignment.Center)
                            .clip(RoundedCornerShape(10.dp))
                            .background(SeverAccentMuted)
                            .border(1.dp, SeverAccent.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                    )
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
                }

                Spacer(Modifier.height(22.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TextButton(
                        onClick = onDismissRequest,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel", color = SeverTextSecondary)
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
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SeverAccent,
                            contentColor = SeverDark
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CustomTimePickerDialogPreview() {
    SeverTheme {
        CustomTimePickerDialog(
            onDismissRequest = {},
            onConfirm = { _, _ -> },
            initialHour = 4,
            initialMinute = 0
        )
    }
}
