package com.caelora.app.ui.onboarding

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.caelora.app.data.model.AiProvider
import com.caelora.app.data.model.City
import com.caelora.app.ui.components.CitySearchBar
import com.caelora.app.ui.theme.WeatherColors

@Composable
fun OnboardingScreen(
    onCompleted: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        WeatherColors.SunnyTop,
                        WeatherColors.SunnyMid,
                        WeatherColors.SunnyBot
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Page indicators
            Row(
                modifier = Modifier.padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(3) { index ->
                    Box(
                        modifier = Modifier
                            .width(if (index == state.currentPage) 32.dp else 12.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(
                                if (index == state.currentPage)
                                    androidx.compose.ui.graphics.Color.White
                                else
                                    androidx.compose.ui.graphics.Color.White.copy(alpha = 0.4f)
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Content
            AnimatedContent(
                targetState = state.currentPage,
                modifier = Modifier.weight(1f),
                transitionSpec = {
                    (slideInHorizontally { it } + fadeIn())
                        .togetherWith(slideOutHorizontally { -it } + fadeOut())
                },
                label = "page"
            ) { page ->
                when (page) {
                    0 -> WelcomePage()
                    1 -> AiSetupPage(
                        selectedProvider = state.selectedAiProvider,
                        apiKey = state.apiKey,
                        onProviderSelected = viewModel::selectAiProvider,
                        onApiKeyChanged = viewModel::updateApiKey
                    )
                    2 -> LocationPage(
                        state = state,
                        onRequestLocation = viewModel::requestLocation,
                        onSearch = viewModel::searchCity,
                        onCitySelected = viewModel::selectCity
                    )
                }
            }

            // Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (state.currentPage > 0) {
                    TextButton(onClick = { viewModel.previousPage() }) {
                        Text("Back", color = androidx.compose.ui.graphics.Color.White)
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                if (state.currentPage < 2) {
                    Row {
                        if (state.currentPage == 1) {
                            TextButton(onClick = { viewModel.nextPage() }) {
                                Text("Skip", color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.7f))
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Button(
                            onClick = { viewModel.nextPage() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = androidx.compose.ui.graphics.Color.White,
                                contentColor = WeatherColors.SunnyTop
                            )
                        ) {
                            Text("Next")
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                } else {
                    Button(
                        onClick = {
                            viewModel.completeOnboarding()
                            onCompleted()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = androidx.compose.ui.graphics.Color.White,
                            contentColor = WeatherColors.SunnyTop
                        ),
                        enabled = state.locationName.isNotEmpty() || (state.latitude != 0.0)
                    ) {
                        Text("Get Started")
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomePage() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Cloud,
            contentDescription = null,
            modifier = Modifier.size(100.dp),
            tint = androidx.compose.ui.graphics.Color.White
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Caelora",
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold,
            color = androidx.compose.ui.graphics.Color.White
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "AI-powered weather intelligence\nfrom multiple sources",
            textAlign = TextAlign.Center,
            fontSize = 16.sp,
            color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.85f),
            lineHeight = 24.sp
        )
        Spacer(modifier = Modifier.height(40.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            FeatureBadge(icon = Icons.Rounded.Cloud, label = "Multi-source")
            FeatureBadge(icon = Icons.Rounded.AutoAwesome, label = "AI Analysis")
            FeatureBadge(icon = Icons.Rounded.LocationOn, label = "Global")
        }
    }
}

@Composable
private fun FeatureBadge(icon: ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = androidx.compose.ui.graphics.Color.White,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.8f)
        )
    }
}

@Composable
private fun AiSetupPage(
    selectedProvider: AiProvider,
    apiKey: String,
    onProviderSelected: (AiProvider) -> Unit,
    onApiKeyChanged: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = androidx.compose.ui.graphics.Color.White
        )
        Text(
            text = "Connect Your AI",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = androidx.compose.ui.graphics.Color.White
        )
        Text(
            text = "Choose an AI provider for smart weather analysis",
            color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.8f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        AiProvider.entries.forEach { provider ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onProviderSelected(provider) },
                colors = CardDefaults.cardColors(
                    containerColor = if (provider == selectedProvider)
                        androidx.compose.ui.graphics.Color.White.copy(alpha = 0.25f)
                    else
                        androidx.compose.ui.graphics.Color.White.copy(alpha = 0.1f)
                ),
                shape = MaterialTheme.shapes.medium
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RadioButton(
                        selected = provider == selectedProvider,
                        onClick = { onProviderSelected(provider) },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = androidx.compose.ui.graphics.Color.White,
                            unselectedColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.5f)
                        )
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = provider.displayName,
                            fontWeight = FontWeight.SemiBold,
                            color = androidx.compose.ui.graphics.Color.White
                        )
                        Text(
                            text = provider.hint,
                            fontSize = 12.sp,
                            color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = apiKey,
            onValueChange = onApiKeyChanged,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("API Key", color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.7f)) },
            leadingIcon = {
                Icon(
                    Icons.Rounded.Key,
                    contentDescription = null,
                    tint = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.7f)
                )
            },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            colors = onboardingTextFieldColors()
        )

        Text(
            text = "You can also set this up later in Settings",
            fontSize = 12.sp,
            color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.6f)
        )
    }
}

@Composable
private fun LocationPage(
    state: OnboardingState,
    onRequestLocation: () -> Unit,
    onSearch: (String) -> Unit,
    onCitySelected: (City) -> Unit
) {
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions.values.any { it }
        if (granted) onRequestLocation()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.LocationOn,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = androidx.compose.ui.graphics.Color.White
        )
        Text(
            text = "Set Your Location",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = androidx.compose.ui.graphics.Color.White
        )
        Text(
            text = "We need your location to fetch weather data",
            color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.8f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        // GPS Button
        OutlinedButton(
            onClick = {
                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = androidx.compose.ui.graphics.Color.White
            )
        ) {
            if (state.isLocationLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = androidx.compose.ui.graphics.Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Icon(Icons.Rounded.MyLocation, contentDescription = null)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Use GPS Location")
        }

        state.locationError?.let { error ->
            Text(
                text = error,
                color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.8f),
                fontSize = 13.sp
            )
        }

        if (state.locationName.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.2f)
                ),
                shape = MaterialTheme.shapes.medium
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = androidx.compose.ui.graphics.Color.White
                    )
                    Text(
                        text = state.locationName,
                        color = androidx.compose.ui.graphics.Color.White,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Text(
            text = "— or search for a city —",
            color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.6f),
            fontSize = 13.sp
        )

        CitySearchBar(
            searchResults = state.searchResults,
            onQueryChanged = onSearch,
            onCitySelected = onCitySelected,
            modifier = Modifier.fillMaxWidth()
        )
        )
    }
}

@Composable
private fun onboardingTextFieldColors() = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
    focusedTextColor = androidx.compose.ui.graphics.Color.White,
    unfocusedTextColor = androidx.compose.ui.graphics.Color.White,
    focusedBorderColor = androidx.compose.ui.graphics.Color.White,
    unfocusedBorderColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.5f),
    cursorColor = androidx.compose.ui.graphics.Color.White,
    focusedLabelColor = androidx.compose.ui.graphics.Color.White,
    unfocusedLabelColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.7f)
)
