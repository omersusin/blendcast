package com.caelora.app.ui.settings.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.caelora.app.data.model.Provider
import com.caelora.app.data.model.ProviderKind

@Composable
fun ProviderManagerSection(
    providers: List<Provider>,
    communityProviders: List<Provider>,
    showCommunityPool: Boolean,
    isCommunityLoading: Boolean,
    onToggleProvider: (Provider) -> Unit,
    onDeleteProvider: (Provider) -> Unit,
    onUpdateApiKey: (String, String) -> Unit,
    onToggleCommunityPool: () -> Unit,
    onAddCommunityProvider: (Provider) -> Unit,
    onOpenBrowser: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Rounded.Cloud, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text("Weather Providers", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        // Provider list
        providers.forEach { provider ->
            ProviderCard(
                provider = provider,
                onToggle = { onToggleProvider(provider) },
                onDelete = { onDeleteProvider(provider) },
                onApiKeyChanged = { key -> onUpdateApiKey(provider.id, key) }
            )
        }

        // Action buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onOpenBrowser,
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Browse & Add")
            }

            OutlinedButton(
                onClick = onToggleCommunityPool,
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Community")
            }
        }

        // Info text
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 4.dp)
        ) {
            Icon(
                Icons.Rounded.SmartToy,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Browse & Add uses AI to extract weather data from any website",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Community pool
        AnimatedVisibility(
            visible = showCommunityPool,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Community Provider Pool", fontWeight = FontWeight.SemiBold)
                    if (isCommunityLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp).align(Alignment.CenterHorizontally))
                    } else if (communityProviders.isEmpty()) {
                        Text("No community providers available yet.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        communityProviders.forEach { cp ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(cp.displayName, fontWeight = FontWeight.Medium)
                                    Text(cp.baseUrl.take(40) + "...", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { onAddCommunityProvider(cp) }) {
                                    Icon(Icons.Rounded.Download, "Add", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProviderCard(
    provider: Provider,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onApiKeyChanged: (String) -> Unit
) {
    var showKeyInput by remember { mutableStateOf(false) }
    var apiKeyInput by remember(provider.apiKey) { mutableStateOf(provider.apiKey) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(provider.displayName, fontWeight = FontWeight.Medium)
                        if (provider.isDefault) {
                            Text("DEFAULT", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        if (provider.kind == ProviderKind.SCRAPING) {
                            Text("AI", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (provider.supportsCurrent) Text("Current", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (provider.supportsHourly) Text("Hourly", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (provider.supportsDaily) Text("Daily", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (provider.requiresApiKey) {
                        IconButton(onClick = { showKeyInput = !showKeyInput }) {
                            Icon(
                                Icons.Rounded.Key,
                                contentDescription = "API Key",
                                modifier = Modifier.size(20.dp),
                                tint = if (provider.hasApiKey) MaterialTheme.colorScheme.primary
                                       else MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    Switch(checked = provider.isEnabled, onCheckedChange = { onToggle() })
                    if (!provider.isBuiltIn) {
                        IconButton(onClick = onDelete) {
                            Icon(Icons.Rounded.Delete, "Delete", Modifier.size(20.dp), tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            // API Key input
            AnimatedVisibility(visible = showKeyInput && provider.requiresApiKey) {
                OutlinedTextField(
                    value = apiKeyInput,
                    onValueChange = {
                        apiKeyInput = it
                        onApiKeyChanged(it)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("API Key") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    shape = MaterialTheme.shapes.small
                )
            }

            // Status
            if (provider.requiresApiKey && !provider.hasApiKey && provider.isEnabled) {
                Text(
                    text = "⚠ API key required to fetch data",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
