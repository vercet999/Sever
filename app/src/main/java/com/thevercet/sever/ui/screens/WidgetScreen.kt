package com.thevercet.sever.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.thevercet.sever.R
import com.thevercet.sever.ui.components.SeverSectionLabel
import com.thevercet.sever.ui.theme.SeverBackground
import com.thevercet.sever.ui.theme.SeverBorder
import com.thevercet.sever.ui.theme.SeverSurface
import com.thevercet.sever.ui.theme.SeverTextPrimary
import com.thevercet.sever.ui.theme.SeverTextSecondary
import com.thevercet.sever.ui.theme.SeverTheme
import com.thevercet.sever.widget.WidgetCatalog
import com.thevercet.sever.widget.WidgetSpec

@Composable
fun WidgetScreen(
    onNavigateToWidgetDetail: (String) -> Unit = {}
) {
    WidgetScreenContent(onWidgetClick = onNavigateToWidgetDetail)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetScreenContent(
    onWidgetClick: (String) -> Unit = {}
) {
    val grouped = remember { WidgetCatalog.groupedByCategory() }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Widgets",
                            style = MaterialTheme.typography.headlineMedium,
                            color = SeverTextPrimary
                        )
                        Text(
                            text = "Tap any widget to inspect or initialize",
                            style = MaterialTheme.typography.bodySmall,
                            color = SeverTextSecondary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SeverBackground)
            )
        },
        containerColor = SeverBackground
    ) { paddingValues ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            grouped.forEachIndexed { groupIndex, (category, widgets) ->
                item(
                    key = "category_$category",
                    span = { GridItemSpan(2) }
                ) {
                    SeverSectionLabel(
                        text = category.uppercase(),
                        modifier = Modifier.padding(
                            start = 4.dp,
                            top = if (groupIndex == 0) 2.dp else 14.dp,
                            bottom = 2.dp
                        )
                    )
                }

                items(
                    items = widgets,
                    key = { it.id },
                    span = { widget -> if (widget.isWide) GridItemSpan(2) else GridItemSpan(1) }
                ) { widget ->
                    WidgetCard(widget = widget, onClick = { onWidgetClick(widget.id) })
                }
            }

            item(span = { GridItemSpan(2) }) {
                Spacer(modifier = Modifier.height(104.dp))
            }
        }
    }
}

@Composable
fun WidgetCard(widget: WidgetSpec, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = SeverSurface,
        border = BorderStroke(1.dp, SeverBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = if (widget.previewImage != 0) widget.previewImage else R.drawable.sever_bold),
                contentDescription = widget.shortName,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (widget.isWide) 140.dp else 130.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = widget.shortName,
                style = MaterialTheme.typography.labelMedium,
                color = SeverTextSecondary
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WidgetScreenPreview() {
    SeverTheme {
        WidgetScreenContent()
    }
}
