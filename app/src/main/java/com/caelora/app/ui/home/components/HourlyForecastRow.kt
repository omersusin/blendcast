package com.caelora.app.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.caelora.app.data.model.HourlyWeather
import com.caelora.app.ui.components.SectionHeader
import com.caelora.app.ui.components.getWeatherIcon
import com.caelora.app.ui.components.weatherAccent
import com.caelora.app.ui.theme.BlendcastType
import com.caelora.app.util.DateUtils
import com.caelora.app.util.formatTemp

@Composable
fun HourlyForecastRow(
    hourlyData: List<HourlyWeather>,
    modifier: Modifier = Modifier
) {
    if (hourlyData.isEmpty()) return

    Column(modifier = modifier.fillMaxWidth()) {
        SectionHeader(
            title = "NEXT 24 HOURS",
            modifier = Modifier.padding(horizontal = 20.dp),
            trailing = "Scroll"
        )

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            itemsIndexed(hourlyData) { index, hour ->
                HourCell(hour = hour)
                if (index != hourlyData.lastIndex) {
                    VerticalDivider(
                        modifier = Modifier
                            .height(76.dp)
                            .padding(horizontal = 10.dp),
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun HourCell(hour: HourlyWeather) {
    val icon = getWeatherIcon(hour.condition)
    val accent = weatherAccent(hour.condition)
    val rain = hour.precipitationProbability ?: 0

    Column(
        modifier = Modifier
            .width(52.dp)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = DateUtils.formatTime(hour.time),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Icon(
            imageVector = icon.icon,
            contentDescription = icon.description,
            modifier = Modifier.size(20.dp),
            tint = accent
        )

        Text(
            text = hour.temperature.formatTemp(),
            style = BlendcastType.Numeric,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Text(
            text = if (rain > 0) "$rain%" else "",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.height(16.dp)
        )
    }
}
