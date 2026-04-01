package com.caelora.app.ui.home.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.caelora.app.data.model.WeatherCondition
import com.caelora.app.ui.components.GlassCard
import com.caelora.app.ui.components.getWeatherIcon
import com.caelora.app.util.displayName
import com.caelora.app.util.formatTemp

@Composable
fun CurrentWeatherCard(
    temperature: Double,
    feelsLike: Double,
    tempMin: Double,
    tempMax: Double,
    condition: WeatherCondition,
    modifier: Modifier = Modifier
) {
    val weatherIcon = getWeatherIcon(condition)

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ),
        padding = 24.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = weatherIcon.icon,
                contentDescription = weatherIcon.description,
                modifier = Modifier.size(72.dp),
                tint = weatherIcon.tint
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = temperature.formatTemp(),
                fontSize = 80.sp,
                fontWeight = FontWeight.Thin,
                color = Color.White,
                letterSpacing = (-2).sp
            )

            Text(
                text = condition.displayName(),
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.9f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Feels like ${feelsLike.formatTemp()}",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.75f)
                )
                Text(
                    text = "•",
                    color = Color.White.copy(alpha = 0.5f)
                )
                Text(
                    text = "H:${tempMax.formatTemp()}  L:${tempMin.formatTemp()}",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.75f)
                )
            }
        }
    }
}
