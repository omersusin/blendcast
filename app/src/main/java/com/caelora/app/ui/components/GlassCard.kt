package com.caelora.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.caelora.app.ui.theme.WeatherColors

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    isDark: Boolean = false,
    cornerRadius: Dp = 24.dp,
    padding: Dp = 16.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val bgColor = if (isDark) WeatherColors.GlassDark else WeatherColors.GlassLight
    val borderColor = if (isDark) WeatherColors.GlassBorderDark else WeatherColors.GlassBorderLight

    Box(
        modifier = modifier
            .clip(shape)
            .background(bgColor)
            .border(
                width = 1.dp,
                color = borderColor,
                shape = shape
            )
            .padding(padding),
        content = content
    )
}
