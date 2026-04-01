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
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.caelora.app.data.model.HourlyWeather
import com.caelora.app.ui.components.GlassCard
import com.caelora.app.ui.components.getWeatherIcon
import com.caelora.app.util.DateUtils
import com.caelora.app.util.formatTemp

@Composable
fun HourlyForecastRow(
    hourlyData: List<HourlyWeather>,
    modifier: Modifier = Modifier
) {
    if (hourlyData.isEmpty()) return

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Hourly",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(hourlyData) { hour ->
                HourlyItem(hour = hour)
            }
        }
    }
}

@Composable
private fun HourlyItem(hour: HourlyWeather) {
    val icon = getWeatherIcon(hour.condition)

    GlassCard(
        cornerRadius = 20.dp,
        padding = 10.dp
    ) {
        Column(
            modifier = Modifier
                .width(56.dp)
                .height(110.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = DateUtils.formatTime(hour.time),
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )

            Icon(
                imageVector = icon.icon,
                contentDescription = icon.description,
                modifier = Modifier.size(26.dp),
                tint = icon.tint
            )

            Text(
                text = hour.temperature.formatTemp(),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Text(
                text = hour.precipitationProbability?.let {
                    if (it > 0) "${it}%" else ""
                } ?: "",
                fontSize = 10.sp,
                color = Color(0xFF64B5F6),
                textAlign = TextAlign.Center,
                modifier = Modifier.height(14.dp)
            )
        }
    }
}
