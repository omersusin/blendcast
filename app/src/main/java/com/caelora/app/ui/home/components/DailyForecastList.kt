package com.caelora.app.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.caelora.app.data.model.DailyWeather
import com.caelora.app.ui.components.GlassCard
import com.caelora.app.ui.components.getWeatherIcon
import com.caelora.app.util.DateUtils
import com.caelora.app.util.formatTemp

@Composable
fun DailyForecastList(
    dailyData: List<DailyWeather>,
    modifier: Modifier = Modifier
) {
    if (dailyData.isEmpty()) return

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "7-Day Forecast",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            padding = 16.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                dailyData.forEach { day ->
                    DailyItem(day = day)
                }
            }
        }
    }
}

@Composable
private fun DailyItem(day: DailyWeather) {
    val icon = getWeatherIcon(day.condition)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = DateUtils.getDayName(day.date),
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.9f),
            modifier = Modifier.width(80.dp)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon.icon,
                contentDescription = icon.description,
                modifier = Modifier.size(22.dp),
                tint = icon.tint
            )
            day.precipitationProbability?.let { prob ->
                if (prob > 20) {
                    Text(
                        text = "${prob}%",
                        fontSize = 11.sp,
                        color = Color(0xFF64B5F6)
                    )
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = day.tempMax.formatTemp(),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
            Text(
                text = day.tempMin.formatTemp(),
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.5f)
            )
        }
    }
}
