package com.caelora.app.ui.home

import androidx.compose.foundation.background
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
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.caelora.app.data.model.WeatherCondition
import com.caelora.app.ui.components.CaeloraTopBar
import com.caelora.app.ui.components.SectionLabel
import com.caelora.app.ui.components.ThinDivider
import com.caelora.app.ui.components.weatherAccent
import com.caelora.app.ui.home.components.AiInsightCard
import com.caelora.app.ui.home.components.CurrentWeatherCard
import com.caelora.app.ui.home.components.DailyForecastList
import com.caelora.app.ui.home.components.HourlyForecastRow
import com.caelora.app.ui.home.components.WeatherDetailsGrid
import com.caelora.app.util.DateUtils
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeScreen(
    onNavigateToDetail: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val report = state.report
    val error = state.error
    val condition = report?.condition ?: WeatherCondition.CLEAR_DAY

    val adjustedCondition = if (report != null && DateUtils.isNightTime(report.sunrise, report.sunset)) {
        when (condition) {
            WeatherCondition.CLEAR_DAY -> WeatherCondition.CLEAR_NIGHT
            WeatherCondition.PARTLY_CLOUDY_DAY -> WeatherCondition.PARTLY_CLOUDY_NIGHT
            else -> condition
        }
    } else condition

    val accent = weatherAccent(adjustedCondition)
    val scheme = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.surface)
    ) {
        // A tint of the sky at the top of the page, gone before the first data row. The page
        // stays paper; the weather never becomes a wallpaper.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(420.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(accent.copy(alpha = 0.10f), Color.Transparent)
                    )
                )
        )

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
                    state.isLoading && report == null -> LoadingBlock()

                    state.error != null && report == null -> ErrorBlock(message = error.orEmpty())

                    report != null -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                        ) {
                            CurrentWeatherCard(
                                temperature = report.currentTemp,
                                feelsLike = report.feelsLike,
                                tempMin = report.tempMin,
                                tempMax = report.tempMax,
                                condition = adjustedCondition,
                                modifier = Modifier
                                    .padding(horizontal = 20.dp)
                                    .clickable { onNavigateToDetail() }
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            AiInsightCard(
                                summary = report.aiSummary,
                                recommendations = report.aiRecommendations,
                                confidence = report.confidenceScore,
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )

                            Spacer(modifier = Modifier.height(28.dp))

                            HourlyForecastRow(hourlyData = report.hourlyForecast)

                            Spacer(modifier = Modifier.height(24.dp))

                            DailyForecastList(dailyData = report.dailyForecast)

                            Spacer(modifier = Modifier.height(24.dp))

                            WeatherDetailsGrid(
                                humidity = report.humidity,
                                windSpeed = report.windSpeed,
                                pressure = report.pressure,
                                visibility = report.visibility,
                                uvIndex = report.uvIndex,
                                sunrise = report.sunrise,
                                sunset = report.sunset
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            Footer(
                                sourceCount = report.providerData.size,
                                lastFetched = state.lastFetched
                            )

                            Spacer(modifier = Modifier.height(28.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Footer(sourceCount: Int, lastFetched: Long) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ThinDivider(modifier = Modifier.fillMaxWidth(0.16f))
        Spacer(modifier = Modifier.height(14.dp))
        SectionLabel(text = "$sourceCount SOURCES BLENDED")
        if (lastFetched > 0) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Updated ${DateUtils.getRelativeTime(lastFetched)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LoadingBlock() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 96.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        LoadingIndicator(color = MaterialTheme.colorScheme.primary)
        Text(
            text = "Blending sources",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ErrorBlock(message: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 72.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.CloudOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Pull down to try again",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
