package com.caelora.app.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.caelora.app.data.model.WeatherCondition
import com.caelora.app.ui.components.CaeloraTopBar
import com.caelora.app.ui.components.ShimmerLoading
import com.caelora.app.ui.components.WeatherBackground
import com.caelora.app.ui.home.components.AiInsightCard
import com.caelora.app.ui.home.components.CurrentWeatherCard
import com.caelora.app.ui.home.components.DailyForecastList
import com.caelora.app.ui.home.components.HourlyForecastRow
import com.caelora.app.ui.home.components.WeatherDetailsGrid
import com.caelora.app.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToDetail: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val report = state.report
    val condition = report?.condition ?: WeatherCondition.CLEAR_DAY

    val adjustedCondition = if (report != null && DateUtils.isNightTime(report.sunrise, report.sunset)) {
        when (condition) {
            WeatherCondition.CLEAR_DAY -> WeatherCondition.CLEAR_NIGHT
            WeatherCondition.PARTLY_CLOUDY_DAY -> WeatherCondition.PARTLY_CLOUDY_NIGHT
            else -> condition
        }
    } else condition

    WeatherBackground(condition = adjustedCondition) {
        PullToRefreshBox(
            isRefreshing = state.isLoading,
            onRefresh = { viewModel.loadWeather() },
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
            ) {
                CaeloraTopBar(
                    locationName = state.locationName,
                    onSettingsClick = onNavigateToSettings
                )

                when {
                    state.isLoading && report == null -> {
                        ShimmerLoading()
                    }

                    state.error != null && report == null -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "😔",
                                    style = MaterialTheme.typography.displayMedium
                                )
                                Text(
                                    text = state.error ?: "Unknown error",
                                    color = Color.White.copy(alpha = 0.8f),
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Pull down to retry",
                                    color = Color.White.copy(alpha = 0.5f),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    report != null -> {
                        Column(
                            modifier = Modifier.padding(horizontal = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CurrentWeatherCard(
                                temperature = report.currentTemp,
                                feelsLike = report.feelsLike,
                                tempMin = report.tempMin,
                                tempMax = report.tempMax,
                                condition = adjustedCondition,
                                modifier = Modifier
                                    .padding(horizontal = 12.dp)
                                    .clickable { onNavigateToDetail() }
                            )

                            if (report.aiSummary.isNotEmpty()) {
                                AiInsightCard(
                                    summary = report.aiSummary,
                                    recommendations = report.aiRecommendations,
                                    confidence = report.confidenceScore,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                )
                            }

                            HourlyForecastRow(
                                hourlyData = report.hourlyForecast
                            )

                            DailyForecastList(
                                dailyData = report.dailyForecast
                            )

                            WeatherDetailsGrid(
                                humidity = report.humidity,
                                windSpeed = report.windSpeed,
                                pressure = report.pressure,
                                visibility = report.visibility,
                                uvIndex = report.uvIndex,
                                sunrise = report.sunrise,
                                sunset = report.sunset
                            )

                            if (state.lastFetched > 0) {
                                Text(
                                    text = "Updated ${DateUtils.getRelativeTime(state.lastFetched)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.5f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    textAlign = TextAlign.Center
                                )
                            }

                            Spacer(modifier = Modifier.height(32.dp))
                        }
                    }
                }
            }
        }
    }
}
