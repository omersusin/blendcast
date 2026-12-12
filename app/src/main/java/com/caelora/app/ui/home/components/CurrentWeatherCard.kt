package com.caelora.app.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.caelora.app.data.model.WeatherCondition
import com.caelora.app.ui.components.SectionLabel
import com.caelora.app.ui.components.WeatherGlyph
import com.caelora.app.ui.theme.BlendcastType
import com.caelora.app.util.displayName
import com.caelora.app.util.formatTemp

/**
 * The hero. No container: the temperature is the page, and the glyph is the only colour on it.
 * The glyph sits in the top corner so a four-character temperature never has to fight it for
 * width. M3 lets the display style carry a screen on its own; a card here would flatten it into
 * one more tile.
 */
@Composable
fun CurrentWeatherCard(
    temperature: Double,
    feelsLike: Double,
    tempMin: Double,
    tempMax: Double,
    condition: WeatherCondition,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxWidth()) {
        Column {
            SectionLabel(text = "RIGHT NOW")

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = temperature.formatTemp(),
                style = BlendcastType.Temperature,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Clip
            )

            Text(
                text = condition.displayName(),
                style = MaterialTheme.typography.titleLargeEmphasized,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                Metric(label = "FEELS", value = feelsLike.formatTemp())
                Metric(label = "HIGH", value = tempMax.formatTemp())
                Metric(label = "LOW", value = tempMin.formatTemp())
            }
        }

        WeatherGlyph(
            condition = condition,
            size = 88.dp,
            modifier = Modifier.align(Alignment.TopEnd)
        )
    }
}

@Composable
private fun Metric(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = BlendcastType.SectionLabel.copy(fontSize = 9.sp, letterSpacing = 1.2.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = BlendcastType.Numeric.copy(fontSize = 16.sp),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
