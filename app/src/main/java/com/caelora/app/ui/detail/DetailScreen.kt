package com.caelora.app.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.caelora.app.data.model.WeatherCondition
import com.caelora.app.data.model.WeatherData
import com.caelora.app.ui.components.GlassCard
import com.caelora.app.ui.components.WeatherBackground
import com.caelora.app.ui.components.getWeatherIcon
import com.caelora.app.util.formatPercent
import com.caelora.app.util.formatPressure
import com.caelora.app.util.formatTemp
import com.caelora.app.util.formatVisibility
import com.caelora.app.util.formatWind

@Composable
fun DetailScreen(
    onNavigateBack: () -> Unit,
    viewModel: DetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val report = state.report
    val condition = report?.condition ?: WeatherCondition.CLEAR_DAY

    WeatherBackground(condition = condition) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Text(
                    text = "Weather Details",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }

            when {
                state.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color.White)
                    }
                }

                state.error != null -> {
                    Text(
                        text = state.error ?: "Error",
                        color = Color.White,
                        modifier = Modifier.padding(24.dp)
                    )
                }

                report != null -> {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // AI Full Analysis
                        if (report.aiSummary.isNotEmpty()) {
                            GlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                padding = 20.dp
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "AI Analysis",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = report.aiSummary,
                                        fontSize = 14.sp,
                                        color = Color.White.copy(alpha = 0.9f),
                                        lineHeight = 22.sp
                                    )
                                    if (report.aiRecommendations.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Recommendations",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White
                                        )
                                        report.aiRecommendations.forEachIndexed { idx, rec ->
                                            Text(
                                                text = "${idx + 1}. $rec",
                                                fontSize = 13.sp,
                                                color = Color.White.copy(alpha = 0.85f),
                                                lineHeight = 19.sp
                                            )
                                        }
                                    }
                                    if (report.confidenceScore > 0) {
                                        Text(
                                            text = "Confidence: ${report.confidenceScore}%",
                                            fontSize = 12.sp,
                                            color = Color.White.copy(alpha = 0.5f)
                                        )
                                    }
                                }
                            }
                        }

                        // Extended Details
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            padding = 20.dp
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text(
                                    text = "All Metrics",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )

                                DetailRow(Icons.Rounded.Thermostat, "Temperature", report.currentTemp.formatTemp())
                                DetailRow(Icons.Rounded.Thermostat, "Feels Like", report.feelsLike.formatTemp())
                                DetailRow(Icons.Rounded.Thermostat, "Min / Max", "${report.tempMin.formatTemp()} / ${report.tempMax.formatTemp()}")
                                DetailRow(Icons.Rounded.WaterDrop, "Humidity", report.humidity.formatPercent())
                                DetailRow(Icons.Rounded.Air, "Wind Speed", report.windSpeed.formatWind())
                                DetailRow(Icons.Rounded.Air, "Wind Direction", "${report.windDirection}°")
                                DetailRow(Icons.Rounded.Compress, "Pressure", report.pressure.formatPressure())
                                DetailRow(Icons.Rounded.Visibility, "Visibility", report.visibility.formatVisibility())
                                DetailRow(Icons.Rounded.Thermostat, "UV Index", String.format("%.1f", report.uvIndex))
                                DetailRow(Icons.Rounded.Cloud, "Cloud Cover", report.cloudCover.formatPercent())
                                report.dewPoint?.let {
                                    DetailRow(Icons.Rounded.WaterDrop, "Dew Point", it.formatTemp())
                                }
                            }
                        }

                        // Provider Comparison
                        if (state.providerData.isNotEmpty()) {
                            Text(
                                text = "Provider Comparison",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )

                            state.providerData.forEach { data ->
                                ProviderCard(data = data)
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = Color.White.copy(alpha = 0.6f)
            )
            Text(
                text = label,
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White
        )
    }
}

@Composable
private fun ProviderCard(data: WeatherData) {
    val icon = getWeatherIcon(data.condition)

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        padding = 16.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon.icon,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = icon.tint
                )
                Text(
                    text = data.providerName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.15f))

            data.temperature?.let {
                SmallDetailRow("Temperature", it.formatTemp())
            }
            data.feelsLike?.let {
                SmallDetailRow("Feels Like", it.formatTemp())
            }
            data.humidity?.let {
                SmallDetailRow("Humidity", it.formatPercent())
            }
            data.windSpeed?.let {
                SmallDetailRow("Wind", it.formatWind())
            }
            data.pressure?.let {
                SmallDetailRow("Pressure", it.formatPressure())
            }
            data.uvIndex?.let {
                SmallDetailRow("UV Index", String.format("%.1f", it))
            }
            data.visibility?.let {
                SmallDetailRow("Visibility", it.formatVisibility())
            }
            if (data.description.isNotEmpty()) {
                SmallDetailRow("Description", data.description.take(100))
            }
        }
    }
}

@Composable
private fun SmallDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = Color.White.copy(alpha = 0.6f)
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White.copy(alpha = 0.9f)
        )
    }
}
