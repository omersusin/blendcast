package com.caelora.app.ui.home.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.caelora.app.ui.components.ConfidenceMeter
import com.caelora.app.ui.components.SectionLabel
import com.caelora.app.ui.theme.BlendcastType
import kotlinx.coroutines.delay

/**
 * The blend result is the product. It gets the one filled container on the page, in the
 * primary container role, and the largest text after the temperature.
 */
@Composable
fun AiInsightCard(
    summary: String,
    recommendations: List<String>,
    confidence: Int,
    modifier: Modifier = Modifier
) {
    if (summary.isEmpty()) return

    val scheme = MaterialTheme.colorScheme
    var entered by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(120)
        entered = true
    }

    val alpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "verdict_alpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(scheme.primaryContainer, MaterialTheme.shapes.extraLarge)
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .background(scheme.tertiaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(13.dp),
                    tint = scheme.onTertiaryContainer
                )
            }

            Spacer(modifier = Modifier.size(8.dp))

            SectionLabel(
                text = "AI VERDICT",
                color = scheme.onPrimaryContainer.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "$confidence%",
                style = MaterialTheme.typography.labelLargeEmphasized,
                color = scheme.onPrimaryContainer
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = summary,
            style = BlendcastType.Verdict,
            color = scheme.onPrimaryContainer.copy(alpha = alpha),
            modifier = Modifier.fillMaxWidth()
        )

        if (recommendations.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                recommendations.forEach { recommendation ->
                    Row(verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier
                                .padding(top = 7.dp)
                                .size(5.dp)
                                .background(scheme.onPrimaryContainer.copy(alpha = 0.55f), CircleShape)
                        )
                        Spacer(modifier = Modifier.size(10.dp))
                        Text(
                            text = recommendation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        ConfidenceMeter(
            confidence = confidence,
            modifier = Modifier.fillMaxWidth(),
            activeColor = scheme.onPrimaryContainer,
            trackColor = scheme.onPrimaryContainer.copy(alpha = 0.16f)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Agreement across sources",
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onPrimaryContainer.copy(alpha = 0.6f)
        )
    }
}
