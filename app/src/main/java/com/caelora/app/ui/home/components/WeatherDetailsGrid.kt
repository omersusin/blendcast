package com.caelora.app.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.caelora.app.ui.components.SectionHeader
import com.caelora.app.ui.components.ThinDivider
import com.caelora.app.ui.theme.BlendcastType
import com.caelora.app.util.DateUtils
import com.caelora.app.util.formatPercent
import com.caelora.app.util.formatPressure
import com.caelora.app.util.formatVisibility
import com.caelora.app.util.formatWind

private data class DetailItem(
    val icon: ImageVector,
    val label: String,
    val value: String
)

@Composable
fun WeatherDetailsGrid(
    humidity: Int,
    windSpeed: Double,
    pressure: Double,
    visibility: Double,
    uvIndex: Double,
    sunrise: String,
    sunset: String,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        DetailItem(Icons.Rounded.WaterDrop, "Humidity", humidity.formatPercent()),
        DetailItem(Icons.Rounded.Air, "Wind", windSpeed.formatWind()),
        DetailItem(Icons.Rounded.Compress, "Pressure", pressure.formatPressure()),
        DetailItem(Icons.Rounded.Visibility, "Visibility", visibility.formatVisibility()),
        DetailItem(Icons.Rounded.Thermostat, "UV index", String.format("%.1f", uvIndex)),
        DetailItem(
            Icons.Rounded.WbSunny,
            "Sunrise",
            if (sunrise.isNotEmpty()) DateUtils.formatTime(sunrise) else "--:--"
        ),
        DetailItem(
            Icons.Rounded.WbTwilight,
            "Sunset",
            if (sunset.isNotEmpty()) DateUtils.formatTime(sunset) else "--:--"
        )
    )

    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeader(
            title = "CONDITIONS",
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(modifier = Modifier.height(4.dp))

        val rows = items.chunked(2)
        rows.forEachIndexed { rowIndex, rowItems ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                rowItems.forEachIndexed { columnIndex, item ->
                    DetailCell(item = item, modifier = Modifier.weight(1f))
                    if (columnIndex == 0) {
                        VerticalDivider(
                            modifier = Modifier.height(34.dp),
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        Spacer(modifier = Modifier.size(12.dp))
                    }
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            if (rowIndex != rows.lastIndex) {
                ThinDivider(modifier = Modifier.padding(horizontal = 20.dp))
            }
        }
    }
}

@Composable
private fun DetailCell(
    item: DetailItem,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = item.label,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Column {
            Text(
                text = item.label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = item.value,
                style = BlendcastType.Numeric.copy(fontSize = 15.sp),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}
