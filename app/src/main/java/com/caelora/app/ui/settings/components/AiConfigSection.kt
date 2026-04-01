package com.caelora.app.ui.settings.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.caelora.app.data.model.AiConfig
import com.caelora.app.data.model.AiProvider

@Composable
fun AiConfigSection(
    config: AiConfig,
    onProviderChanged: (AiProvider) -> Unit,
    onApiKeyChanged: (String) -> Unit,
    onModelChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showKey by remember { mutableStateOf(false) }
    var apiKeyInput by remember(config.apiKey) { mutableStateOf(config.apiKey) }
    var modelInput by remember(config.model) { mutableStateOf(config.model) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "AI Configuration",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        // Provider selection
        AiProvider.entries.forEach { provider ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onProviderChanged(provider) },
                colors = CardDefaults.cardColors(
                    containerColor = if (provider == config.provider)
                        MaterialTheme.colorScheme.primaryContainer
                    else
                        MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = provider == config.provider,
                        onClick = { onProviderChanged(provider) }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = provider.displayName,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = provider.hint,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (provider == config.provider && config.isConfigured) {
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = "Configured",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // API Key
        OutlinedTextField(
            value = apiKeyInput,
            onValueChange = {
                apiKeyInput = it
                onApiKeyChanged(it)
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("API Key") },
            leadingIcon = { Icon(Icons.Rounded.Key, contentDescription = null) },
            visualTransformation = if (showKey) VisualTransformation.None
                else PasswordVisualTransformation(),
            trailingIcon = {
                Text(
                    text = if (showKey) "Hide" else "Show",
                    modifier = Modifier
                        .clickable { showKey = !showKey }
                        .padding(horizontal = 8.dp),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            singleLine = true,
            shape = MaterialTheme.shapes.medium
        )

        // Model
        OutlinedTextField(
            value = modelInput,
            onValueChange = {
                modelInput = it
                onModelChanged(it)
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Model") },
            singleLine = true,
            shape = MaterialTheme.shapes.medium
        )
    }
}
