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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.caelora.app.ui.components.GlassCard
import com.caelora.app.util.DateUtils
import com.caelora.app.util.formatPercent
import com.caelora.app.util.formatPressure
import com.caelora.app.util.formatVisibility
import com.caelora.app.util.formatWind

data class DetailItem(
    val icon: ImageVector,
    val label: String,
    val value: String,
    val tint: Color = Color.White.copy(alpha = 0.8f)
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
        DetailItem(
            icon = Icons.Rounded.WaterDrop,
            label = "Humidity",
            value = humidity.formatPercent(),
            tint = Color(0xFF64B5F6)
        ),
        DetailItem(
            icon = Icons.Rounded.Air,
            label = "Wind",
            value = windSpeed.formatWind(),
            tint = Color(0xFF81D4FA)
        ),
        DetailItem(
            icon = Icons.Rounded.Compress,
            label = "Pressure",
            value = pressure.formatPressure(),
            tint = Color(0xFFCE93D8)
        ),
        DetailItem(
            icon = Icons.Rounded.Visibility,
            label = "Visibility",
            value = visibility.formatVisibility(),
            tint = Color(0xFFA5D6A7)
        ),
        DetailItem(
            icon = Icons.Rounded.Thermostat,
            label = "UV Index",
            value = String.format("%.1f", uvIndex),
            tint = Color(0xFFFFB74D)
        ),
        DetailItem(
            icon = Icons.Rounded.WbSunny,
            label = "Sunrise",
            value = if (sunrise.isNotEmpty()) DateUtils.formatTime(sunrise) else "--:--",
            tint = Color(0xFFFFD54F)
        ),
        DetailItem(
            icon = Icons.Rounded.WbTwilight,
            label = "Sunset",
            value = if (sunset.isNotEmpty()) DateUtils.formatTime(sunset) else "--:--",
            tint = Color(0xFFFF8A65)
        )
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Details",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        val rows = items.chunked(2)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { item ->
                        GlassCard(
                            modifier = Modifier.weight(1f),
                            cornerRadius = 20.dp,
                            padding = 14.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label,
                                    modifier = Modifier.size(22.dp),
                                    tint = item.tint
                                )
                                Column {
                                    Text(
                                        text = item.label,
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.6f)
                                    )
                                    Text(
                                        text = item.value,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
